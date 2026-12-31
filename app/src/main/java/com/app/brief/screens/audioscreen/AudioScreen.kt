package com.app.brief.screens.audioscreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import kotlin.collections.orEmpty
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.app.brief.R
import com.app.brief.data.Audio
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.text.orEmpty
import androidx.compose.ui.platform.LocalLocale
import com.app.brief.screens.homescreen.ErrorScreen

@Composable
fun AudioScreen(audioViewModel: AudioViewModel) {

    val viewState by audioViewModel.audio

    LaunchedEffect(Unit) {
        if (viewState.audio.isNullOrEmpty()) audioViewModel.fetchAudio()
    }

    Box (modifier = Modifier.fillMaxSize()){
        when {

            viewState.loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.statusBarsPadding().align(Alignment.Center)
                )
            }

            viewState.error != null -> {
                ErrorScreen()
            }

            else -> {
                LazyColumn {
                    item { FirstItem() }
                    itemsIndexed(
                        items = viewState.audio.orEmpty(),
                        key = { _, news -> news.id }
                    ){ index, audio ->
                        if (index != 0) AudioItem(audio = audio){
                            audioViewModel.playAudio(audio)
                        } else AudioItemFeatured(audio = audio){
                            audioViewModel.playAudio(audio)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioItem(audio: Audio, onPlay: () -> Unit){

    if(audio.title.isNullOrBlank()) return

    val date = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.US).parse(audio.publishedAt ?: Date().toString())!!
    val diff = Date().time - date.time
    val min = diff / (1000 * 60)
    val hours = diff / (1000 * 60 * 60)
    val days = diff / (1000 * 60 * 60 * 24)
    val time = when {
        diff < 0 -> "Just now"
        min < 1 -> "Just now"
        min < 60 -> "${min}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("dd MMM", LocalLocale.current.platformLocale).format(date)
    }

    Card (
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        modifier = Modifier.padding(10.dp, 0.dp).fillMaxWidth()
    ){
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box (
                modifier = Modifier.weight(0.4f).aspectRatio(1f)
            ) {
                AsyncImage(
                    model = audio.artworkUrl,
                    contentDescription = audio.title.orEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(Color.DarkGray),
                    error = ColorPainter(Color.DarkGray),
                    fallback = ColorPainter(Color.DarkGray)
                )
            }
            Column(
                modifier = Modifier.weight(0.6f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = audio.title.orEmpty(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier.padding(top = 20.dp)
                    ) {
                        Text(
                            text = audio.podcast?.authorName ?: "Brief",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                        Text(
                            text = time,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier.padding(bottom = 15.dp, end = 10.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onPlay)
                    ){
                        Image(
                            painter = painterResource(
                                if (isSystemInDarkTheme()) R.drawable.ic_play_white
                                else R.drawable.ic_play_black
                            ),
                            contentDescription = "Play button",
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(25.dp))
}

@Composable
fun AudioItemFeatured(audio: Audio, onPlay: () -> Unit){

    if(audio.title.isNullOrBlank()) return

    Card (
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        modifier = Modifier.padding(10.dp, 0.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box (
                modifier = Modifier.weight(0.47f).aspectRatio(1f)
            ) {
                AsyncImage(
                    model = audio.artworkUrl,
                    contentDescription = audio.title.orEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(Color.DarkGray),
                    error = ColorPainter(Color.DarkGray),
                    fallback = ColorPainter(Color.DarkGray)
                )
            }
            Column(
                modifier = Modifier.weight(0.53f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Featured Show",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 2.dp)
                )
                Text(
                    text = audio.title.orEmpty(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 30.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp, start = 2.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth()
                ){
                    Row (
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                if (isSystemInDarkTheme()) R.drawable.ic_play_filled_black
                                else R.drawable.ic_play_filled_white
                            ),
                            contentDescription = "Play button",
                            modifier = Modifier.size(12.dp)
                        )
                        Text("Play")
                    }
                }
            }
        }
    }
    Spacer (modifier = Modifier.height(15.dp))
    Row (
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.padding(bottom = 5.dp, start = 10.dp),
    ){
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Red)
        )
        Text(
            text = "Latest Episodes",
            fontSize = 20.sp,
            fontWeight = FontWeight.W900,
            lineHeight = 36.sp,
            modifier = Modifier.padding(8.dp, 16.dp)
        )
    }
}

@Composable
fun FirstItem(){
    Box (
        modifier = Modifier.height(100.dp).fillMaxWidth(),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = "Audio News",
            modifier = Modifier.padding(top = 30.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
