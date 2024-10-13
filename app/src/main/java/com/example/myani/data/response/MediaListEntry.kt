package com.example.myani.data.response

data class MediaListEntry(
    val id: Int?,
    val userId: Int?,
    val mediaId: Int?,
    val status: String?,
    val score: Double?,
    val progress: Int?,
    val progressVolumes: Int?,
    val repeat: Int?,
    val private: Boolean?,
    val hiddenFromStatusLists: Boolean?,
    val customLists: Any?,
    val startedAt: DateNullable?,
    val completedAt: DateNullable?,
    val updatedAt: Int?,
    val createdAt: Int?
)

data class DateNullable(
    val day: Int?,
    val month: Int?,
    val year: Int?
)
