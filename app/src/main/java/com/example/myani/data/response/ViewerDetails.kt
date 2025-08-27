package com.example.myani.data.response


data class ViewerDetails(
    val about: String?,
    val avatar: CharacterImage?,
    val bannerImage: String?,
    val createdAt: Int?,
    val favourites: Favorites?,
    val id: Int?,
    val name: String?,
    val options: Options?,
    val previousNames: List<PreviousName?>?,
    val siteUrl: String?,
    val unreadNotificationCount: Int?,
    val updatedAt: Int?,
    val isFollowing: Boolean?
)

data class PreviousName(
    val name: String?
)
