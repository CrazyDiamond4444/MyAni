package com.example.myani.data.converter

import com.example.MediaThreadsQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.MediaThread
import com.example.myani.data.response.MediaThreads
import com.example.myani.data.response.User


fun MediaThreadsQuery.Data.convert() : MediaThreads {

    return MediaThreads(
        threads = this.Page?.threads?.filterNotNull()?.map {
            MediaThread(
                id = it.id,
                title = it.title ?: "",
                createdAt = it.createdAt,
                body = it.body ?: "",
                viewCount = it.viewCount ?: 0,
                likeCount = it.likeCount,
                totalReplies = it.totalReplies ?: 0,
                isLocked = it.isLocked ?: false,
                isLiked = it.isLiked ?: false,
                isSubscribed = it.isSubscribed ?: false,
                user = User(
                    avatar = CharacterImage(
                        large = it.user?.avatar?.large,
                        medium = it.user?.avatar?.medium,
                    ),
                    id = it.user?.id,
                    name = it.user?.name,

                )
            )
        },
        pageInfo = PageInfo(
            hasNextPage = this.Page?.pageInfo?.hasNextPage,
            perPage = this.Page?.pageInfo?.perPage,
            total = this.Page?.pageInfo?.total,
            currentPage = this.Page?.pageInfo?.currentPage,
            lastPage = this.Page?.pageInfo?.lastPage,
        )
    )

}