package com.app.brief.navigation

import androidx.annotation.DrawableRes
import com.app.brief.R

sealed class Screen (val title: String, val route: String) {
    sealed class HomeScreen(val homeTitle: String, val homeRoute: String,  @DrawableRes val icon: Int) : Screen(homeTitle, homeRoute){
        object News : HomeScreen("News", "NewsScreen", R.drawable.ic_home_outlined)
        object Video : HomeScreen("Video", "VideoScreen", R.drawable.ic_video_outlined)
        object Audio : HomeScreen("Audio", "AudioScreen", R.drawable.ic_audio_outlined)
    }
    object AudioPlayer : Screen("Audio News", "AudioPlayer")
    object VideoPlayer : Screen("Video News", "VideoPlayer")
}

val bottomBarScreen = listOf(
    Screen.HomeScreen.News,
    Screen.HomeScreen.Video,
    Screen.HomeScreen.Audio,
)
