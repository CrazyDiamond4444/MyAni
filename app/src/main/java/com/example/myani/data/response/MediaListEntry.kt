package com.example.myani.data.response

import com.example.myani.helper.NameBooleanPair
import com.example.type.MediaListStatus

data class MediaListEntry(
    val id: Int?,
    val userId: Int?,
    val mediaId: Int?,
    val status: MediaListStatus?,
    val score: Double?,
    val progress: Int?,
    val progressVolumes: Int?,
    val repeat: Int?,
    val private: Boolean?,
    val hiddenFromStatusLists: Boolean?,
    val customLists: List<NameBooleanPair>?,
    val startedAt: DateNullable?,
    val completedAt: DateNullable?,
    val updatedAt: Int?,
    val createdAt: Int?,
    val notes: String? = null
)

data class DateNullable(
    val day: Int?,
    val month: Int?,
    val year: Int?
)
