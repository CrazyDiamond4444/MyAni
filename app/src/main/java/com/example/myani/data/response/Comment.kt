package com.example.myani.data.response

data class Comment(
    val id: Int,
    val comment: String?,
    val likeCount: Int?,
    val isLiked: Boolean?,
    val childComments: List<Comment> = emptyList(),
    val user: User,
    val isLocked: Boolean?,
    val createdAt: Int?
)
