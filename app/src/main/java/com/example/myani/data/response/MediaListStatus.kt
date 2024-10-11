package com.example.myani.data.response

data class MediaListStatus(
    val rawValue: String,
    val CURRENT: String = "CURRENT",
    val PLANNING: String = "PLANNING",
    val COMPLETED: String = "COMPLETED",
    val DROPPED: String = "DROPPED",
    val PAUSED: String = "PAUSED",
    val REPEATING: String = "REPEATING",
)
