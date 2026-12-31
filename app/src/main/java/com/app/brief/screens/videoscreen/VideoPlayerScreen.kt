package com.app.brief.screens.videoscreen

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.app.brief.R
import com.app.brief.navigation.Screen
import com.app.brief.screens.audioscreen.formatTime
import com.app.brief.screens.homescreen.AppBar
import kotlinx.coroutines.delay
import kotlin.collections.orEmpty
import kotlin.text.orEmpty
import kotlin.time.Duration.Companion.milliseconds

@UnstableApi
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VideoPlayerScreen(
    videoViewModel: VideoViewModel,
    onBack: () -> Unit,
    onSeek: (position: Long) -> Unit
){
    val context = LocalContext.current
    val currentVideo by videoViewModel.currentVideo
    val viewState by videoViewModel.video

    val playWhenReady = videoViewModel.playWhenReady.value
    val currentPosition = videoViewModel.currentPosition.value
    val duration = videoViewModel.duration.value
    val onSeekFinished = videoViewModel::seekTo
    val onPlayPause = videoViewModel::togglePlayback
    val onSkipForward = videoViewModel::skipForward
    val onSkipBackward = videoViewModel::skipBackward

    val title = currentVideo?.title.orEmpty()
    val description = currentVideo?.description.orEmpty()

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

    val interactionSource = remember { MutableInteractionSource() }
    val lazyListState = rememberLazyListState()
    var showControls by rememberSaveable { mutableStateOf(false) }
    var isFullScreen by rememberSaveable { mutableStateOf(false) }
    val activity = context as Activity
    val window = activity.window

    LaunchedEffect (isFullScreen, activity) {
        activity.requestedOrientation = if (isFullScreen) ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        window.decorView.post {
            if (isFullScreen) controller.hide(WindowInsetsCompat.Type.systemBars())
            else controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    DisposableEffect(activity) {
        onDispose {
            if (!activity.isChangingConfigurations){
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowInsetsControllerCompat(window, window.decorView).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    BackHandler {
        if (isFullScreen) isFullScreen = false
        else {
            videoViewModel.player.stop()
            onBack()
        }
    }

    val angle by rememberInfiniteTransition().animateFloat(
        initialValue =  0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing))
    )

    val playerView = remember(context, videoViewModel.player) {
        PlayerView(context).apply {
            useController = false
            controllerAutoShow = false
            player = videoViewModel.player
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
        }
    }

    DisposableEffect(playerView) {
        onDispose {
            playerView.player = null
        }
    }

    LaunchedEffect(showControls) {
        if (showControls){
            delay(3000.milliseconds)
            showControls = false
        }
    }

    val sliderColors = SliderDefaults.colors(
        thumbColor = Color.White,
        activeTrackColor = Color.White,
        inactiveTrackColor = Color.White.copy(alpha = 0.3f),
    )

    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = Color.White,
        contentColor = Color.Black
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ){
        Column (
            modifier = if (isFullScreen) Modifier.fillMaxSize() else Modifier.padding(top = 5.dp)
        ){
            if (!isFullScreen) {
                AppBar(currentRoute = Screen.VideoPlayer.route){
                    onBack()
                    videoViewModel.player.stop()
                }
            }
            Box (
                modifier = if (isFullScreen) Modifier.fillMaxSize() else Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ){
                AndroidView(
                    factory = { playerView },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        view.player = videoViewModel.player
                        view.setOnClickListener { showControls = !showControls }
                    }
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = showControls,
                    enter = fadeIn(),
                    exit = fadeOut()
                ){
                    Column (
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.75f)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ){
                        Column (
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateEnterExit(
                                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp, 0.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatTime(sliderState.value.toLong()),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = formatTime(duration),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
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
                                enabled = duration > 0,
                                interactionSource = interactionSource,
                                thumb = {
                                    SliderDefaults.Thumb(
                                        interactionSource = interactionSource,
                                        enabled = duration > 0,
                                        thumbSize = DpSize(4.dp, 20.dp),
                                        colors = sliderColors
                                    )
                                },
                                track = { state ->
                                    SliderDefaults.Track(
                                        sliderState = state,
                                        modifier = Modifier.height(4.dp),
                                        enabled = duration > 0,
                                        colors = sliderColors
                                    )
                                },
                                modifier = Modifier
                                    .padding(5.dp, 0.dp)
                                    .height(24.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = onSkipBackward,
                                        shape = MaterialShapes.Square.toShape(),
                                        modifier = Modifier.size(56.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        colors = buttonColors
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_replay_10s),
                                            contentDescription = "Replay",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Button(
                                        onClick = onPlayPause,
                                        shape = MaterialShapes.Cookie7Sided.toShape(),
                                        modifier = Modifier
                                            .size(66.dp)
                                            .graphicsLayer {
                                                rotationZ = if (playWhenReady) angle else 0f
                                            },
                                        contentPadding = PaddingValues(0.dp),
                                        colors = buttonColors
                                    ) {
                                        if (playWhenReady) Icon(
                                            painter = painterResource(R.drawable.ic_pause_filled_black),
                                            contentDescription = "Pause",
                                            modifier = Modifier
                                                .size(15.dp)
                                                .graphicsLayer { rotationZ = -angle }
                                        ) else Icon(
                                            painter = painterResource(R.drawable.ic_video_filled),
                                            contentDescription = "Play",
                                            modifier = Modifier
                                                .size(25.dp)
                                                .graphicsLayer { rotationZ = 0f }
                                        )
                                    }
                                    Button(
                                        onClick = onSkipForward,
                                        shape = MaterialShapes.Square.toShape(),
                                        modifier = Modifier.size(56.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        colors = buttonColors
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_forward_10s),
                                            contentDescription = "Forward",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        isFullScreen = !isFullScreen
                                    },
                                    modifier = Modifier.align(Alignment.CenterEnd),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(if (isFullScreen) R.drawable.ic_quit_fullscreen else R.drawable.ic_fullscreen),
                                        contentDescription = "Fullscreen",
                                        modifier = Modifier.size(15.dp),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (!isFullScreen) {
                LazyColumn(state = lazyListState) {
                    item {
                        Column(
                            modifier = Modifier.padding(10.dp, 5.dp)
                        ) {
                            Text(
                                text = title,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 30.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                            Text(
                                text = description,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 3.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Headline(
                            text = "Watch Next",
                            modifier = Modifier.padding(bottom = 2.dp, start = 10.dp)
                        )
                    }
                    items(
                        items = viewState.video.orEmpty().filterNot { it.id == currentVideo?.id }.shuffled().take(5),
                        key = { video -> video.id }
                    ) { video ->
                        VideoItem(video = video) {
                            videoViewModel.playVideo(video)
                        }
                    }
                }
            }
        }
    }
}
