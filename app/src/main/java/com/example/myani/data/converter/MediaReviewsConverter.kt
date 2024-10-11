package com.example.myani.data.converter

import com.example.MediaReviewsQuery
import com.example.myani.data.response.MediaReview
import com.example.myani.data.response.MediaReviewEdge
import com.example.myani.data.response.User

fun MediaReviewsQuery.Data.convert() : MediaReview {
    return MediaReview(
        edge = this.Media?.reviews?.edges?.filterNotNull()?.map {
            MediaReviewEdge(
                body = it.node?.body ?: "",
                rating = it.node?.rating ?: 0,
                user = User(
                    name = it.node?.user?.name ?: "",
                    id = it.node?.user?.id ?: 0,
                    avatar = com.example.myani.data.response.CharacterImage(
                        large = it.node?.user?.avatar?.large ?: "",
                        medium = it.node?.user?.avatar?.medium ?: ""
                    )
                ),
                userRating = it.node?.userRating,
                createdAt = it.node?.createdAt ?: 0,
                updatedAt = it.node?.updatedAt ?: 0,
                siteUrl = it.node?.siteUrl ?: "",
                summary = it.node?.summary ?: "",
                score = it.node?.score ?: 0,
                id = it.node?.id ?: 0,
                mediaId = it.node?.mediaId ?: 0,
                userId = it.node?.userId ?: 0,
                ratingAmount = it.node?.ratingAmount ?: 0
            )
        } ?: listOf(),
        pageInfo = com.example.myani.data.response.PageInfo(
            hasNextPage = this.Media?.reviews?.pageInfo?.hasNextPage ?: false,
            lastPage = this.Media?.reviews?.pageInfo?.lastPage ?: 0,
            currentPage = this.Media?.reviews?.pageInfo?.currentPage ?: 0,
            perPage = this.Media?.reviews?.pageInfo?.perPage ?: 0,
            total = this.Media?.reviews?.pageInfo?.total ?: 0
        )
    )
}