package com.example.myani.data.notification

import com.example.NotificationsQuery

/** Flattens one entry of the GraphQL notification union; null for types the app doesn't know. */
fun NotificationsQuery.Notification.toAppNotification(): AppNotification? {
    onAiringNotification?.let {
        return AppNotification(
            id = it.id, kind = AppNotificationKind.AIRING, createdAt = it.createdAt?.toLong(),
            mediaId = it.animeId, mediaTitle = it.media?.title?.userPreferred, episode = it.episode,
            imageUrl = it.media?.coverImage?.medium,
        )
    }
    onFollowingNotification?.let {
        return userNotification(it.id, AppNotificationKind.FOLLOWING, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
    }
    onActivityMessageNotification?.let {
        return userNotification(it.id, AppNotificationKind.ACTIVITY_MESSAGE, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(activityId = it.activityId)
    }
    onActivityMentionNotification?.let {
        return userNotification(it.id, AppNotificationKind.ACTIVITY_MENTION, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(activityId = it.activityId)
    }
    onActivityReplyNotification?.let {
        return userNotification(it.id, AppNotificationKind.ACTIVITY_REPLY, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(activityId = it.activityId)
    }
    onActivityReplySubscribedNotification?.let {
        return userNotification(it.id, AppNotificationKind.ACTIVITY_REPLY_SUBSCRIBED, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(activityId = it.activityId)
    }
    onActivityLikeNotification?.let {
        return userNotification(it.id, AppNotificationKind.ACTIVITY_LIKE, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(activityId = it.activityId)
    }
    onActivityReplyLikeNotification?.let {
        return userNotification(it.id, AppNotificationKind.ACTIVITY_REPLY_LIKE, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(activityId = it.activityId)
    }
    onThreadCommentMentionNotification?.let {
        return userNotification(it.id, AppNotificationKind.THREAD_COMMENT_MENTION, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(threadId = it.thread?.id, threadTitle = it.thread?.title)
    }
    onThreadCommentReplyNotification?.let {
        return userNotification(it.id, AppNotificationKind.THREAD_COMMENT_REPLY, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(threadId = it.thread?.id, threadTitle = it.thread?.title)
    }
    onThreadCommentSubscribedNotification?.let {
        return userNotification(it.id, AppNotificationKind.THREAD_SUBSCRIBED, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(threadId = it.thread?.id, threadTitle = it.thread?.title)
    }
    onThreadCommentLikeNotification?.let {
        return userNotification(it.id, AppNotificationKind.THREAD_COMMENT_LIKE, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(threadId = it.thread?.id, threadTitle = it.thread?.title)
    }
    onThreadLikeNotification?.let {
        return userNotification(it.id, AppNotificationKind.THREAD_LIKE, it.createdAt, it.userId, it.user?.name, it.user?.avatar?.medium)
            .copy(threadId = it.threadId, threadTitle = it.thread?.title)
    }
    onRelatedMediaAdditionNotification?.let {
        return AppNotification(
            id = it.id, kind = AppNotificationKind.RELATED_MEDIA_ADDITION, createdAt = it.createdAt?.toLong(),
            mediaId = it.mediaId, mediaTitle = it.media?.title?.userPreferred, imageUrl = it.media?.coverImage?.medium,
        )
    }
    onMediaDataChangeNotification?.let {
        return AppNotification(
            id = it.id, kind = AppNotificationKind.MEDIA_DATA_CHANGE, createdAt = it.createdAt?.toLong(),
            mediaId = it.mediaId, mediaTitle = it.media?.title?.userPreferred, reason = it.reason,
            imageUrl = it.media?.coverImage?.medium,
        )
    }
    onMediaMergeNotification?.let {
        return AppNotification(
            id = it.id, kind = AppNotificationKind.MEDIA_MERGE, createdAt = it.createdAt?.toLong(),
            mediaId = it.mediaId, mediaTitle = it.media?.title?.userPreferred, reason = it.reason,
            imageUrl = it.media?.coverImage?.medium,
        )
    }
    onMediaDeletionNotification?.let {
        return AppNotification(
            id = it.id, kind = AppNotificationKind.MEDIA_DELETION, createdAt = it.createdAt?.toLong(),
            deletedMediaTitle = it.deletedMediaTitle, reason = it.reason,
        )
    }
    return null
}

private fun userNotification(
    id: Int, kind: AppNotificationKind, createdAt: Int?, userId: Int, userName: String?, avatar: String?,
) = AppNotification(
    id = id, kind = kind, createdAt = createdAt?.toLong(),
    userId = userId, userName = userName, imageUrl = avatar,
)
