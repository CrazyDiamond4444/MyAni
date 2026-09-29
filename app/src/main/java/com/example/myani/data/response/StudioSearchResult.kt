package com.example.myani.data.response

/** A studio as shown in search results. */
data class StudioSearchResult(
    val id: Int,
    val name: String,
    val isAnimationStudio: Boolean,
    val favourites: Int,
    val isFavourite: Boolean,
    /** Cover of the studio's most popular main work; studios have no image of their own. */
    val coverImage: String?,
)
