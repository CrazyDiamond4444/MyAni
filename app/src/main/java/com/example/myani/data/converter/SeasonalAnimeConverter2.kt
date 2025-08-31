package com.example.myani.data.converter

import com.example.HomeQueriesQuery
import com.example.myani.data.response.CoverImage
import com.example.myani.data.response.Media
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.PagedMediaResponse
import com.example.myani.data.response.Title
import com.example.myani.helper.parseMultiplePairs

fun HomeQueriesQuery.Data.convert() : PagedMediaResponse<com.example.myani.data.response.Media> {
    return PagedMediaResponse(
        pageInfo = PageInfo(
            total = this.Seasonal?.pageInfo?.total ?: 0,
            currentPage = this.Seasonal?.pageInfo?.currentPage ?: 0,
            lastPage = this.Seasonal?.pageInfo?.lastPage ?: 0,
            hasNextPage = this.Seasonal?.pageInfo?.hasNextPage ?: false,
            perPage = this.Seasonal?.pageInfo?.perPage ?: 0
        ),
        media = this.Seasonal?.media?.filterNotNull()?.map {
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
                        day = it.mediaListEntry?.startedAt?.year,
                        month = it.mediaListEntry?.startedAt?.month,
                        year = it.mediaListEntry?.startedAt?.day
                    ),
                    completedAt = com.example.myani.data.response.DateNullable(
                        day = it.mediaListEntry?.completedAt?.year,
                        month = it.mediaListEntry?.completedAt?.month,
                        year = it.mediaListEntry?.completedAt?.day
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