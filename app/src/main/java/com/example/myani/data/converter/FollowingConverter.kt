package com.example.myani.data.converter

import com.example.FollowingQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.Followers
import com.example.myani.data.response.FollowersSection

fun FollowingQuery.Data.convert(): Followers {
    return Followers(
        pageInfo = com.example.myani.data.response.PageInfo(
            total = Page?.pageInfo?.total ?:0,
            currentPage = Page?.pageInfo?.currentPage ?: 0,
            lastPage = Page?.pageInfo?.lastPage ?: 0,
            hasNextPage = Page?.pageInfo?.hasNextPage == true,
            perPage = Page?.pageInfo?.perPage ?: 0
        ),
        followers = this.Page?.following?.filterNotNull()?.map {
            FollowersSection(
                avatar = CharacterImage(
                    large = it.avatar?.large ?: "",
                    medium = it.avatar?.medium ?: ""
                ),
                name = it.name,
                id = it.id
            )
        }
    )
}