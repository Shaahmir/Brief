package com.app.brief.screens.audioscreen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.app.brief.R
import com.app.brief.navigation.Screen
import com.app.brief.screens.homescreen.AppBar

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AudioPlayerScreen(
    audioViewModel: AudioViewModel,
    onBack: () -> Unit,
    onSeek: (position: Long) -> Unit
){
    val currentAudio by audioViewModel.currentAudio

    val playWhenReady = audioViewModel.playWhenReady.value
    val currentPosition = audioViewModel.currentPosition.value
    val duration = audioViewModel.duration.value
    val onSeekFinished = audioViewModel::seekTo
    val onPlayPause = audioViewModel::togglePlayback
    val onSkipForward = audioViewModel::skipForward
    val onSkipBackward = audioViewModel::skipBackward

    val title = currentAudio?.title.orEmpty()
    val author = currentAudio?.podcast?.authorName.orEmpty()
    val thumbnail = currentAudio?.artworkUrl.orEmpty()

    val maxDuration = duration.coerceAtLeast(1L).toFloat()
    val sliderState = key (duration) {
        rememberSliderState(
            value = currentPosition.toFloat().coerceIn(0f, maxDuration),
            trackRange = 0f..maxDuration
        )
    }

    LaunchedEffect(currentPosition) {
        if (!sliderState.isDragging){
            sliderState.value = currentPosition.toFloat().coerceIn(0f, maxDuration)
        }
    }

    val angle by rememberInfiniteTransition().animateFloat(
        initialValue =  0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing))
    )

    Box (modifier = Modifier.fillMaxSize()) {
        Column {
            AppBar(currentRoute = Screen.AudioPlayer.route) {
                onBack()
            }
            Column(
                modifier = Modifier.padding(top = 20.dp, start = 20.dp, end = 20.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = thumbnail,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                        placeholder = ColorPainter(Color.DarkGray),
                        error = ColorPainter(Color.DarkGray),
                        fallback = ColorPainter(Color.DarkGray)
                    )
                }
                Column(
                    modifier = Modifier.padding(0.dp, 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 24.sp,
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = author
                    )
                }
                Slider(
                    state = sliderState,
                    onValueChange = { newValue ->
                        sliderState.value = newValue
                        onSeek(newValue.toLong())
                    },
                    onValueChangeFinished = {
                        onSeekFinished(sliderState.value.toLong())
                    },
                    enabled = duration > 0
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formatTime(sliderState.value.toLong()))
                    Text(text = formatTime(duration))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onSkipBackward,
                        shape = MaterialShapes.Square.toShape(),
                        modifier = Modifier.size(86.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_replay_10s),
                            contentDescription = "Replay",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Button(
                        onClick = onPlayPause,
                        shape = MaterialShapes.Cookie7Sided.toShape(),
                        modifier = Modifier.size(96.dp)
                            .graphicsLayer { rotationZ = if (playWhenReady) angle else 0f },
                    ) {
                        if (playWhenReady) Icon(
                            painter = painterResource(R.drawable.ic_pause_filled_black),
                            contentDescription = "Pause",
                            modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = -angle }
                        ) else Icon(
                            painter = painterResource(R.drawable.ic_video_filled),
                            contentDescription = "Play",
                            modifier = Modifier.size(30.dp).graphicsLayer { rotationZ = 0f }
                        )
                    }
                    Button(
                        onClick = onSkipForward,
                        shape = MaterialShapes.Square.toShape(),
                        modifier = Modifier.size(86.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_forward_10s),
                            contentDescription = "Forward",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun formatTime(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val hours = minutes / 60
    val remainingMinutes = minutes % 60

    return if (hours > 0){
        String.format(
            LocalLocale.current.platformLocale,
            "%d:%02d:%02d",
            hours,
            remainingMinutes,
            seconds
        )
    } else {
        String.format(
            LocalLocale.current.platformLocale,
            "%02d:%02d",
            minutes,
            seconds
        )
    }
}
