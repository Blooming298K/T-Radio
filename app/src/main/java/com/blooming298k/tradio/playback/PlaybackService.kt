package com.blooming298k.tradio.playback

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import com.blooming298k.tradio.MainActivity
import com.blooming298k.tradio.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * 前台播放服务 + 系统媒体通知。
 *
 * 通知用 [MediaStyle] 挂一个 [MediaSessionCompat]：这样通知栏/锁屏/蓝牙耳机上的
 * 媒体控制、以及 Android 13+ 的媒体播放器卡片都能正确识别本应用，
 * 而不是一条普通通知。真正的播放状态仍在 [RadioEngine] 里。
 *
 * 通知内容与「上一台 / 下一台」：标题 = 电台名，副标题 = FM 频率（用户要求把原来的
 * 应用名换成频率），三个按钮分别是上一台 / 播放暂停 / 下一台，切台动作回抛给
 * [PlaybackCommands]（由 RadioViewModel 实现），保证和界面里点箭头是同一套逻辑。
 */
class PlaybackService : Service() {

    private lateinit var session: MediaSessionCompat
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var stationName: String = ""
    private var stationFreq: String = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        running = true
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.app_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.playback_channel_desc)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)

        session = MediaSessionCompat(this, "TRadio").apply {
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() {
                    RadioEngine.resume()
                    radioStart(stationName, stationFreq)
                }

                override fun onPause() {
                    RadioEngine.pause()
                }

                override fun onStop() {
                    RadioEngine.stop()
                    stopSelf()
                }

                override fun onSkipToNext() {
                    PlaybackCommands.onNext?.invoke()
                }

                override fun onSkipToPrevious() {
                    PlaybackCommands.onPrevious?.invoke()
                }
            })
            isActive = true
        }

        // 播放状态一变就刷新通知（界面里播放/暂停同样会走到这里）
        scope.launch {
            RadioEngine.state.collect { state ->
                if (!session.isActive) return@collect
                publishNotification(state.playing, state.buffering)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                RadioEngine.pause()
                return START_NOT_STICKY
            }
            ACTION_RESUME -> {
                RadioEngine.resume()
                return START_NOT_STICKY
            }
            ACTION_NEXT -> {
                PlaybackCommands.onNext?.invoke()
                return START_NOT_STICKY
            }
            ACTION_PREVIOUS -> {
                PlaybackCommands.onPrevious?.invoke()
                return START_NOT_STICKY
            }
            ACTION_STOP -> {
                RadioEngine.stop()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                intent?.getStringExtra(EXTRA_NAME)?.takeIf { it.isNotBlank() }?.let { stationName = it }
                intent?.getStringExtra(EXTRA_FREQ)?.let { stationFreq = it }
                publishNotification(RadioEngine.state.value.playing, RadioEngine.state.value.buffering)
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        running = false
        scope.cancel()
        session.isActive = false
        session.release()
        super.onDestroy()
    }

    private fun publishNotification(playing: Boolean, buffering: Boolean) {
        if (stationName.isBlank()) return
        session.setMetadata(
            MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, stationName)
                .putString(
                    MediaMetadataCompat.METADATA_KEY_ARTIST,
                    stationFreq.ifBlank { getString(R.string.app_name) },
                )
                .build(),
        )
        session.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or
                        PlaybackStateCompat.ACTION_PAUSE or
                        PlaybackStateCompat.ACTION_PLAY_PAUSE or
                        PlaybackStateCompat.ACTION_STOP or
                        PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                        PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS,
                )
                .setState(
                    if (playing) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED,
                    PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN,
                    if (playing) 1f else 0f,
                )
                .build(),
        )
        val notification = buildNotification(playing, buffering)
        startForeground(NOTIFICATION_ID, notification)
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(playing: Boolean, buffering: Boolean): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val toggle = actionIntent(1, if (playing) ACTION_PAUSE else ACTION_RESUME)
        val prev = actionIntent(2, ACTION_PREVIOUS)
        val next = actionIntent(3, ACTION_NEXT)
        val stop = actionIntent(4, ACTION_STOP)
        val status = when {
            buffering -> getString(R.string.notification_buffering)
            playing -> getString(R.string.notification_playing)
            else -> getString(R.string.notification_paused)
        }
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_radio)
            .setColor(0xFF4556A6.toInt())
            .setContentTitle(stationName)
            .setContentText(status)
            .setSubText(stationFreq.ifBlank { null })
            .setContentIntent(open)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(playing)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(R.drawable.ic_stat_prev, getString(R.string.action_previous), prev)
            .addAction(
                if (playing) R.drawable.ic_stat_pause else R.drawable.ic_stat_play,
                getString(if (playing) R.string.action_pause else R.string.action_play),
                toggle,
            )
            .addAction(R.drawable.ic_stat_next, getString(R.string.action_next), next)
            .addAction(R.drawable.ic_stat_stop, getString(R.string.action_stop), stop)
            .setStyle(
                androidx.media.app.NotificationCompat.MediaStyle()
                    .setMediaSession(session.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2),
            )
            .build()
    }

    private fun actionIntent(requestCode: Int, action: String): PendingIntent = PendingIntent.getService(
        this,
        requestCode,
        Intent(this, PlaybackService::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun radioStart(name: String, freq: String) {
        if (name.isNotBlank()) start(this, name, freq)
    }

    companion object {
        private const val CHANNEL_ID = "playback"
        private const val NOTIFICATION_ID = 0x5241
        const val ACTION_PAUSE = "com.blooming298k.tradio.PAUSE"
        const val ACTION_RESUME = "com.blooming298k.tradio.RESUME"
        const val ACTION_STOP = "com.blooming298k.tradio.STOP"
        const val ACTION_NEXT = "com.blooming298k.tradio.NEXT"
        const val ACTION_PREVIOUS = "com.blooming298k.tradio.PREVIOUS"
        const val EXTRA_NAME = "station_name"
        const val EXTRA_FREQ = "station_freq"

        /** 服务是否活着（用于「暂停时切台只刷新通知、不重新拉起前台服务」）。 */
        @Volatile
        var running: Boolean = false
            private set

        fun start(context: Context, stationName: String, frequency: String) {
            val intent = Intent(context, PlaybackService::class.java)
                .putExtra(EXTRA_NAME, stationName)
                .putExtra(EXTRA_FREQ, frequency)
            context.startForegroundService(intent)
        }

        /** 已经在前台运行时，只把新的台名/频率推过去刷新通知。 */
        fun updateIfRunning(context: Context, stationName: String, frequency: String) {
            if (!running) return
            val intent = Intent(context, PlaybackService::class.java)
                .putExtra(EXTRA_NAME, stationName)
                .putExtra(EXTRA_FREQ, frequency)
            runCatching { context.startService(intent) }
        }
    }
}
