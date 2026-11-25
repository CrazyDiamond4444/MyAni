package com.example.myani.data.response

data class ThreadDetail(
    val id: Int?,
    val body: String?,
    val createdAt: Int?,
    val isLiked: Boolean?,
    val likesCount: Int?,
    val isLocked: Boolean? = null,
    val user: User?
)