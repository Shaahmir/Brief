package com.app.brief.data

import com.google.gson.annotations.SerializedName

data class Video(
    @SerializedName("article_id") val id: String,
    @SerializedName("title") val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("link") val sourceLink: String?,
    @SerializedName("image_url") val thumbnailUrl: String?,
    @SerializedName("video_url") val videoUrl: String,
    @SerializedName("pubDate") val publishedAt: String?,
    @SerializedName("source_name") val sourceName: String?,
    @SerializedName("duplicate") val duplicate: Boolean
)

data class VideoResponse(
    @SerializedName("totalResults") val status: Int? = null,
    @SerializedName("results") val video: List<Video>? = null,
    @SerializedName("nextPage") val nextPage: Long? = null
)
