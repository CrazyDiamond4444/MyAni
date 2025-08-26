package com.example.myani.data.response

data class User(
    val id: Int?,
    val name: String?,
    val avatar: CharacterImage?
)

data class UserSearchCard(
    val id: Int?,
    val name: String?,
    val avatar: CharacterImage?,
    val isFollowing: Boolean?
)

data class User2(
    val name: String?,
    val avatar: String?
)
