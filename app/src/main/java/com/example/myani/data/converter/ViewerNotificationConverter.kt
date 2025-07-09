package com.example.myani.data.converter

import com.example.ViewerNotificationQuery
import com.example.myani.data.response.Activity
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.MediaListEntry
import com.example.myani.data.response.MediaListStatus
import com.example.myani.data.response.Message
import com.example.myani.data.response.Notification
import com.example.myani.data.response.Reply
import com.example.myani.data.response.User
import com.example.myani.data.response.onActivityMessageNotification
import com.example.myani.data.response.onActivityReplyNotification
import com.example.myani.data.response.onAiringNotification
import com.example.myani.data.response.onFollowingNotification
import com.example.myani.data.response.onListActivity
import com.example.myani.data.response.onMessageActivity
import com.example.myani.data.response.onTextActivity
import com.example.myani.helper.parseMultiplePairs

fun ViewerNotificationQuery.Data.convert(): Notification? {
    return Notification(
        onAiringNotification = onAiringNotification(
            id = this.Notification?.onAiringNotification?.id,
            type = this.Notification?.onAiringNotification?.type,
            animeId = this.Notification?.onAiringNotification?.animeId,
            episode = this.Notification?.onAiringNotification?.episode,
            contexts = this.Notification?.onAiringNotification?.contexts,
            createdAt = this.Notification?.onAiringNotification?.createdAt,
            media = com.example.myani.data.response.Media(
                id = this.Notification?.onAiringNotification?.media?.id ?: 0,
                title = com.example.myani.data.response.Title(
                    romaji = this.Notification?.onAiringNotification?.media?.title?.romaji ?: "",
                    english = this.Notification?.onAiringNotification?.media?.title?.english ?: "",
                    native = this.Notification?.onAiringNotification?.media?.title?.native ?: "",
                    userPreferred = this.Notification?.onAiringNotification?.media?.title?.userPreferred ?: ""
                ),
                coverImage = com.example.myani.data.response.CoverImage(
                    extraLarge = this.Notification?.onAiringNotification?.media?.coverImage?.extraLarge ?: "",
                    large = this.Notification?.onAiringNotification?.media?.coverImage?.large ?: "",
                    medium = this.Notification?.onAiringNotification?.media?.coverImage?.medium ?: "",
                    color = this.Notification?.onAiringNotification?.media?.coverImage?.color ?: ""
                ),
                averageScore = this.Notification?.onAiringNotification?.media?.averageScore ?: 0,
                isAdult = this.Notification?.onAiringNotification?.media?.isAdult ?: false,
                genres = this.Notification?.onAiringNotification?.media?.genres ?: listOf(),
                episodes = this.Notification?.onAiringNotification?.media?.episodes ?: 0,
                bannerImage = this.Notification?.onAiringNotification?.media?.bannerImage ?: "",
                nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                    airingAt = this.Notification?.onAiringNotification?.media?.nextAiringEpisode?.airingAt ?: 0,
                    episode = this.Notification?.onAiringNotification?.media?.nextAiringEpisode?.episode,
                    timeUntilAiring = this.Notification?.onAiringNotification?.media?.nextAiringEpisode?.timeUntilAiring ?: 0
                ),
                isFavourite = this.Notification?.onAiringNotification?.media?.isFavourite ?: false,
                isFavouriteBlocked = this.Notification?.onAiringNotification?.media?.isFavouriteBlocked ?: false,
                status = this.Notification?.onAiringNotification?.media?.status.toString(),
                mediaListEntry = MediaListEntry(
                    id = this.Notification?.onAiringNotification?.media?.mediaListEntry?.id,
                    userId = this.Notification?.onAiringNotification?.media?.mediaListEntry?.userId,
                    mediaId = this.Notification?.onAiringNotification?.media?.mediaListEntry?.mediaId,
                    status = this.Notification?.onAiringNotification?.media?.mediaListEntry?.status,
                    score = this.Notification?.onAiringNotification?.media?.mediaListEntry?.score,
                    progress = this.Notification?.onAiringNotification?.media?.mediaListEntry?.progress,
                    progressVolumes = this.Notification?.onAiringNotification?.media?.mediaListEntry?.progressVolumes,
                    repeat = this.Notification?.onAiringNotification?.media?.mediaListEntry?.repeat,
                    private = this.Notification?.onAiringNotification?.media?.mediaListEntry?.private,
                    hiddenFromStatusLists = this.Notification?.onAiringNotification?.media?.mediaListEntry?.hiddenFromStatusLists,
                    customLists = parseMultiplePairs(this.Notification?.onAiringNotification?.media?.mediaListEntry?.customLists),
                    startedAt = DateNullable(
                        year = this.Notification?.onAiringNotification?.media?.mediaListEntry?.startedAt?.year,
                        month = this.Notification?.onAiringNotification?.media?.mediaListEntry?.startedAt?.month,
                        day = this.Notification?.onAiringNotification?.media?.mediaListEntry?.startedAt?.day
                    ),
                    completedAt = DateNullable(
                        year = this.Notification?.onAiringNotification?.media?.mediaListEntry?.completedAt?.year,
                        month = this.Notification?.onAiringNotification?.media?.mediaListEntry?.completedAt?.month,
                        day = this.Notification?.onAiringNotification?.media?.mediaListEntry?.completedAt?.day
                    ),
                    updatedAt = this.Notification?.onAiringNotification?.media?.mediaListEntry?.updatedAt,
                    createdAt = this.Notification?.onAiringNotification?.media?.mediaListEntry?.createdAt

                ),
                meanScore = this.Notification?.onAiringNotification?.media?.meanScore ?: 0
            )
        ),
        onFollowingNotification = onFollowingNotification(
            id = this.Notification?.onFollowingNotification?.id ?: 0,
            type = this.Notification?.onFollowingNotification?.type,
            userId = this.Notification?.onFollowingNotification?.userId ?: 0,
            context = this.Notification?.onFollowingNotification?.context,
            createdAt = this.Notification?.onFollowingNotification?.createdAt,
            user = User(
                id = this.Notification?.onFollowingNotification?.user?.id ?: 0,
                name = this.Notification?.onFollowingNotification?.user?.name ?: "",
                avatar = CharacterImage(
                    large = this.Notification?.onFollowingNotification?.user?.avatar?.large ?: "",
                    medium = this.Notification?.onFollowingNotification?.user?.avatar?.medium ?: ""
                )
            )
        ),
        onActivityMessageNotification = onActivityMessageNotification(
            id = this.Notification?.onActivityMessageNotification?.id ?: 0,
            type = this.Notification?.onActivityMessageNotification?.type,
            activityId = this.Notification?.onActivityMessageNotification?.activityId ?: 0,
            userId = this.Notification?.onActivityMessageNotification?.userId ?: 0,
            createdAt = this.Notification?.onActivityMessageNotification?.createdAt,
            user = User(
                id = this.Notification?.onActivityMessageNotification?.user?.id ?: 0,
                name = this.Notification?.onActivityMessageNotification?.user?.name ?: "",
                avatar = CharacterImage(
                    large = this.Notification?.onActivityMessageNotification?.user?.avatar?.large ?: "",
                    medium = this.Notification?.onActivityMessageNotification?.user?.avatar?.medium ?: ""
                )
            ),
            context = this.Notification?.onActivityMessageNotification?.context,
            message = Message(
                id = this.Notification?.onActivityMessageNotification?.message?.id ?: 0,
                isLiked = this.Notification?.onActivityMessageNotification?.message?.isLiked,
                likeCount = this.Notification?.onActivityMessageNotification?.message?.likeCount ?: 0,
                message = this.Notification?.onActivityMessageNotification?.message?.message ?: "",
                replies = this.Notification?.onActivityMessageNotification?.message?.replies?.map {
                    Reply(
                        id = it?.id,
                        isLiked = it?.isLiked,
                        likeCount = it?.likeCount,
                        text = it?.text,
                        user = User(
                            id = it?.user?.id ?: 0,
                            name = it?.user?.name ?: "",
                            avatar = CharacterImage(
                                large = it?.user?.avatar?.large ?: "",
                                medium = it?.user?.avatar?.medium ?: ""
                            )
                        )
                    )
                },
            )

        ),

        onActivityReplyNotification = onActivityReplyNotification(
            id = this.Notification?.onActivityReplyNotification?.id ?: 0,
            type = this.Notification?.onActivityReplyNotification?.type,
            activityId = this.Notification?.onActivityReplyNotification?.activityId ?: 0,
            userId = this.Notification?.onActivityReplyNotification?.userId ?: 0,
            createdAt = this.Notification?.onActivityReplyNotification?.createdAt,
            activity = Activity(
                onTextActivity = onTextActivity(
                    id = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.id ?: 0,
                    isLiked = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.isLiked ?: false,
                    text = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.text ?: "",
                    likeCount = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.likeCount ?: 0,
                    replyCount = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.replyCount ?: 0,
                    user = User(
                        id = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.user?.id ?: 0,
                        name = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.user?.name ?: "",
                        avatar = CharacterImage(
                            large = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.user?.avatar?.large ?: "",
                            medium = this.Notification?.onActivityReplyNotification?.activity?.onTextActivity?.user?.avatar?.medium ?: ""
                        )
                    )
                ),
                onListActivity = onListActivity(
                    id = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.id ?: 0,
                    isLiked = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.isLiked ?: false,
                    likeCount = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.likeCount ?: 0,
                    user = User(
                        id = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.user?.id ?: 0,
                        name = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.user?.name ?: "",
                        avatar = CharacterImage(
                            large = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.user?.avatar?.large ?: "",
                            medium = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.user?.avatar?.medium ?: ""
                        )
                    ),
                    media = com.example.myani.data.response.Media(
                        id = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.id ?: 0,
                        title = com.example.myani.data.response.Title(
                            romaji = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.title?.romaji ?: "",
                            english = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.title?.english ?: "",
                            native = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.title?.native ?: "",
                            userPreferred = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.title?.userPreferred ?: ""
                        ),
                        bannerImage = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.bannerImage ?: "",
                        coverImage = com.example.myani.data.response.CoverImage(
                            extraLarge = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.coverImage?.extraLarge ?: "",
                            large = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.coverImage?.large ?: "",
                            medium = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.coverImage?.medium ?: "",
                            color = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.coverImage?.color
                        ),
                        averageScore = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.averageScore ?: 0,
                        isAdult = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.isAdult ?: false,
                        genres = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.genres ?: listOf(),
                        episodes = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.episodes ?: 0,
                        nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                            airingAt = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.nextAiringEpisode?.airingAt ?: 0,
                            episode = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.nextAiringEpisode?.episode ?: 0,
                            timeUntilAiring = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.nextAiringEpisode?.timeUntilAiring ?: 0
                        ),
                        isFavourite = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.isFavourite ?: false,
                        isFavouriteBlocked = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.isFavouriteBlocked ?: false,
                        mediaListEntry = com.example.myani.data.response.MediaListEntry(
                            hiddenFromStatusLists = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.hiddenFromStatusLists ?: false,
                            customLists = parseMultiplePairs(this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.customLists),
                            id = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.id ?: 0,
                            mediaId = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.mediaId ?: 0,
                            private = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.private ?: false,
                            progress = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.progress ?: 0,
                            progressVolumes = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.progressVolumes ?: 0,
                            repeat = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.repeat ?: 0,
                            score = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.score ?: 0.0,
                            status = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.status,
                            startedAt = DateNullable(
                                day = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.startedAt?.day ?: 0,
                                month = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.startedAt?.month ?: 0,
                                year = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.startedAt?.year
                            ),
                            completedAt = DateNullable(
                                day = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.completedAt?.day ?: 0,
                                month = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.completedAt?.month ?: 0,
                                year = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.completedAt?.year
                            ),
                            updatedAt = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.updatedAt ?: 0,
                            createdAt = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.createdAt ?: 0,
                            userId = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.mediaListEntry?.userId ?: 0
                        ),
                        status = MediaListStatus(
                            this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.status.toString()
                        ).toString(),
                        meanScore = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.media?.meanScore ?: 0

                    ),
                    replyCount = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.replyCount ?: 0,
                    progress = this.Notification?.onActivityReplyNotification?.activity?.onListActivity?.progress ?: "",

                ),
                onMessageActivity = onMessageActivity(
                    id = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.id ?: 0,
                    isLiked = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.isLiked ?: false,
                    likeCount = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.likeCount ?: 0,
                    message = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.message ?: "",
                    messenger = User(
                        id = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.messenger?.id ?: 0,
                        name = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.messenger?.name ?: "",
                        avatar = CharacterImage(
                            large = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.messenger?.avatar?.large ?: "",
                            medium = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.messenger?.avatar?.medium ?: ""
                        )
                    ),
                    replyCount = this.Notification?.onActivityReplyNotification?.activity?.onMessageActivity?.replyCount ?: 0,
                ),
            ),
            user = User(
                name = this.Notification?.onActivityReplyNotification?.user?.name ?: "",
                avatar = CharacterImage(
                    large = this.Notification?.onActivityReplyNotification?.user?.avatar?.large ?: "",
                    medium = this.Notification?.onActivityReplyNotification?.user?.avatar?.medium ?: ""
                ),
                id = this.Notification?.onActivityReplyNotification?.user?.id ?: 0
            ),
            context = this.Notification?.onActivityReplyNotification?.context
        )
    )
}