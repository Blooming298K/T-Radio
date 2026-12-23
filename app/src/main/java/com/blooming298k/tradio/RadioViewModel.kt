package com.blooming298k.tradio

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.blooming298k.tradio.data.Station
import com.blooming298k.tradio.data.StationStore
import androidx.core.content.ContextCompat
import com.blooming298k.tradio.playback.PlaybackCommands
import com.blooming298k.tradio.playback.PlaybackService
import com.blooming298k.tradio.playback.RadioEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class AppScreen { Home, List, Add }

/** m3u8 加载超时阈值：12 秒还没出声就认为链接有问题。 */
private const val LOAD_TIMEOUT_MS = 12_000L

sealed interface Sheet {
    data object Menu : Sheet
    data object Timer : Sheet
    data object About : Sheet
    data object Theme : Sheet
}

/** skill .s-toast 的自绘提示：id 用于到期时只清掉自己那条。 */
data class ToastMsg(val id: Int, val text: String)

data class UiState(
    val stations: List<Station> = emptyList(),
    val currentId: String? = null,
    val screen: AppScreen = AppScreen.Home,
    val sheet: Sheet? = null,
    val editing: Station? = null,
    val playing: Boolean = false,
    val buffering: Boolean = false,
    val volume: Int = 50,
    val timerEndAt: Long = 0L,
    val autoPlay: Boolean = false,
    val themeMode: Int = 0,
    val toast: ToastMsg? = null,
) {
    val current: Station?
        get() = stations.firstOrNull { it.id == currentId } ?: stations.firstOrNull()
}

class RadioViewModel(app: Application) : AndroidViewModel(app) {

    private val store = StationStore(app)
    private val audio = app.getSystemService(AudioManager::class.java)
    private val context: Context get() = getApplication<Application>()

    private val _ui = MutableStateFlow(
        UiState(
            stations = byFrequency(store.loadStations()),
            currentId = store.currentId,
            volume = store.volume,
            timerEndAt = store.timerEndAt,
            autoPlay = store.autoPlay,
            themeMode = store.themeMode,
        )
    )
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    private var toastSeq = 0
    private var tickerJob: Job? = null
    /** 本次开播的「加载超时」看门狗：m3u8 既不出声也不报错时，超时给一次提示。 */
    private var loadWatchdog: Job? = null
    private var lastVolumeApplied = -1
    /** 同一次播放失败可能连报两遍，3 秒内只提示一次。 */
    private var lastErrorToastAt = 0L
    private val mainHandler = Handler(Looper.getMainLooper())

