package com.example.myani.data.converter

import com.example.ThreadQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.ThreadDetail
import com.example.myani.data.response.User

fun ThreadQuery.Data.converter(): ThreadDetail {
    return ThreadDetail(
        id = this.Thread?.id,
        title = this.Thread?.title,
        body = this.Thread?.body,
        createdAt = this.Thread?.createdAt,
        isLiked = this.Thread?.isLiked,
        likesCount = this.Thread?.likeCount,
        isLocked = this.Thread?.isLocked,
        user = User(
            id = this.Thread?.user?.id,
            name = this.Thread?.user?.name,
            avatar = CharacterImage(
                large = this.Thread?.user?.avatar?.large,
                medium = this.Thread?.user?.avatar?.medium
            )
        )
    )
}
