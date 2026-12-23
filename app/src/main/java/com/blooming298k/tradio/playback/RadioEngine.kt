package com.blooming298k.tradio.playback

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackState(
    val playing: Boolean = false,
    val buffering: Boolean = false,
    val errorCode: String? = null,
)

/**
 * 全进程唯一的播放器。ViewModel 与前台服务都通过它控制播放，
 * 这样通知栏暂停、界面暂停不会各自维护一份 ExoPlayer。
 */
object RadioEngine {

    private var appContext: Context? = null
    private var player: ExoPlayer? = null
    private val main = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    private fun ensurePlayer(): ExoPlayer? {
        val context = appContext ?: return null
        player?.let { return it }
        val exo = ExoPlayer.Builder(context).build().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            setHandleAudioBecomingNoisy(true)
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _state.value = _state.value.copy(playing = isPlaying)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    _state.value = _state.value.copy(
                        buffering = playbackState == Player.STATE_BUFFERING,
                    )
                    if (playbackState == Player.STATE_READY) {
                        _state.value = _state.value.copy(errorCode = null)
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    _state.value = PlaybackState(
                        playing = false,
                        buffering = false,
                        errorCode = error.errorCodeName,
                    )
                }
            })
        }
        player = exo
        return exo
    }

    fun play(url: String) {
        main.post {
            val exo = ensurePlayer() ?: return@post
            _state.value = PlaybackState(buffering = true)
            exo.setMediaItem(MediaItem.fromUri(url))
            exo.prepare()
            exo.playWhenReady = true
        }
    }

    fun pause() {
        main.post {
            player?.pause()
            _state.value = _state.value.copy(buffering = false)
        }
    }

    fun resume() {
        main.post { player?.playWhenReady = true }
    }

    fun stop() {
        main.post {
            player?.stop()
            _state.value = PlaybackState()
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorCode = null)
    }

    fun release() {
        main.post {
            player?.release()
            player = null
            _state.value = PlaybackState()
        }
    }
}
