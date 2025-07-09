package com.example.myani.data.response

data class Message(
    val id: Int,
    val isLiked: Boolean?,
    val message: String?,
    val replies: List<Reply?>? = listOf(),
    val likeCount: Int,
)

data class Reply(
    val id: Int?,
    val likeCount: Int?,
    val isLiked: Boolean?,
    val text: String?,
    val user: User?,
)
