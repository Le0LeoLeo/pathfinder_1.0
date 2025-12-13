package com.youthcareerguide.app.interview.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

/**
 * 中央化管理錄音檔播放，提供播放狀態與事件。
 */
class InterviewAudioPlayer(context: Context) {

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<PlayerEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> updateState(isBuffering = true)
                Player.STATE_READY -> updateState(isBuffering = false, durationMs = exoPlayer.duration.coerceAtLeast(0))
                Player.STATE_ENDED -> {
                    updateState(isPlaying = false, positionMs = exoPlayer.duration)
                    scope.launch { _events.emit(PlayerEvent.Completed) }
                }
            }
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            updateState(isPlaying = playWhenReady && exoPlayer.playbackState == Player.STATE_READY)
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            val message = error.errorCodeName ?: error.message ?: "播放失敗"
            updateState(isPlaying = false, isBuffering = false, errorMessage = message)
            scope.launch { _events.emit(PlayerEvent.Error(message)) }
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            updateState(playbackSpeed = playbackParameters.speed)
        }
    }

    init {
        exoPlayer.addListener(playerListener)
        scope.launch {
            while (isActive) {
                val currentPosition = exoPlayer.currentPosition.coerceAtLeast(0L)
                val buffered = exoPlayer.bufferedPosition.coerceAtLeast(0L)
                updateState(positionMs = currentPosition, bufferedPositionMs = buffered)
                delay(200)
            }
        }
    }

    fun play(path: String) {
        val file = File(path)
        if (!file.exists()) {
            val message = "找不到音訊檔案"
            updateState(errorMessage = message, isPlaying = false, isBuffering = false)
            scope.launch { _events.emit(PlayerEvent.Error(message)) }
            return
        }
        val mediaItem = MediaItem.fromUri(Uri.fromFile(file))
        exoPlayer.apply {
            stop()
            clearMediaItems()
            setMediaItem(mediaItem)
            prepare()
            play()
        }
        updateState(currentSourcePath = path, isPlaying = true, isBuffering = true, errorMessage = null)
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) {
            exoPlayer.pause()
            updateState(isPlaying = false)
        } else {
            exoPlayer.playWhenReady = true
            updateState(isPlaying = true)
        }
    }

    fun seekTo(positionMs: Long) {
        val duration = exoPlayer.duration.takeIf { it > 0 } ?: Long.MAX_VALUE
        exoPlayer.seekTo(positionMs.coerceIn(0, duration))
    }

    fun seekBy(offsetMs: Long) {
        val target = exoPlayer.currentPosition + offsetMs
        val duration = exoPlayer.duration.takeIf { it > 0 } ?: Long.MAX_VALUE
        exoPlayer.seekTo(target.coerceIn(0, duration))
    }

    fun setSpeed(speed: Float) {
        exoPlayer.playbackParameters = PlaybackParameters(speed)
        updateState(playbackSpeed = speed)
    }

    fun clearError() {
        updateState(errorMessage = null)
    }

    fun stop() {
        exoPlayer.stop()
        updateState(isPlaying = false, positionMs = 0L)
    }

    fun release() {
        exoPlayer.removeListener(playerListener)
        exoPlayer.release()
        scope.cancel()
    }

    private fun updateState(
        currentSourcePath: String? = _state.value.currentSourcePath,
        isPlaying: Boolean = _state.value.isPlaying,
        isBuffering: Boolean = _state.value.isBuffering,
        durationMs: Long = _state.value.durationMs,
        positionMs: Long = _state.value.positionMs,
        bufferedPositionMs: Long = _state.value.bufferedPositionMs,
        playbackSpeed: Float = _state.value.playbackSpeed,
        errorMessage: String? = _state.value.errorMessage
    ) {
        _state.value = PlaybackState(
            currentSourcePath = currentSourcePath,
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            durationMs = durationMs,
            positionMs = positionMs,
            bufferedPositionMs = bufferedPositionMs,
            playbackSpeed = playbackSpeed,
            errorMessage = errorMessage
        )
    }

    data class PlaybackState(
        val currentSourcePath: String? = null,
        val isPlaying: Boolean = false,
        val isBuffering: Boolean = false,
        val durationMs: Long = 0L,
        val positionMs: Long = 0L,
        val bufferedPositionMs: Long = 0L,
        val playbackSpeed: Float = 1f,
        val errorMessage: String? = null
    )

    sealed interface PlayerEvent {
        data class Error(val message: String) : PlayerEvent
        object Completed : PlayerEvent
    }

    companion object {
        val AVAILABLE_SPEEDS = listOf(0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f)
    }
}

