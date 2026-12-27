package com.example.myani.data.response

import com.example.type.ReviewRating

data class Review(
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
    val ratingAmount: Int,
    val mediaId: Int? = null,
    val mediaTitle: String? = null,
    val mediaCover: String? = null
)
