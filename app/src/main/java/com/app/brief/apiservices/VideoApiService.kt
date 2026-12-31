package com.app.brief.apiservices

import com.app.brief.BuildConfig.VIDEO_API_KEY
import com.app.brief.data.VideoResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

private val retrofit = Retrofit.Builder()
    .baseUrl("https://newsdata.io/api/1/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val videoRetrofitService: VideoApiService = retrofit.create(VideoApiService::class.java)
interface VideoApiService {
    @GET("latest")
    suspend fun getVideo(
        @Header("X-ACCESS-KEY") apiKey: String = VIDEO_API_KEY,
        @Query("language") language: String = "en",
        @Query("video") video: Int = 1,
        @Query("size") size: Int = 10,
        @Query("domainurl") domain: String = "yorkshireeveningpost.co.uk,news.yahoo.com,fox8live.com,ky3.com,kctv5.com",
        @Query("page") nextPage: Long? = null
    ): VideoResponse
}
