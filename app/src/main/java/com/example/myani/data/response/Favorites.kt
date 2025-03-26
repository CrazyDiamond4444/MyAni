package com.example.myani.data.response

data class Favorites(
    val animeFavorites: AnimeFavorites,
    val charactersFavorites: CharacterFavorites,
    val mangaFavorites: MangaFavorites,
    val staffFavorites: StaffFavorites,
)

data class AnimeFavorites(
    val pageInfo: PageInfo,
    val nodes: List<Media>,
)

data class CharacterFavorites(
    val pageInfo: PageInfo,
    val nodes: List<CharacterNode>,
)

data class MangaFavorites(
    val pageInfo: PageInfo,
    val nodes: List<Media>,
)

data class StaffFavorites(
    val pageInfo: PageInfo,
    val nodes: List<StaffFavoritesNode?>,
)

data class StaffFavoritesNode(
    val image: CharacterImage,
    val name: String?,
    val id: Int
)