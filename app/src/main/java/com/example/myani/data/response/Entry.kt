package com.example.myani.data.response


data class Entry(
    val score: Double?,
    val status: String?,
    val media: Media,
    val progress: Int,
    val progressVolumes: Int? = null,
    val repeat: Int?,
)
