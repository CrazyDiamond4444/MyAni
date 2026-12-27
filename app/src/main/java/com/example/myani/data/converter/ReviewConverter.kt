package com.example.myani.data.converter

import com.example.ReviewQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.Review
import com.example.myani.data.response.User

fun ReviewQuery.Data.converter(): Review {
    return Review(
        id = this.Review?.id ?: 0,
        body = this.Review?.body ?: "",
        rating = this.Review?.rating ?: 0,
        userRating = this.Review?.userRating,
        createdAt = this.Review?.createdAt ?: 0,
        updatedAt = this.Review?.updatedAt ?: 0,
        siteUrl = this.Review?.siteUrl ?: "",
        summary = this.Review?.summary ?: "",
        score = this.Review?.score ?: 0,
        user = User(
            name = this.Review?.user?.name ?: "",
            id = this.Review?.user?.id ?: 0,
            avatar = CharacterImage(
                large = this.Review?.user?.avatar?.large ?: "",
                medium = this.Review?.user?.avatar?.medium ?: ""
            )
        ),
        ratingAmount = this.Review?.ratingAmount ?: 0,
        mediaId = this.Review?.media?.id,
        mediaTitle = this.Review?.media?.title?.userPreferred,
        mediaCover = this.Review?.media?.coverImage?.large
    )
}