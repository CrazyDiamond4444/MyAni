package com.example.myani.data.response

data class StaffMediaNode(
    val id: Int,
    val title: Title,
    val coverImage: CoverImage,
    val averageScore: Int?,
    val mediaListEntry: MediaListEntry?,
    val format: String,

)