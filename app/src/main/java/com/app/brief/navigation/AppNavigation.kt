package com.app.brief.navigation

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.app.brief.screens.audioscreen.AudioScreen
import com.app.brief.screens.audioscreen.AudioViewModel
import com.app.brief.screens.audioscreen.MiniPlayer
import com.app.brief.screens.audioscreen.AudioPlayerScreen
import com.app.brief.screens.newsscreen.NewsScreen
import com.app.brief.screens.videoscreen.VideoPlayerScreen
import com.app.brief.screens.videoscreen.VideoScreen
import com.app.brief.screens.videoscreen.VideoViewModel

@OptIn(UnstableApi::class)
@Composable
fun AppNavigation (navController: NavHostController){

    val audioViewModel: AudioViewModel = viewModel()
    val videoViewModel: VideoViewModel = viewModel()
    val currentAudio by audioViewModel.currentAudio
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    Box (modifier = Modifier.fillMaxSize()){
        NavHost (
            navController = navController,
            startDestination = Screen.HomeScreen.News.route,
            enterTransition = {
                val (initialIndex, targetIndex) = navigationIndex(initialState, targetState)

                if (initialIndex != -1 && targetIndex != -1){
                    slideIntoContainer(
                        if (targetIndex > initialIndex) AnimatedContentTransitionScope.SlideDirection.Left
                        else AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    )
                } else fadeIn(tween(200))
            },
            exitTransition = {
                val (initialIndex, targetIndex) = navigationIndex(initialState, targetState)

                if (initialIndex != -1 && targetIndex != -1){
                    slideOutOfContainer(
                        if (targetIndex > initialIndex) AnimatedContentTransitionScope.SlideDirection.Left
                        else AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    )
                } else fadeOut(tween(200))
            }
        ){
            composable(Screen.HomeScreen.News.route){
                NewsScreen()
            }

            composable(Screen.HomeScreen.Video.route){
                VideoScreen(videoViewModel = videoViewModel){
                    audioViewModel.stopPlayback()
                    navController.navigate(Screen.VideoPlayer.route)
                }
            }

            composable(Screen.HomeScreen.Audio.route){
                AudioScreen(audioViewModel = audioViewModel)
            }

            composable(
                route = Screen.AudioPlayer.route,
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(300)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(300)
                    )
                }
            ){
                AudioPlayerScreen (
                    audioViewModel = audioViewModel,
                    onBack = { navController.navigateUp()},
                    onSeek = { position ->
                        audioViewModel.startSeeking()
                        audioViewModel.updatePosition(position)
                    }
                )
            }

            composable(
                route = Screen.VideoPlayer.route,
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(300)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(300)
                    )
                }
            ){
                VideoPlayerScreen (
                    videoViewModel = videoViewModel,
                    onBack = { navController.navigateUp() },
                    onSeek = { position ->
                        videoViewModel.startSeeking()
                        videoViewModel.updatePosition(position)
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = currentAudio != null && navBackStackEntry?.destination?.route != Screen.AudioPlayer.route && navBackStackEntry?.destination?.route != Screen.VideoPlayer.route,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically (initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically (targetOffsetY = { it }) + fadeOut(),
        ){
            MiniPlayer(audioViewModel = audioViewModel){
                navController.navigate(Screen.AudioPlayer.route)
            }
        }
    }
}

fun navigationIndex(initialState: NavBackStackEntry, targetState: NavBackStackEntry): List<Int> {
    val initial = initialState.destination.route
    val target = targetState.destination.route

    val initialIndex = when (initial){
        Screen.HomeScreen.News.route -> 0
        Screen.HomeScreen.Video.route -> 1
        Screen.HomeScreen.Audio.route -> 2
        else  -> -1
    }

    val targetIndex = when (target){
        Screen.HomeScreen.News.route -> 0
        Screen.HomeScreen.Video.route -> 1
        Screen.HomeScreen.Audio.route -> 2
        else -> -1
    }

    return listOf(initialIndex, targetIndex)
}
