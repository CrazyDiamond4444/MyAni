package com.example.myani.data.response

import com.example.type.ReviewRating

data class MediaReviewEdge(
    val body: String,
    val rating: Int,
    val user: User,
    val userRating: ReviewRating?,
    val createdAt: Int,
    val updatedAt: Int,
    val siteUrl: String,
    val summary: String,
    val score: Int,
    val id: Int,
    val mediaId: Int,
    val userId: Int,
    val ratingAmount: Int
)
