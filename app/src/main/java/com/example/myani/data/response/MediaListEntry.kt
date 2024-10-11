package com.example.myani.data.response

data class MediaListEntry(
    val id: Int,
    val userId: Int,
    val mediaId: Int,
    val status: MediaListStatus,
    val score: Double,
    val progress: Int,
    val progressVolumes: Int,
    val repeat: Int,
    val private: Boolean,
    val hiddenFromStatusLists: Boolean,
    val customLists: List<String>,
    val startedAt: Date,
    val completedAt: Date,
    val updatedAt: Int,
    val createdAt: Int
)
