package com.example.myani.data.response

data class MediaRecommendationNode(
    val id: Int,
    val title: Title,
    val coverImage: CoverImage,
    val averageScore: Int,
    val format: String,
    val rating: Int,
    val meanScore: Int,
    val isAdult: Boolean = false,
)