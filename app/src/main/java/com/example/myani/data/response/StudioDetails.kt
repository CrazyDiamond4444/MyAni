package com.example.myani.data.response

data class StudioDetails(
    val id: Int,
    val name: String,
    val siteUrl: String,
    val isAnimationStudio: Boolean,
    val isFavourite: Boolean,
    val favourites: Int,
    val media: StudioMedia,
)

data class StudioMedia(
    val pageInfo: PageInfo?,
    val edges: List<StudioMediaEdge>,
)

data class StudioMediaEdge(
    val id: Int,
    val isMainStudio: Boolean,
    val seasonYear: Int?,
    /** Reuses the staff media node shape: the shared media card only needs these fields. */
    val node: StaffMediaNode,
)
