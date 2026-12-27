package com.example.myani.ui.profile

import com.example.UserFavoritesPageQuery
import com.example.fragment.FavoriteCharacters
import com.example.fragment.FavoriteMedia
import com.example.fragment.FavoriteStaff
import com.example.fragment.FavoriteStudios
import com.example.fragment.ProfileFields
import com.example.myani.ui.items.usable

enum class FavoriteCategory(val label: String) {
    ANIME("Anime"), MANGA("Manga"), CHARACTERS("Characters"), STAFF("Staff"), STUDIOS("Studios")
}

data class FavoriteItem(val id: Int, val name: String, val image: String? = null, val isAdult: Boolean = false)

data class FavoriteList(val items: List<FavoriteItem>, val hasMore: Boolean, val page: Int = 1)

data class ProfileDetails(
    val id: Int,
    val name: String,
    val avatar: String?,
    val banner: String?,
    val about: String?,
    val siteUrl: String?,
    /** Seconds since the epoch. AniList doesn't know it for its oldest accounts. */
    val createdAt: Int?,
    val color: String?,
    val followsYou: Boolean,
    val isFollowing: Boolean,
    val unreadNotifications: Int,
    val animeCount: Int,
    val episodesWatched: Int,
    val mangaCount: Int,
    val chaptersRead: Int,
    /** Only the categories that have something in them. */
    val favorites: Map<FavoriteCategory, FavoriteList>
)

internal fun ProfileFields.toProfile() = ProfileDetails(
    id = id,
    name = name,
    avatar = avatar?.large.usable() ?: avatar?.medium.usable(),
    banner = bannerImage.usable(),
    about = about.usable(),
    siteUrl = siteUrl.usable(),
    createdAt = createdAt?.takeIf { it > 0 },
    color = options?.profileColor,
    followsYou = isFollower == true,
    isFollowing = isFollowing == true,
    unreadNotifications = unreadNotificationCount ?: 0,
    animeCount = statistics?.anime?.count ?: 0,
    episodesWatched = statistics?.anime?.episodesWatched ?: 0,
    mangaCount = statistics?.manga?.count ?: 0,
    chaptersRead = statistics?.manga?.chaptersRead ?: 0,
    favorites = listOfNotNull(
        favourites?.anime?.favoriteMedia?.toList()?.let { FavoriteCategory.ANIME to it },
        favourites?.manga?.favoriteMedia?.toList()?.let { FavoriteCategory.MANGA to it },
        favourites?.characters?.favoriteCharacters?.toList()?.let { FavoriteCategory.CHARACTERS to it },
        favourites?.staff?.favoriteStaff?.toList()?.let { FavoriteCategory.STAFF to it },
        favourites?.studios?.favoriteStudios?.toList()?.let { FavoriteCategory.STUDIOS to it }
    ).filter { (_, list) -> list.items.isNotEmpty() }.toMap()
)

internal fun UserFavoritesPageQuery.Favourites.toList(category: FavoriteCategory): FavoriteList? = when (category) {
    FavoriteCategory.ANIME -> anime?.favoriteMedia?.toList()
    FavoriteCategory.MANGA -> manga?.favoriteMedia?.toList()
    FavoriteCategory.CHARACTERS -> characters?.favoriteCharacters?.toList()
    FavoriteCategory.STAFF -> staff?.favoriteStaff?.toList()
    FavoriteCategory.STUDIOS -> studios?.favoriteStudios?.toList()
}

private fun FavoriteMedia.toList() = FavoriteList(nodes.orEmpty().filterNotNull().map {
    val title = it.title
    FavoriteItem(
        it.id,
        title?.userPreferred.usable() ?: title?.romaji.usable() ?: title?.english.usable()
            ?: title?.native.usable() ?: "Untitled",
        it.coverImage?.large.usable() ?: it.coverImage?.medium,
        it.isAdult == true
    )
}, pageInfo?.hasNextPage == true)

private fun FavoriteCharacters.toList() = FavoriteList(nodes.orEmpty().filterNotNull().map {
    FavoriteItem(it.id, it.name?.userPreferred.usable() ?: "Unnamed", it.image?.large.usable() ?: it.image?.medium)
}, pageInfo?.hasNextPage == true)

private fun FavoriteStaff.toList() = FavoriteList(nodes.orEmpty().filterNotNull().map {
    FavoriteItem(it.id, it.name?.userPreferred.usable() ?: "Unnamed", it.image?.large.usable() ?: it.image?.medium)
}, pageInfo?.hasNextPage == true)

private fun FavoriteStudios.toList() = FavoriteList(nodes.orEmpty().filterNotNull().map {
    FavoriteItem(it.id, it.name)
}, pageInfo?.hasNextPage == true)
