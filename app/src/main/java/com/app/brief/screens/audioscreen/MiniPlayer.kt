package com.app.brief.screens.audioscreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.app.brief.R

@Composable
fun MiniPlayer(
    audioViewModel: AudioViewModel,
    onClick: () -> Unit
){
    val currentAudio by audioViewModel.currentAudio
    val isPlaying by audioViewModel.playWhenReady

    val title = currentAudio?.title.orEmpty()
    val author = currentAudio?.podcast?.authorName.orEmpty()
    val thumbnail = currentAudio?.artworkUrl.orEmpty()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(2.dp)
            .height(72.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
    ){
        AsyncImage(
            model = thumbnail,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize().blur(50.dp).graphicsLayer{ alpha = 0.95f}
        )
        Box(
            modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.15f))
        )
        Row (
            modifier = Modifier.matchParentSize().padding(start = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            AsyncImage(
                model = thumbnail,
                contentDescription = title,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(5.dp)),
                contentScale = ContentScale.Crop,
                placeholder = ColorPainter(Color.DarkGray),
                error = ColorPainter(Color.DarkGray),
                fallback = ColorPainter(Color.DarkGray)
            )
            Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                Text(
                    text = title,
                    maxLines = 1,
                    modifier = Modifier.width(200.dp).basicMarquee(iterations = Int.MAX_VALUE),
                    color = Color.White
                )
                Text(
                    text = author,
                    color = Color.White
                )
            }
            TextButton(
                onClick = audioViewModel::togglePlayback,
                modifier = Modifier.padding(end = 10.dp)
            ) {
                Image(
                    painter = painterResource(
                        if (isPlaying) R.drawable.ic_pause_filled_white
                        else R.drawable.ic_play_filled_white
                    ),
                    contentDescription = "Media button",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
