package com.app.brief.screens.audioscreen

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import com.app.brief.data.Audio
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.app.brief.apiservices.audioRetrofitService
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class AudioState(
    val audio: List<Audio>? = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

class AudioViewModel(application: Application) : AndroidViewModel(application) {
    private val _audio = mutableStateOf(AudioState())
    val audio: State<AudioState> = _audio

    val player = ExoPlayer.Builder(application).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
    }

    private val _isPlaying = mutableStateOf(false)
    var isPlaying: State<Boolean> = _isPlaying

    private val _isBuffering = mutableStateOf(false)
    var isBuffering: State<Boolean> = _isBuffering

    private val _currentAudio = mutableStateOf<Audio?>(null)
    var currentAudio: State<Audio?> = _currentAudio

    private val _currentPosition = mutableLongStateOf(0L)
    var currentPosition: State<Long> = _currentPosition

    private val _duration = mutableLongStateOf(0L)
    var duration: State<Long> = _duration

    private val _isSeeking = mutableStateOf(false)
    var isSeeking: State<Boolean> = _isSeeking

    private val _playWhenReady = mutableStateOf(false)
    val playWhenReady: State<Boolean> = _playWhenReady

    init {
        player.addListener(object : Player.Listener {

            override fun onIsPlayingChanged(playing: Boolean) {
                _isPlaying.value = playing
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                _currentPosition.longValue = 0L
                updateDuration()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                _isBuffering.value = playbackState == Player.STATE_BUFFERING
                updateDuration()
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                _playWhenReady.value = playWhenReady
            }

            override fun onPlayerError(error: PlaybackException) {
                _audio.value = _audio.value.copy(
                    error = "ERROR: ${error.message}"
                )
            }
        })
        viewModelScope.launch {
            while (true) {
                if (isActive) {
                    if (!_isSeeking.value) {
                        _currentPosition.longValue = player.currentPosition.coerceAtLeast(0L)
                        updateDuration()
                    }
                }
                delay(500.milliseconds)
            }
        }
    }

    fun fetchAudio() {
        viewModelScope.launch {
            try {
                val fetchedAudio = audioRetrofitService.getAudio().audio

                _audio.value = _audio.value.copy(
                    audio = fetchedAudio,
                    loading = false,
                    error = null
                )
            } catch (e: Exception) {
                _audio.value = _audio.value.copy(
                    loading = false,
                    error = "ERROR: ${e.message}"
                )
            }
        }
    }

    fun playAudio(audio: Audio) {

        if (_currentAudio.value == audio){
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
            player.play()
            return
        }

        player.stop()
        player.clearMediaItems()

        _currentAudio.value = audio
        _currentPosition.longValue = 0L
        _duration.longValue = 0L

        player.setMediaItem(MediaItem.fromUri(audio.media.url))
        player.prepare()
        player.play()
    }

    fun togglePlayback() {
        if (player.isPlaying) player.pause()
        else player.play()
    }

    fun startSeeking() {
        _isSeeking.value = true
    }

    fun updatePosition(position: Long) {
        _currentPosition.longValue = position.coerceIn(
            0L,
            _duration.longValue.coerceAtLeast(0L)
        )
    }

    fun seekTo(position: Long) {
        val safePosition = position.coerceIn(0L,_duration.longValue.coerceAtLeast(0L))
        player.seekTo(safePosition)
        _currentPosition.longValue = safePosition
        _isSeeking.value = false
    }

    fun skipForward() {
        player.seekTo(
            (player.currentPosition + 10_000L).coerceAtMost(
                player.duration.coerceAtLeast(0L)
            )
        )
    }

    fun skipBackward() {
        player.seekTo(
            (player.currentPosition - 10_000L).coerceAtLeast(0L)
        )
    }

    fun stopPlayback(){
        player.stop()
        player.clearMediaItems()
        _currentPosition.longValue = 0L
        _duration.longValue = 0L
        _currentAudio.value = null
    }

    private fun updateDuration(){
        _duration.longValue = player.duration.takeIf { it > 0L } ?: 0L
    }

    override fun onCleared() {
        player.release()
    }
}
