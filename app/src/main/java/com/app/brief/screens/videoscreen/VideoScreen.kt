package com.app.brief.screens.videoscreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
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
import com.app.brief.data.Video
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.collections.orEmpty
import androidx.compose.ui.platform.LocalLocale
import com.app.brief.screens.homescreen.ErrorScreen

@Composable
fun VideoScreen(videoViewModel: VideoViewModel, onClick: () -> Unit) {

    val viewState by videoViewModel.video
    val lazyListState = rememberLazyListState()

    LaunchedEffect(Unit) {
        if (viewState.video.isNullOrEmpty()) videoViewModel.fetchVideo()
    }

    LaunchedEffect(lazyListState) {
        snapshotFlow {
            val lastVisibleItem = lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()
            val totalItems = lazyListState.layoutInfo.totalItemsCount
            lastVisibleItem?.index == totalItems - 1
        }.collect { isLast ->
            if (isLast && !viewState.loading){
                videoViewModel.fetchMore()
            }
        }
    }

    Box (modifier = Modifier.fillMaxSize()){
        when {

            viewState.loading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .statusBarsPadding()
                        .align(Alignment.Center)
                )
            }

            viewState.error != null -> {
                ErrorScreen()
            }

            else -> {
                LazyColumn (state = lazyListState) {
                    item { FirstItem() }
                    itemsIndexed(
                        items = viewState.video.orEmpty(),
                        key = { _, video -> video.id }
                    ){ index, video ->
                        if (index != 0 && index != 4 && index != 8 && index != 12) VideoItem(video = video){
                            videoViewModel.playVideo(video)
                            onClick()
                        }
                        else VideoItemFeatured (video = video, index = index){
                            videoViewModel.playVideo(video)
                            onClick()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoItem(video: Video, onPlay: () -> Unit){

    if (video.duplicate) return

    val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(video.publishedAt ?: Date().toString())!!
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
        else -> SimpleDateFormat("dd MMM yyyy", LocalLocale.current.platformLocale).format(date)
    }

    Card (
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        modifier = Modifier.padding(10.dp, 0.dp).fillMaxWidth(),
        onClick = onPlay
    ){
        Row (horizontalArrangement = Arrangement.spacedBy(12.dp)){
            Box(
                modifier = Modifier.weight(0.45f)
            ){
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title.orEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(Color.DarkGray),
                    error = ColorPainter(Color.DarkGray),
                    fallback = ColorPainter(Color.DarkGray),
                )
                Image(
                    painter = painterResource( R.drawable.ic_play_white),
                    contentDescription = "Play button",
                    modifier = Modifier.size(30.dp).align(Alignment.Center),
                )
            }
            Column (
                modifier = Modifier.weight(0.55f),
                verticalArrangement = Arrangement.SpaceBetween
            ){
                Text(
                    text = video.title.orEmpty(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row (
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Text(
                        text = video.sourceName ?: "Brief",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                    Text(
                        text = time,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(25.dp))
}

@Composable
fun VideoItemFeatured(video: Video, index: Int, onPlay: () -> Unit){
    if (video.duplicate && video.description == null) return

    when (index){
        0 -> Headline(text = "Daily Highlights", modifier = Modifier.padding(bottom = 2.dp, start = 10.dp))
        4 -> Headline(text = "Your Watchlist", modifier = Modifier.padding(bottom = 2.dp, start = 10.dp))
        8 -> Headline(text = "Editor's Picks", modifier = Modifier.padding(bottom = 2.dp, start = 10.dp))
        12 -> Headline(text = "World Update", modifier = Modifier.padding(bottom = 2.dp, start = 10.dp))
    }

    Card (
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        modifier = Modifier.padding(10.dp, 0.dp),
        onClick = onPlay
    ){
        Box{
            AsyncImage(
                model = video.thumbnailUrl,
                contentDescription = video.title.orEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop,
                placeholder = ColorPainter(Color.DarkGray),
                error = ColorPainter(Color.DarkGray),
                fallback = ColorPainter(Color.DarkGray),
            )
            Image(
                painter = painterResource( R.drawable.ic_play_white),
                contentDescription = "Play button",
                modifier = Modifier.size(50.dp).align(Alignment.Center),
            )
        }
        Text(
            text = video.title.orEmpty(),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 30.sp,
            modifier = Modifier.padding(top = 10.dp)
        )
        Text(
            text = video.description.orEmpty(),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Spacer (modifier = Modifier.height(35.dp))
}

@Composable
fun FirstItem(){
    Box (
        modifier = Modifier.height(100.dp).fillMaxWidth(),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = "Video News",
            modifier = Modifier.padding(top = 30.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun Headline(text: String, modifier: Modifier = Modifier){
    Row (
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier,
    ){
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Red)
        )
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.W900,
            lineHeight = 36.sp,
            modifier = Modifier.padding(8.dp, 16.dp)
        )
    }
}