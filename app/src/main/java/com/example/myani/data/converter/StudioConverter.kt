package com.example.myani.data.converter

import com.example.SearchStudioQuery
import com.example.StudioDetailsQuery
import com.example.myani.data.response.CoverImage
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.StaffMediaNode
import com.example.myani.data.response.StudioSearchResult
import com.example.myani.data.response.StudioDetails
import com.example.myani.data.response.StudioMedia
import com.example.myani.data.response.StudioMediaEdge
import com.example.myani.data.response.Title

fun SearchStudioQuery.Data.convertStudios(): List<StudioSearchResult> {
    return this.Page?.studios?.filterNotNull()?.map { studio ->
        val cover = studio.media?.nodes?.firstOrNull()?.coverImage
        StudioSearchResult(
            id = studio.id,
            name = studio.name,
            isAnimationStudio = studio.isAnimationStudio,
            favourites = studio.favourites ?: 0,
            isFavourite = studio.isFavourite == true,
            coverImage = cover?.large ?: cover?.medium
        )
    } ?: emptyList()
}

/** Returns null when the studio does not exist. */
fun StudioDetailsQuery.Data.convert(): StudioDetails? {
    val studio = this.Studio ?: return null
    val media = studio.media
    return StudioDetails(
        id = studio.id,
        name = studio.name,
        siteUrl = studio.siteUrl ?: "",
        isAnimationStudio = studio.isAnimationStudio,
        isFavourite = studio.isFavourite == true,
        favourites = studio.favourites ?: 0,
        media = StudioMedia(
            pageInfo = PageInfo(
                total = media?.pageInfo?.total ?: 0,
                currentPage = media?.pageInfo?.currentPage ?: 0,
                lastPage = media?.pageInfo?.lastPage ?: 0,
                hasNextPage = media?.pageInfo?.hasNextPage == true,
                perPage = media?.pageInfo?.perPage ?: 0
            ),
            edges = media?.edges?.filterNotNull()?.mapNotNull { edge ->
                val node = edge.node ?: return@mapNotNull null
                StudioMediaEdge(
                    id = edge.id ?: node.id,
                    isMainStudio = edge.isMainStudio,
                    seasonYear = node.seasonYear,
                    node = StaffMediaNode(
                        id = node.id,
                        title = Title(
                            romaji = node.title?.romaji ?: "",
                            english = node.title?.english ?: "",
                            native = node.title?.native ?: "",
                            userPreferred = node.title?.userPreferred ?: ""
                        ),
                        coverImage = CoverImage(
                            extraLarge = node.coverImage?.extraLarge ?: "",
                            large = node.coverImage?.large ?: "",
                            medium = node.coverImage?.medium ?: "",
                            color = node.coverImage?.color ?: ""
                        ),
                        averageScore = node.averageScore,
                        mediaListEntry = null,
                        format = node.format?.toString() ?: ""
                    )
                )
            } ?: emptyList()
        )
    )
}
