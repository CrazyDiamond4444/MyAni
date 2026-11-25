package com.example.myani.data.converter

import com.example.HomeQueriesQuery
import com.example.SearchAnimeTrendQuery
import com.example.myani.data.response.CoverImage
import com.example.myani.data.response.Media
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.PagedMediaResponse
import com.example.myani.data.response.Title
import com.example.myani.helper.parseMultiplePairs

fun HomeQueriesQuery.MediaTrend.convert() : PagedMediaResponse<Media> {

    return PagedMediaResponse(
        pageInfo = PageInfo(
            total = this.pageInfo?.total ?: 0,
            currentPage = this.pageInfo?.currentPage ?: 0,
            lastPage = this.pageInfo?.lastPage ?: 0,
            hasNextPage = this.pageInfo?.hasNextPage ?: false,
            perPage = this.pageInfo?.perPage ?: 0
        ),
        media = this.media?.filterNotNull()?.map {
            Media(
                id = it.id,
                Title(
                    romaji = it.title?.romaji ?: "",
                    english = it.title?.english ?: "",
                    native = it.title?.native ?: "",
                    userPreferred = it.title?.userPreferred ?: ""
                ),
                CoverImage(
                    extraLarge = it.coverImage?.extraLarge ?: "",
                    large = it.coverImage?.large ?: "",
                    medium = it.coverImage?.medium ?: "",
                    color = it.coverImage?.color ?: ""
                ),
                averageScore = it.averageScore ?: 0,
                isAdult = it.isAdult ?: false,
                genres = it.genres ?: listOf(),
                episodes = it.episodes ?: 0,
                bannerImage = it.bannerImage ?: "",
                nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                    airingAt = it.nextAiringEpisode?.airingAt ?: 0,
                    episode = it.nextAiringEpisode?.episode,
                    timeUntilAiring = it.nextAiringEpisode?.timeUntilAiring ?: 0
                ),
                isFavourite = it.isFavourite,
                isFavouriteBlocked = it.isFavouriteBlocked,
                status = it.status.toString(),
                mediaListEntry = com.example.myani.data.response.MediaListEntry(
                    id = it.mediaListEntry?.id,
                    userId = it.mediaListEntry?.userId,
                    mediaId = it.mediaListEntry?.mediaId,
                    status = it.mediaListEntry?.status,
                    score = it.mediaListEntry?.score,
                    progress = it.mediaListEntry?.progress,
                    progressVolumes = it.mediaListEntry?.progressVolumes,
                    repeat = it.mediaListEntry?.repeat,
                    private = it.mediaListEntry?.private,
                    hiddenFromStatusLists = it.mediaListEntry?.hiddenFromStatusLists,
                    customLists = parseMultiplePairs(it.mediaListEntry?.customLists),
                    startedAt = com.example.myani.data.response.DateNullable(
                        year = it.mediaListEntry?.startedAt?.year,
                        month = it.mediaListEntry?.startedAt?.month,
                        day = it.mediaListEntry?.startedAt?.day
                    ),
                    completedAt = com.example.myani.data.response.DateNullable(
                        year = it.mediaListEntry?.completedAt?.year,
                        month = it.mediaListEntry?.completedAt?.month,
                        day = it.mediaListEntry?.completedAt?.day
                    ),
                    updatedAt = it.mediaListEntry?.updatedAt,
                    createdAt = it.mediaListEntry?.createdAt

                ),
                format = it.format.toString(),
                meanScore = it.meanScore ?: 0
            )
        } ?: listOf()
    )

}

/** Paged trending anime, used by the "Trending Now" see-all screen. */
fun SearchAnimeTrendQuery.Data.convert() : PagedMediaResponse<Media> {
    return PagedMediaResponse(
        pageInfo = PageInfo(
            total = Page?.pageInfo?.total ?: 0,
            currentPage = Page?.pageInfo?.currentPage ?: 0,
            lastPage = Page?.pageInfo?.lastPage ?: 0,
            hasNextPage = Page?.pageInfo?.hasNextPage ?: false,
            perPage = Page?.pageInfo?.perPage ?: 0
        ),
        media = Page?.media?.filterNotNull()?.map {
            Media(
                id = it.id,
                Title(
                    romaji = it.title?.romaji ?: "",
                    english = it.title?.english ?: "",
                    native = it.title?.native ?: "",
                    userPreferred = it.title?.userPreferred ?: ""
                ),
                CoverImage(
                    extraLarge = it.coverImage?.extraLarge ?: "",
                    large = it.coverImage?.large ?: "",
                    medium = it.coverImage?.medium ?: "",
                    color = it.coverImage?.color ?: ""
                ),
                averageScore = it.averageScore ?: 0,
                isAdult = it.isAdult ?: false,
                genres = it.genres ?: listOf(),
                episodes = it.episodes,
                bannerImage = it.bannerImage ?: "",
                nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                    airingAt = it.nextAiringEpisode?.airingAt ?: 0,
                    episode = it.nextAiringEpisode?.episode,
                    timeUntilAiring = it.nextAiringEpisode?.timeUntilAiring ?: 0
                ),
                isFavourite = it.isFavourite,
                isFavouriteBlocked = it.isFavouriteBlocked,
                status = it.status?.toString() ?: "",
                mediaListEntry = com.example.myani.data.response.MediaListEntry(
                    id = it.mediaListEntry?.id,
                    userId = it.mediaListEntry?.userId,
                    mediaId = it.mediaListEntry?.mediaId,
                    status = it.mediaListEntry?.status,
                    score = it.mediaListEntry?.score,
                    progress = it.mediaListEntry?.progress,
                    progressVolumes = it.mediaListEntry?.progressVolumes,
                    repeat = it.mediaListEntry?.repeat,
                    private = it.mediaListEntry?.private,
                    hiddenFromStatusLists = it.mediaListEntry?.hiddenFromStatusLists,
                    customLists = parseMultiplePairs(it.mediaListEntry?.customLists),
                    startedAt = com.example.myani.data.response.DateNullable(
                        day = it.mediaListEntry?.startedAt?.day,
                        month = it.mediaListEntry?.startedAt?.month,
                        year = it.mediaListEntry?.startedAt?.year
                    ),
                    completedAt = com.example.myani.data.response.DateNullable(
                        day = it.mediaListEntry?.completedAt?.day,
                        month = it.mediaListEntry?.completedAt?.month,
                        year = it.mediaListEntry?.completedAt?.year
                    ),
                    updatedAt = it.mediaListEntry?.updatedAt,
                    createdAt = it.mediaListEntry?.createdAt
                ),
                format = it.format?.toString() ?: "",
                meanScore = it.meanScore ?: 0,
            )
        } ?: listOf()
    )
}
