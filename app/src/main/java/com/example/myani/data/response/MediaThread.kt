package com.example.myani.data.response

data class MediaThread(
    val id: Int,
    val title: String,
    val body: String,
    val viewCount: Int,
    val likeCount: Int,
    val isLiked: Boolean,
    val isSubscribed: Boolean,
    val totalReplies: Int,
    val isLocked: Boolean,
    val user: User,
    val createdAt: Int
)