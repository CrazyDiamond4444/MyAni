package com.example.myani.data.response

data class Entry(
    val score: Double?,
    val status: MediaListStatus,
    val media: Media,
    val progress: Int
)
