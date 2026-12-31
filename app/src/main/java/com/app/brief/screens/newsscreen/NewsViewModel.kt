package com.app.brief.screens.newsscreen

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.app.brief.data.News
import androidx.compose.runtime.State
import androidx.lifecycle.viewModelScope
import com.app.brief.apiservices.newsRetrofitService
import kotlinx.coroutines.launch

data class NewsState(
    val news: List<News>? = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

class NewsViewModel : ViewModel() {
    private val _news = mutableStateOf(NewsState())
    val news: State<NewsState>  = _news

    fun fetchNews() {
        viewModelScope.launch {
            try {
                val fetchedNews = newsRetrofitService.getNews().news

                _news.value = _news.value.copy(
                    news = fetchedNews,
                    loading = false,
                    error = null
                )
            } catch (e: Exception) {
                _news.value = _news.value.copy(
                    loading = false,
                    error = "ERROR: ${e.message}"
                )
            }
        }
    }
}
