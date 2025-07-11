package com.example.myani.data.response

import com.example.type.NotificationType


data class PagedNotification(
    val pageInfo: PageInfo,
    val notifications: List<Notification>?
)

data class Notification(
    val onAiringNotification: onAiringNotification?,
    val onFollowingNotification: onFollowingNotification?,
    val onActivityMessageNotification: onActivityMessageNotification?,
    val onActivityMentionNotification: onActivityMentionNotification?,
    val onActivityReplyNotification: onActivityReplyNotification?,
    val onActivityReplySubscribedNotification: onActivityReplySubscribedNotification?,
    val onActivityLikeNotification: onActivityLikeNotification?,
    val onActivityReplyLikeNotification: onActivityReplyLikeNotification?,
    val onThreadCommentMentionNotification: onThreadCommentMentionNotification?,
    val onThreadCommentReplyNotification: onThreadCommentReplyNotification?,
    val onThreadCommentSubscribedNotification: onThreadCommentSubscribedNotification?,
    val onThreadCommentLikeNotification: onThreadCommentLikeNotification?,
    val onThreadLikeNotification: onThreadLikeNotification?,
    val onRelatedMediaAdditionNotification: onRelatedMediaAdditionNotification?,
    val onMediaDataChangeNotification: onMediaDataChangeNotification?,
    val onMediaMergeNotification: onMediaMergeNotification?,
    val onMediaDeletionNotification: onMediaDeletionNotification?,
)

data class onAiringNotification(
    val id: Int? = null,
    val type: NotificationType?,
    val animeId: Int? = null,
    val episode: Int? = null,
    val contexts: List<String?>? = listOf(),
    val createdAt: Int? = null,
    val media: NotificationMedia? = null,
)

data class onFollowingNotification(
    val id: Int,
    val userId: Int,
    val type: NotificationType?,
    val context: String?,
    val createdAt: Int?,
    val user: User2?,
)


data class onActivityMessageNotification(
    val id: Int,
    val userId: Int,
    val type: NotificationType?,
    val activityId: Int,
    val context: String?,
    val createdAt: Int?,
    val user: User2?,
)

data class onActivityMentionNotification(
    val id: Int,
    val userId: Int,
    val type: NotificationType?,
    val activityId: Int,
    val context: String?,
    val createdAt: Int?,
    val user: User2?
)

data class onActivityReplyNotification(
    val id: Int,
    val userId: Int,
    val type: NotificationType?,
    val activityId: Int,
    val context: String?,
    val createdAt: Int?,
    val user: User2?,
)

data class onActivityReplySubscribedNotification(
    val id: Int,
    val userId: Int,
    val type: NotificationType?,
    val activityId: Int,
    val context: String?,
    val createdAt: Int?,
    val user: User2?
)

data class onActivityLikeNotification(
    val id: Int,
    val context: String?,
    val activityId: Int,
    val type: NotificationType?
)

data class onActivityReplyLikeNotification(
    val id: Int,
    val userId: Int,
    val context: String?,
    val activityId: Int,
    val type: NotificationType?,
    val createdAt: Int?,
    val user: User2?,
)

data class onThreadCommentMentionNotification(
    val id: Int,
    val userId: Int,
    val context: String?,
    val commentId: Int,
    val thread: Thread,
    val type: NotificationType?,
    val createdAt: Int?,
    val user: User2?,
)

data class onThreadCommentReplyNotification(
    val id: Int,
    val userId: Int,
    val context: String?,
    val commentId: Int,
    val thread: Thread,
    val type: NotificationType?,
    val createdAt: Int?,
    val user: User2?,
)

data class onThreadCommentSubscribedNotification(
    val id: Int,
    val userId: Int,
    val context: String?,
    val commentId: Int,
    val thread: Thread,
    val type: NotificationType?,
    val createdAt: Int?,
    val user: User2?,
)

data class onThreadCommentLikeNotification(
    val id: Int,
    val userId: Int,
    val context: String?,
    val commentId: Int,
    val thread: Thread,
    val type: NotificationType?,
    val createdAt: Int?,
    val user: User2?,
)

data class onThreadLikeNotification(
    val id: Int,
    val userId: Int,
    val context: String?,
    val threadId: Int,
    val type: NotificationType?,
    val createdAt: Int?,
    val user: User2?
)

data class onRelatedMediaAdditionNotification(
    val id: Int,
    val context: String?,
    val mediaId: Int,
    val media: NotificationMedia?,
    val type: NotificationType?,
    val createdAt: Int?
)

data class onMediaDataChangeNotification(
    val id: Int,
    val context: String?,
    val mediaId: Int,
    val reason: String?,
    val media: NotificationMedia?,
    val type: NotificationType?,
    val createdAt: Int?
)

data class onMediaMergeNotification(
    val id: Int,
    val context: String?,
    val mediaId: Int,
    val reason: String?,
    val media: NotificationMedia?,
    val type: NotificationType?,
    val createdAt: Int?
)

data class onMediaDeletionNotification(
    val id: Int,
    val context: String?,
    val reason: String?,
    val deletedMediaTitle: String?,
    val type: NotificationType? = NotificationType.MEDIA_DELETION,
    val createdAt: Int?
)