package com.example.myani.data.response

import com.example.type.NotificationType


data class Notification(
    val onAiringNotification: onAiringNotification?,
    val onFollowingNotification: onFollowingNotification?,
    val onActivityMessageNotification: onActivityMessageNotification?,
    val onActivityReplyNotification: onActivityReplyNotification?
)

data class onAiringNotification(
    val id: Int? = null,
    val type: NotificationType? = NotificationType.AIRING,
    val animeId: Int? = null,
    val episode: Int? = null,
    val contexts: List<String?>? = listOf(),
    val createdAt: Int? = null,
    val media: Media? = null,
)

data class onFollowingNotification(
    val id: Int,
    val userId: Int,
    val type: NotificationType? = NotificationType.FOLLOWING,
    val context: String?,
    val createdAt: Int?,
    val user: User?,
)


data class onActivityMessageNotification(
    val id: Int,
    val userId: Int,
    val type: NotificationType? = NotificationType.ACTIVITY_MESSAGE,
    val activityId: Int,
    val context: String?,
    val createdAt: Int?,
    val message: Message?,
    val user: User?,
)

data class onActivityReplyNotification(
    val id: Int,
    val userId: Int,
    val type: NotificationType? = NotificationType.ACTIVITY_REPLY,
    val activityId: Int,
    val context: String?,
    val createdAt: Int?,
    val activity: Activity?,
    val user: User?,
)

