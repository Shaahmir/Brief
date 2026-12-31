package com.app.brief.data

import com.google.gson.annotations.SerializedName

data class News(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("text") val content: String,
    @SerializedName("summary") val summary: String?,
    @SerializedName("url") val url: String,
    @SerializedName("image") val image: String?,
    @SerializedName("publish_date") val publishedAt: String,
    @SerializedName("author") val author: String?,
    @SerializedName("category") val category: String?,
    @SerializedName("source_country") val sourceCountry: String?,
    @SerializedName("sentiment") val sentiment: Double?,
)

data class NewsResponse(
    @SerializedName("offset") val offset: Int? = null,
    @SerializedName("news") val news: List<News>? = null,
    @SerializedName("available") val nextPage: Int? = null
)
