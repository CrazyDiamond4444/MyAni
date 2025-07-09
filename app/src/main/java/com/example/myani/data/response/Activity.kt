package com.example.myani.data.response

data class Activity(
    val onTextActivity: onTextActivity?,
    val onListActivity: onListActivity?,
    val onMessageActivity: onMessageActivity?,
)

data class onTextActivity(
    val id: Int,
    val isLiked: Boolean?,
    val likeCount: Int,
    val replyCount: Int,
    val text: String?,
    val user: User?,
)

data class onListActivity(
    val id: Int,
    val isLiked: Boolean?,
    val likeCount: Int,
    val media: Media?,
    val replyCount: Int,
    val progress: String?,
    val user: User?,
)

data class onMessageActivity(
    val id: Int,
    val isLiked: Boolean?,
    val likeCount: Int,
    val message: String?,
    val messenger: User?,
    val replyCount: Int,
)
