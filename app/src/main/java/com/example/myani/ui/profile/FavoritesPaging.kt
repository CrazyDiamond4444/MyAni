package com.example.myani.ui.profile

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.UserFavoritesPageQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.CharacterName
import com.example.myani.data.response.CharacterNode
import com.example.myani.data.response.CoverImage
import com.example.myani.data.response.Favorites
import com.example.myani.data.response.Media
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.StaffFavoritesNode
import com.example.myani.data.response.Title

/** AniList's default page size for favourites connections. */
private const val DEFAULT_FAVORITES_PER_PAGE = 25

/** Pause after a failed favourites page before scrolling may request it again. */
internal const val FAVORITES_RETRY_DELAY_MILLIS = 15_000L

enum class FavoriteCategory { ANIME, MANGA, CHARACTER, STAFF }

fun Favorites.pageInfo(category: FavoriteCategory): PageInfo = when (category) {
    FavoriteCategory.ANIME -> animeFavorites.pageInfo
    FavoriteCategory.MANGA -> mangaFavorites.pageInfo
    FavoriteCategory.CHARACTER -> charactersFavorites.pageInfo
    FavoriteCategory.STAFF -> staffFavorites.pageInfo
}

fun Favorites.hasMore(category: FavoriteCategory): Boolean = pageInfo(category).hasNextPage == true

/**
 * Fetches the next page of [category] for [userId] and returns [favorites] with it appended.
 * Only the requested category is queried; the other lists are returned untouched.
 */
suspend fun loadNextFavoritesPage(
    apolloClient: ApolloClient,
    userId: Int,
    favorites: Favorites,
    category: FavoriteCategory
): Favorites {
    val current = favorites.pageInfo(category)
    val perPage = current.perPage?.takeIf { it > 0 } ?: DEFAULT_FAVORITES_PER_PAGE
    val nextPage = (current.currentPage?.takeIf { it > 0 } ?: 1) + 1

    val response = apolloClient.query(
        UserFavoritesPageQuery(
            userId = Optional.present(userId),
            page = Optional.present(nextPage),
            perPage = Optional.present(perPage),
            includeAnime = Optional.present(category == FavoriteCategory.ANIME),
            includeManga = Optional.present(category == FavoriteCategory.MANGA),
            includeCharacters = Optional.present(category == FavoriteCategory.CHARACTER),
            includeStaff = Optional.present(category == FavoriteCategory.STAFF)
        )
    ).execute()

    val page = response.data?.User?.favourites
        ?: error(response.errors?.firstOrNull()?.message ?: "Favorites could not be loaded")

    return when (category) {
        FavoriteCategory.ANIME -> {
            val anime = page.anime ?: return favorites
            favorites.copy(
                animeFavorites = favorites.animeFavorites.copy(
                    nodes = (favorites.animeFavorites.nodes + anime.nodes.orEmpty().mapNotNull {
                        it?.let { node -> media(node.id, node.title?.let { t -> Title(t.romaji, t.english, t.native, t.userPreferred) }, node.coverImage?.let { c -> CoverImage(c.extraLarge, c.large, c.medium, c.color) }) }
                    }).distinctBy { it.id },
                    pageInfo = anime.pageInfo?.let { PageInfo(it.total, it.currentPage, it.lastPage, it.hasNextPage, it.perPage) }
                        ?: favorites.animeFavorites.pageInfo
                )
            )
        }
        FavoriteCategory.MANGA -> {
            val manga = page.manga ?: return favorites
            favorites.copy(
                mangaFavorites = favorites.mangaFavorites.copy(
                    nodes = (favorites.mangaFavorites.nodes + manga.nodes.orEmpty().mapNotNull {
                        it?.let { node -> media(node.id, node.title?.let { t -> Title(t.romaji, t.english, t.native, t.userPreferred) }, node.coverImage?.let { c -> CoverImage(c.extraLarge, c.large, c.medium, c.color) }) }
                    }).distinctBy { it.id },
                    pageInfo = manga.pageInfo?.let { PageInfo(it.total, it.currentPage, it.lastPage, it.hasNextPage, it.perPage) }
                        ?: favorites.mangaFavorites.pageInfo
                )
            )
        }
        FavoriteCategory.CHARACTER -> {
            val characters = page.characters ?: return favorites
            favorites.copy(
                charactersFavorites = favorites.charactersFavorites.copy(
                    nodes = (favorites.charactersFavorites.nodes + characters.nodes.orEmpty().mapNotNull {
                        it?.let { node ->
                            CharacterNode(
                                name = CharacterName(
                                    full = node.name?.full ?: "",
                                    native = node.name?.native ?: "",
                                    userPreferred = node.name?.userPreferred ?: ""
                                ),
                                age = "",
                                description = "",
                                gender = "",
                                id = node.id,
                                favourites = 0,
                                image = CharacterImage(
                                    large = node.image?.large ?: "",
                                    medium = node.image?.medium ?: ""
                                ),
                                isFavourite = true
                            )
                        }
                    }).distinctBy { it.id },
                    pageInfo = characters.pageInfo?.let { PageInfo(it.total, it.currentPage, it.lastPage, it.hasNextPage, it.perPage) }
                        ?: favorites.charactersFavorites.pageInfo
                )
            )
        }
        FavoriteCategory.STAFF -> {
            val staff = page.staff ?: return favorites
            favorites.copy(
                staffFavorites = favorites.staffFavorites.copy(
                    nodes = (favorites.staffFavorites.nodes + staff.nodes.orEmpty().mapNotNull {
                        it?.let { node ->
                            StaffFavoritesNode(
                                image = CharacterImage(
                                    large = node.image?.large ?: "",
                                    medium = node.image?.medium ?: ""
                                ),
                                name = node.name?.userPreferred,
                                id = node.id
                            )
                        }
                    }).distinctBy { it?.id },
                    pageInfo = staff.pageInfo?.let { PageInfo(it.total, it.currentPage, it.lastPage, it.hasNextPage, it.perPage) }
                        ?: favorites.staffFavorites.pageInfo
                )
            )
        }
    }
}

private fun media(id: Int, title: Title?, coverImage: CoverImage?) = Media(
    id = id,
    title = title ?: Title("", "", "", ""),
    coverImage = coverImage ?: CoverImage("", "", "", ""),
    isFavourite = true
)
