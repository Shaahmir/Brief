package com.app.brief.apiservices

import com.app.brief.BuildConfig.AUDIO_API_KEY
import com.app.brief.data.AudioResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

private val retrofit = Retrofit.Builder()
    .baseUrl("https://api.podcastdataapi.com/v1/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val audioRetrofitService: AudioApiService = retrofit.create(AudioApiService::class.java)
interface AudioApiService {
    @GET("episodes")
    suspend fun getAudio(
        @Header("X-API-KEY") apiKey: String = AUDIO_API_KEY,
        @Query("language") language: String = "en",
        @Query("category") category: String = "news",
        @Query("limit") limit: Int = 30
    ): AudioResponse
}
