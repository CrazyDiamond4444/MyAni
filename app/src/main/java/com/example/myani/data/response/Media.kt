package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class Media(
    val id: Int,
    val title: Title,
    val coverImage: CoverImage,
    val averageScore: Int?,
    val isAdult: Boolean,
    val genres: List<String?>,
    val episodes: Int?,
    val bannerImage: String?,
    val nextAiringEpisode: NextAiringEpisode?,
    val isFavourite: Boolean,
    val isFavouriteBlocked: Boolean,
    val mediaListEntry: MediaListEntry?,
    val status: String,
    val format: String,
    val meanScore: Int?
)

