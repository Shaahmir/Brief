package com.app.brief.apiservices

import com.app.brief.BuildConfig.NEWS_API_KEY
import com.app.brief.data.NewsResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.worldnewsapi.com/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val newsRetrofitService: NewsApiService = retrofit.create(NewsApiService::class.java)
interface NewsApiService {
    @GET("search-news")
    suspend fun getNews(
        @Header("X-API-KEY") apiKey: String = NEWS_API_KEY,
        @Query("language") language: String = "en",
        @Query("number") number: Int = 30,
        @Query("source-country") country: String = "us"
    ): NewsResponse
}
