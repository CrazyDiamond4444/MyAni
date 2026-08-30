package com.example.myani.data.converter

import com.example.ThreadCommentsQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.Comment
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.ThreadComments
import com.example.myani.data.response.User

fun ThreadCommentsQuery.Data.converter() : ThreadComments {
    return ThreadComments(
        pageInfo = PageInfo(
            total = this.Page?.pageInfo?.total ?: 0,
            currentPage = this.Page?.pageInfo?.currentPage ?: 0,
            lastPage = this.Page?.pageInfo?.lastPage ?: 0,
            hasNextPage = this.Page?.pageInfo?.hasNextPage ?: false,
            perPage = this.Page?.pageInfo?.perPage
        ),
        comments = this.Page?.threadComments?.filterNotNull()?.map {
            Comment(
                id = it.id,
                comment = it.comment,
                likeCount = it.likeCount,
                isLiked = it.isLiked,
                childComments = it.childComments.toComments(),
                user = User(
                    id = it.user?.id,
                    name = it.user?.name,
                    avatar = CharacterImage(
                        medium = it.user?.avatar?.medium,
                        large = it.user?.avatar?.large
                    )
                ),
                createdAt = it.createdAt,
                isLocked = it.isLocked
            )
        }.orEmpty()
    )
}

/**
 * AniList exposes childComments as a Json scalar, so Apollo has to generate it
 * as Any?. Convert that untyped JSON boundary into the app's recursive model.
 */
private fun Any?.toComments(): List<Comment> =
    (this as? List<*>)?.mapNotNull { it.toComment() }.orEmpty()

private fun Any?.toComment(): Comment? {
    val value = this as? Map<*, *> ?: return null
    val id = (value["id"] as? Number)?.toInt() ?: return null
    val user = value["user"] as? Map<*, *>
    val avatar = user?.get("avatar") as? Map<*, *>

    return Comment(
        id = id,
        comment = value["comment"] as? String,
        likeCount = (value["likeCount"] as? Number)?.toInt(),
        isLiked = value["isLiked"] as? Boolean,
        childComments = value["childComments"].toComments(),
        user = User(
            id = (user?.get("id") as? Number)?.toInt(),
            name = user?.get("name") as? String,
            avatar = avatar?.let {
                CharacterImage(
                    medium = it["medium"] as? String,
                    large = it["large"] as? String
                )
            }
        ),
        createdAt = (value["createdAt"] as? Number)?.toInt(),
        isLocked = value["isLocked"] as? Boolean
    )
}
