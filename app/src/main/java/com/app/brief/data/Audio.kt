package com.app.brief.data

import com.google.gson.annotations.SerializedName

data class Audio(
    @SerializedName("id") val id: String,
    @SerializedName("podcast") val podcast: Podcast?,
    @SerializedName("title") val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("published_at") val publishedAt: String,
    @SerializedName("duration_seconds") val durationSeconds: Int,
    @SerializedName("website_url") val websiteUrl: String?,
    @SerializedName("artwork_url") val artworkUrl: String?,
    @SerializedName("media") val media: AudioMedia,
)

data class Podcast(
     @SerializedName("id") val id: String,
     @SerializedName("title") val title: String,
     @SerializedName("author_name") val authorName: String,
     @SerializedName("artwork_url") val artworkUrl: String
)

data class AudioMedia(
    @SerializedName("url") val url: String,
    @SerializedName("type") val type: String,
    @SerializedName("length_bytes") val lengthBytes: Int
)

data class Meta(
    @SerializedName("has_more") val hasMore: String,
    @SerializedName("next_cursor") val nextCursor: String
)

data class AudioResponse(
    @SerializedName("data") val audio: List<Audio>? = null,
    @SerializedName("meta") val meta: Meta? = null,
)
