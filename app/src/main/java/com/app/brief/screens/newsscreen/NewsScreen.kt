package com.app.brief.screens.newsscreen

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.app.brief.data.News
import com.app.brief.screens.homescreen.ErrorScreen
import com.app.brief.ui.theme.FiraSans
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.net.toUri
import androidx.compose.ui.platform.LocalLocale

@Composable
fun NewsScreen() {

    val viewModel: NewsViewModel = viewModel()
    val viewState by viewModel.news

    LaunchedEffect(Unit) {
        if (viewState.news.isNullOrEmpty()) viewModel.fetchNews()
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
                    itemsIndexed(
                        items = viewState.news.orEmpty(),
                        key = { _, news -> news.id }
                    ){ index, news ->
                        if (index != 0) NewsItem(news = news, index = index)
                        else NewsItemFeatured(news = news)
                    }
                }
            }
        }
    }
}

@Composable
fun NewsItem(news: News, index: Int){

    val context = LocalContext.current
    val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(news.publishedAt)!!
    val diff = Date().time - date.time
    val min = diff / (1000 * 60)
    val hours = diff / (1000 * 60 * 60)
    val days = diff / (1000 * 60 * 60 * 24)
    val time = when {
        diff < 0 -> "Just now"
        min < 1 -> "Just now"
        min < 60 -> "${min}m"
        hours < 24 -> "${hours}h"
        days < 7 -> "${days}d"
        else -> SimpleDateFormat("dd MMM yyyy", LocalLocale.current.platformLocale).format(date)
    }

    Card (
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        modifier = Modifier.padding(10.dp, 0.dp),
        onClick = {
            val intent = Intent(Intent.ACTION_VIEW, news.url.toUri())
            context.startActivity(intent)
        }
    ){
        Column {
            if (news.image != null) {
                AsyncImage(
                    model = news.image,
                    contentDescription = news.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(Color.White),
                    error = ColorPainter(Color.White),
                    fallback = ColorPainter(Color.White)
                )
            }
            Text(
                text = news.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 30.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
            Box(
                modifier = Modifier
                    .padding(0.dp, 15.dp)
                    .width(80.dp)
                    .height(1.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Text(
                text = if (news.summary.isNullOrBlank()) news.content
                else news.summary,
                maxLines = 3, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
                color = MaterialTheme.colorScheme.onBackground
            )

            Row (
                modifier = Modifier.padding(top = 20.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = news.author ?: "Brief",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = time,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(30.dp))
    when (index){
        4 -> Headline(text = "Latest News", modifier = Modifier.padding(bottom = 2.dp, start = 10.dp))
        8 -> Headline(text = "Recommended For You", modifier = Modifier.padding(bottom = 2.dp, start = 10.dp))
        12 -> Headline(text = "Top Stories", modifier = Modifier.padding(bottom = 2.dp, start = 10.dp))
        15 -> Headline(text = "Around the World", modifier = Modifier.padding(bottom = 2.dp, start = 10.dp))
    }
}

@Composable
fun NewsItemFeatured (news: News){

    val context = LocalContext.current
    if (news.image == null && news.summary == null) return

    Card (
        shape = RectangleShape,
        onClick = {
            val intent = Intent(Intent.ACTION_VIEW, news.url.toUri())
            context.startActivity(intent)
        }
    ){
            Box {
                AsyncImage(
                    model = news.image,
                    contentDescription = news.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(550.dp)
                        .drawWithCache{
                            onDrawWithContent {
                                drawContent()
                                drawRect(brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                    startY = size.height - 300.dp.toPx(),
                                    endY = size.height
                                ))
                            }
                        },
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(Color.White),
                    error = ColorPainter(Color.White),
                    fallback = ColorPainter(Color.White)
                )
                Column (
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ){
                    ElevatedAssistChip(
                        onClick = {},
                        label = {
                            Text(
                                text = "FEATURED",
                                fontFamily = FiraSans,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color.White
                        )
                    )
                    Text(
                        text = news.title,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 30.sp,
                        color = Color.White
                    )
                    Text(
                        text = news.summary ?: "",
                        maxLines = 3, overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.W400,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFFF6F6F6)
                    )
                }
            }
    }
    Headline(
        text = "Breaking News",
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp, start = 10.dp)
    )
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