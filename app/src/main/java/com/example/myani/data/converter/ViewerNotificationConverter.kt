package com.example.myani.data.converter
/*
import com.example.NotificationsQuery
import com.example.myani.data.response.Avatar
import com.example.myani.data.response.CoverImage2
import com.example.myani.data.response.Notification
import com.example.myani.data.response.NotificationMedia
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.PagedNotification
import com.example.myani.data.response.User2
import com.example.myani.data.response.onActivityMentionNotification
import com.example.myani.data.response.onActivityMessageNotification
import com.example.myani.data.response.onActivityReplyNotification
import com.example.myani.data.response.onAiringNotification
import com.example.myani.data.response.onFollowingNotification

fun NotificationsQuery.Data.convert(): PagedNotification? {

    return PagedNotification(
        pageInfo = PageInfo(
            total = Page?.pageInfo?.total ?: 0,
            currentPage = Page?.pageInfo?.currentPage ?: 0,
            lastPage = Page?.pageInfo?.lastPage ?: 0,
            hasNextPage = Page?.pageInfo?.hasNextPage ?: false,
            perPage = Page?.pageInfo?.perPage ?: 0
        ),
        notifications = Page?.notifications?.filterNotNull()?.map {
            Notification(
                onAiringNotification = onAiringNotification(
                    id = it.onAiringNotification?.id,
                    type = it.onAiringNotification?.type,
                    animeId = it.onAiringNotification?.animeId,
                    episode = it.onAiringNotification?.episode,
                    contexts = it.onAiringNotification?.contexts,
                    createdAt = it.onAiringNotification?.createdAt,
                    media = NotificationMedia(
                        title = it.onAiringNotification?.media?.title?.toString(),
                        coverImage = CoverImage2(
                            medium = it.onAiringNotification?.media?.coverImage?.medium,
                            large = it.onAiringNotification?.media?.coverImage?.large
                        ),
                    )
                ),
                onFollowingNotification = onFollowingNotification(
                    id = it.onFollowingNotification?.id ?: 0,
                    type = it.onFollowingNotification?.type,
                    userId = it.onFollowingNotification?.userId ?: 0,
                    user = User2(
                        name = it.onFollowingNotification?.user?.name,
                        avatar = it.onFollowingNotification?.user?.avatar?.medium
                    ),
                    context = it.onFollowingNotification?.context ?: "",
                    createdAt = it.onFollowingNotification?.createdAt,
                ),
                onActivityMessageNotification = onActivityMessageNotification(
                    id = it.onActivityMessageNotification?.id ?: 0,
                    type = it.onActivityMessageNotification?.type,
                    userId = it.onActivityMessageNotification?.userId ?: 0,
                    user = User2(
                        name = it.onActivityMessageNotification?.user?.name,
                        avatar = it.onActivityMessageNotification?.user?.avatar?.medium
                    ),
                    context = it.onActivityMessageNotification?.context ?: "",
                    createdAt = it.onActivityMessageNotification?.createdAt,
                    activityId = it.onActivityMessageNotification?.activityId ?: 0,
                ),
                onActivityMentionNotification = onActivityMentionNotification(
                    id = it.onActivityMentionNotification?.id ?: 0,
                    type = it.onActivityMentionNotification?.type,
                    userId = it.onActivityMentionNotification?.userId ?: 0,
                    user = User2(
                        name = it.onActivityMentionNotification?.user?.name,
                        avatar = it.onActivityMentionNotification?.user?.avatar?.medium
                    ),
                    context = it.onActivityMentionNotification?.context ?: "",
                    createdAt = it.onActivityMentionNotification?.createdAt,
                    activityId = it.onActivityMentionNotification?.activityId ?: 0,
                ) ?: null,
                onActivityReplyNotification = onActivityReplyNotification(
                    id = it.onActivityReplyNotification?.id ?: 0,
                    type = it.onActivityReplyNotification?.type,
                    userId = it.onActivityReplyNotification?.userId ?: 0,
                    user = User2(
                        name = it.onActivityReplyNotification?.user?.name,
                        avatar = it.onActivityReplyNotification?.user?.avatar?.medium
                    ),
                    context = it.onActivityReplyNotification?.context ?: "",
                    createdAt = it.onActivityReplyNotification?.createdAt,
                    activityId = it.onActivityReplyNotification?.activityId ?: 0,
                ),
                onActivityReplySubscribedNotification = TODO(),
                onActivityLikeNotification = TODO(),
                onActivityReplyLikeNotification = TODO(),
                onThreadCommentMentionNotification = TODO(),
                onThreadCommentReplyNotification = TODO(),
                onThreadCommentSubscribedNotification = TODO(),
                onThreadCommentLikeNotification = TODO(),
                onThreadLikeNotification = TODO(),
                onRelatedMediaAdditionNotification = TODO(),
                onMediaDataChangeNotification = TODO(),
                onMediaMergeNotification = TODO(),
                onMediaDeletionNotification = TODO(),
            )
        }
    )
}
*/