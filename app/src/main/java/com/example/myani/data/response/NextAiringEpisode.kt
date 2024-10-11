package com.example.myani.data.response

import androidx.compose.runtime.Immutable

@Immutable
data class NextAiringEpisode(
    val airingAt: Int,
    val episode: Int?,
    val timeUntilAiring: Int
)
