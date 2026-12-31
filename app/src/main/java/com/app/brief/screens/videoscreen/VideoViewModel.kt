package com.app.brief.screens.videoscreen

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.app.brief.apiservices.videoRetrofitService
import com.app.brief.data.Video
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class VideoState(
    val video: List<Video>? = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

class VideoViewModel(application: Application) : AndroidViewModel(application) {
    private val _video = mutableStateOf(VideoState())
    val video: State<VideoState> = _video

    val player = ExoPlayer.Builder(application).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
    }

    private val _isPlaying = mutableStateOf(false)
    var isPlaying: State<Boolean> = _isPlaying

    private val _isBuffering = mutableStateOf(false)
    var isBuffering: State<Boolean> = _isBuffering

    private val _currentVideo = mutableStateOf<Video?>(null)
    var currentVideo: State<Video?> = _currentVideo

    private val _currentPosition = mutableLongStateOf(0L)
    var currentPosition: State<Long> = _currentPosition

    private val _duration = mutableLongStateOf(0L)
    var duration: State<Long> = _duration

    private val _isSeeking = mutableStateOf(false)
    var isSeeking: State<Boolean> = _isSeeking

    private val _playWhenReady = mutableStateOf(false)
    val playWhenReady: State<Boolean> = _playWhenReady

    var nextPage: Long? = null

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
                _video.value = _video.value.copy(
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

    fun fetchVideo() {
        viewModelScope.launch {
            try {
                val videoResponse = videoRetrofitService.getVideo()
                val fetchedVideo = videoResponse.video?.filterNot { it.duplicate }?.distinctBy { it.id }
                nextPage = videoResponse.nextPage

                _video.value = _video.value.copy(
                    video = fetchedVideo,
                    loading = false,
                    error = null
                )
            } catch (e: Exception) {
                _video.value = _video.value.copy(
                    loading = false,
                    error = "ERROR: ${e.message}"
                )
            }
        }
    }

    fun fetchMore(){
        viewModelScope.launch {
            try {
                val videoResponse = videoRetrofitService.getVideo(nextPage = nextPage)
                val fetchedVideo = videoResponse.video
                nextPage = videoResponse.nextPage

                _video.value = _video.value.copy(
                    video = (_video.value.video.orEmpty() + fetchedVideo.orEmpty()).filterNot { it.duplicate }.distinctBy { it.id },
                    loading = false,
                    error = null
                )
            } catch (e: Exception) {
                _video.value = _video.value.copy(
                    loading = false,
                    error = "ERROR: ${e.message}"
                )
            }
        }
    }

    fun playVideo(video: Video) {

        if (_currentVideo.value == video){
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
            player.play()
            return
        }

        player.stop()
        player.clearMediaItems()

        _currentVideo.value = video
        _currentPosition.longValue = 0L
        _duration.longValue = 0L

        player.setMediaItem(MediaItem.fromUri(video.videoUrl))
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
        _currentVideo.value = null
    }

    private fun updateDuration(){
        _duration.longValue = player.duration.takeIf { it > 0L } ?: 0L
    }

    override fun onCleared() {
        player.release()
    }
}