    /** 系统媒体音量变化（音量键 / 控制中心 / 蓝牙同步）→ 反推旋钮位置。 */
    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != VOLUME_CHANGED_ACTION) return
            val stream = intent.getIntExtra(EXTRA_VOLUME_STREAM_TYPE, -1)
            if (stream != AudioManager.STREAM_MUSIC) return
            syncFromSystem()
        }
    }

    init {
        // 首次启动 currentId 为空：落库成第一台，列表页才能标出「当前」行
        val seed = _ui.value
        if (seed.stations.none { it.id == seed.currentId }) {
            val first = seed.stations.firstOrNull()?.id
            store.currentId = first
            _ui.update { it.copy(currentId = first) }
        }
        RadioEngine.init(context)
        viewModelScope.launch {
            RadioEngine.state.collect { state ->
                _ui.update { it.copy(playing = state.playing, buffering = state.buffering) }
                if (state.errorCode != null) {
                    val code = state.errorCode
                    RadioEngine.clearError()
                    loadWatchdog?.cancel()
                    val now = System.currentTimeMillis()
                    if (now - lastErrorToastAt > 3_000L) {
                        lastErrorToastAt = now
                        toast(
                            if (code.contains("NETWORK") || code.contains("TIMEOUT")) str(R.string.toast_network_error)
                            else str(R.string.toast_bad_url)
                        )
                    }
                }
            }
        }
        /* 音量旋钮映射系统媒体音量：启动时以系统当前档位为准，而不是把存档值强行写进系统 */
        syncFromSystem()
        ContextCompat.registerReceiver(
            context,
            volumeReceiver,
            IntentFilter(VOLUME_CHANGED_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        /* 把切台能力挂给通知 / MediaSession（下一台、上一台按钮） */
        PlaybackCommands.onNext = { nextStation() }
        PlaybackCommands.onPrevious = { previousStation() }
        if (store.timerEndAt > System.currentTimeMillis()) startTicker()
        /* 冷启动：开了自动播放就直接开播，否则提示怎么开始。
           两者都延后一点，等首帧出来再弹，避免 Toast 抢在界面前面。 */
        if (store.autoPlay) {
            val station = _ui.value.current
            if (station != null) {
                mainHandler.postDelayed(
                    { startStream(station, str(R.string.toast_autoplay)) },
                    420L,
                )
            }
        } else {
            mainHandler.postDelayed({
                val s = _ui.value
                if (!s.playing && !s.buffering) toastRes(R.string.toast_tap_to_play)
            }, 700L)
        }
    }

    override fun onCleared() {
        runCatching { context.unregisterReceiver(volumeReceiver) }
        PlaybackCommands.onNext = null
        PlaybackCommands.onPrevious = null
        super.onCleared()
    }

    // ---- 电台 ----

    fun selectStation(station: Station) {
        val wasPlaying = _ui.value.playing
        _ui.update { it.copy(currentId = station.id, screen = AppScreen.Home) }
        store.currentId = station.id
        /* 切台不提示状态：播放中直接换流，暂停中只换通知文案（需求：切台不要 toast） */
        if (wasPlaying) startStream(station, toastText = null)
        /* 暂停状态下切台：不重新开播，但通知里的台名/频率要跟着换 */
        else PlaybackService.updateIfRunning(context, station.name, freqLabel(station))
    }

    private fun freqLabel(station: Station): String = "FM " + Station.formatFrequency(station.frequency)

    fun nextStation() = shiftStation(+1)

    fun previousStation() = shiftStation(-1)

    private fun shiftStation(delta: Int) {
        val state = _ui.value
        if (state.stations.isEmpty()) return
        val index = state.stations.indexOfFirst { it.id == state.current?.id }.coerceAtLeast(0)
        val target = state.stations[(index + delta + state.stations.size) % state.stations.size]
        selectStation(target)
    }

    fun toggleFavorite() {
        val station = _ui.value.current ?: return
        toggleFavorite(station.id)
    }

    fun toggleFavorite(id: String) {
        val state = _ui.value
        val station = state.stations.firstOrNull { it.id == id } ?: return
        val updated = state.stations.map {
            if (it.id == id) it.copy(favorite = !it.favorite) else it
        }
        persist(updated)
        toastRes(if (station.favorite) R.string.toast_fav_removed else R.string.toast_fav_added, station.name)
    }

    fun deleteStation(station: Station) {
        val state = _ui.value
        if (state.stations.size <= 1) {
            toastRes(R.string.toast_keep_one)
            return
        }
        val remaining = state.stations.filterNot { it.id == station.id }
        val nextCurrent = if (state.currentId == station.id) remaining.first().id else state.currentId
        store.currentId = nextCurrent
        persist(remaining)
        _ui.update { it.copy(currentId = nextCurrent) }
        toastRes(R.string.toast_deleted, station.name)
    }

    /** 多选删除：一次删掉勾选的若干台；至少保留一个电台。 */
    fun deleteStations(ids: Set<String>) {
        if (ids.isEmpty()) return
        val state = _ui.value
        val remaining = state.stations.filterNot { it.id in ids }
        if (remaining.isEmpty()) {
            toastRes(R.string.toast_keep_one)
            return
        }
        val nextCurrent = if (state.currentId in ids) remaining.first().id else state.currentId
        store.currentId = nextCurrent
        persist(remaining)
        _ui.update { it.copy(currentId = nextCurrent) }
        toastRes(R.string.toast_deleted_n, ids.size)
    }

    fun saveStation(original: Station?, name: String, frequency: Double, url: String) {
        val state = _ui.value
        val trimmedName = name.trim()
        val trimmedUrl = url.trim()
        if (trimmedName.isEmpty()) {
            toastRes(R.string.toast_need_name)
            return
        }
        if (frequency < Station.MIN_FREQ || frequency > Station.MAX_FREQ) {
            toastRes(R.string.toast_freq_range)
            return
        }
        if (trimmedUrl.isEmpty()) {
            toastRes(R.string.toast_need_url)
            return
        }
        if (original == null) {
            val station = Station(
                id = "fm-" + System.currentTimeMillis().toString(36),
                name = trimmedName,
                frequency = frequency,
                url = trimmedUrl,
                /* 新加电台默认不进收藏，由用户在列表里自己点星标 */
                favorite = false,
            )
            persist(state.stations + station)
            /* 保存只回原页面：不切当前台、不自动开播 */
            _ui.update { it.copy(editing = null, screen = addOrigin) }
            toastRes(R.string.toast_added, station.name)
        } else {
            val updated = state.stations.map {
                if (it.id == original.id) {
                    it.copy(name = trimmedName, frequency = frequency, url = trimmedUrl)
                } else it
            }
            persist(updated)
            _ui.update { it.copy(editing = null, screen = addOrigin) }
            /* 改的正好是正在播的那台：只刷新通知文案，不打断播放 */
            if (original.id == state.currentId) {
                val playing = _ui.value.playing || _ui.value.buffering
                if (playing) PlaybackService.updateIfRunning(context, trimmedName, "FM " + Station.formatFrequency(frequency))
            }
            toastRes(R.string.toast_updated, trimmedName)
        }
    }

    /** 电台表统一按频率升序（收藏区与全部电台都吃同一个顺序，上/下一台也按频率走）。 */
    private fun byFrequency(stations: List<Station>): List<Station> =
        stations.sortedWith(compareBy({ it.frequency }, { it.name }))

    private fun persist(stations: List<Station>) {
        val sorted = byFrequency(stations)
        store.saveStations(sorted)
        _ui.update { it.copy(stations = sorted) }
    }

    // ---- 播放 ----

    /** 更多选项里的「自动播放」开关。 */
    fun setAutoPlay(enabled: Boolean) {
        store.autoPlay = enabled
        _ui.update { it.copy(autoPlay = enabled) }
    }

    fun togglePlayback() {
        val station = _ui.value.current ?: return
        if (_ui.value.playing || _ui.value.buffering) {
            RadioEngine.pause()
            toastRes(R.string.toast_paused)
        } else {
            startStream(station)
        }
    }

    private fun startStream(station: Station, toastText: String? = str(R.string.toast_playing)) {
        if (station.url.isBlank()) {
            toastRes(R.string.toast_no_url)
            return
        }
        RadioEngine.play(station.url)
        PlaybackService.start(context, station.name, freqLabel(station))
        if (toastText != null) toast(toastText)
        /* m3u8 一直加载不出来（既不报错也不出声）时，超时给一次提示 */
        loadWatchdog?.cancel()
        loadWatchdog = viewModelScope.launch {
            delay(LOAD_TIMEOUT_MS)
            val s = _ui.value
            if (!s.playing && s.buffering) toastRes(R.string.toast_bad_url)
        }
    }

    // ---- 音量 ----

    /**
     * 旋钮 0–100 ↔ 系统媒体音量（[AudioManager.STREAM_MUSIC]）。
     *
     * 旋钮不是一条独立的音量线：它直接读写系统媒体音量档位。系统音量档数是离散的
     * （普通手机 0–25 档），所以旋钮位置在写完后立刻回读真实档位再换算回 0–100，
     * 这样 0% 与 100% 两端会自然夹紧，不会出现「已经到底了还能继续转半圈」。
     */
    fun setVolume(value: Int) {
        val manager = audio ?: return
        val clamped = value.coerceIn(0, 100)
        val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        /* 百分比 → 系统档位 → 再折回百分比：档位是离散的，折回后的值就是旋钮该停的位置，
           这样 0% / 100% 两端自然夹紧（不会出现"已经到底还能再转半圈"）。 */
        val index = (clamped / 100f * max).roundToInt().coerceIn(0, max)
        runCatching { manager.setStreamVolume(AudioManager.STREAM_MUSIC, index, 0) }
        commitVolume((index * 100f / max).roundToInt().coerceIn(0, 100))
    }

    private fun commitVolume(percent: Int) {
        lastVolumeApplied = percent
        store.volume = percent
        if (_ui.value.volume != percent) _ui.update { it.copy(volume = percent) }
    }

    /** 系统侧音量变化（音量键、控制中心、蓝牙音量同步）反推旋钮位置。 */
    private fun syncFromSystem() {
        val manager = audio ?: return
        val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val index = runCatching { manager.getStreamVolume(AudioManager.STREAM_MUSIC) }.getOrDefault(0)
        commitVolume((index * 100f / max).roundToInt().coerceIn(0, 100))
    }

    // ---- 定时器 ----

    /** 定时时长按秒计（对应 demo 的 setTimerSeconds）。 */
    fun setTimer(seconds: Int) {
        if (seconds <= 0) {
            toastRes(R.string.toast_pick_duration)
            return
        }
        val endAt = System.currentTimeMillis() + seconds * 1000L
        _ui.update { it.copy(timerEndAt = endAt) }
        store.timerEndAt = endAt
        startTicker()
        toastRes(R.string.toast_timer_set, describeDuration(seconds))
    }

    private fun describeDuration(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return when {
            h > 0 -> str(R.string.dur_hms, h, m, s)
            m > 0 -> str(R.string.dur_ms, m, s)
            else -> str(R.string.dur_s, s)
        }
    }

    fun cancelTimer() {
        _ui.update { it.copy(timerEndAt = 0L) }
        store.timerEndAt = 0L
        tickerJob?.cancel()
        toastRes(R.string.toast_timer_cancelled)
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                val endAt = _ui.value.timerEndAt
                if (endAt <= 0L) break
                if (System.currentTimeMillis() >= endAt) {
                    _ui.update { it.copy(timerEndAt = 0L) }
                    store.timerEndAt = 0L
                    if (_ui.value.playing) {
                        RadioEngine.pause()
                        context.stopService(Intent(context, PlaybackService::class.java))
                    }
                    toastRes(R.string.toast_timer_fired)
                    break
                }
                delay(1000)
            }
        }
    }

    // ---- 导航 ----

    fun openList() = _ui.update { it.copy(screen = AppScreen.List, sheet = null) }

    /* 与 demo 一致：加台页记录来源，返回时回到列表或首页 */
    private var addOrigin: AppScreen = AppScreen.Home

    fun openAdd(station: Station? = null) {
        addOrigin = if (_ui.value.screen == AppScreen.List) AppScreen.List else AppScreen.Home
        _ui.update { it.copy(screen = AppScreen.Add, editing = station, sheet = null) }
    }

    fun closeAdd() = _ui.update { it.copy(screen = addOrigin, editing = null) }

    fun backHome() = _ui.update { it.copy(screen = AppScreen.Home, editing = null) }

    fun showSheet(sheet: Sheet) = _ui.update { it.copy(sheet = sheet) }

    /* 2.0.2(23)：关于/主题 dialog 关闭时退回更多选项（下层面板不动），其余直接收层。 */
    fun dismissSheet() = _ui.update {
        it.copy(sheet = if (it.sheet == Sheet.About || it.sheet == Sheet.Theme) Sheet.Menu else null)
    }

    /* m16567：待切换任务——重复确认时取消上一次，避免旧值回覆盖 */
    private var themeCommitJob: Job? = null

    fun setThemeMode(mode: Int) {
        store.themeMode = mode
        /* m16567：先收 dialog（冻结旧配色淡出 160ms）、更多面板升起落定（300ms）后
           再整体切换亮暗，避免动画途中换色闪烁 */
        _ui.update { it.copy(sheet = Sheet.Menu) }
        themeCommitJob?.cancel()
        if (mode == _ui.value.themeMode) return
        themeCommitJob = viewModelScope.launch {
            delay(340)
            _ui.update { it.copy(themeMode = mode) }
        }
    }

    // ---- 提示 ----

    /** 2.0.2(22)：改用 skill .s-toast 样式的自绘提示（奶油纸底 + 棕字），2.2s 后淡出。 */
    fun str(@StringRes id: Int, vararg args: Any): String = context.getString(id, *args)

    fun toastRes(@StringRes id: Int, vararg args: Any) = toast(str(id, *args))

    fun toast(text: String) {
        mainHandler.post {
            val id = ++toastSeq
            _ui.update { it.copy(toast = ToastMsg(id, text)) }
            mainHandler.postDelayed({
                _ui.update { if (it.toast?.id == id) it.copy(toast = null) else it }
            }, 2200L)
        }
    }

    private companion object {
        const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
        const val EXTRA_VOLUME_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"
    }
}
