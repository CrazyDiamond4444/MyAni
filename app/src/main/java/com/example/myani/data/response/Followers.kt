package com.example.myani.data.response

data class Followers(
    val pageInfo: PageInfo,
    val followers: List<FollowersSection>?
)
