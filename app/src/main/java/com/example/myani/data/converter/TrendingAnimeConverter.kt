package com.example.myani.data.converter

import com.example.SearchAnimeTrendQuery
import com.example.myani.data.response.CoverImage
import com.example.myani.data.response.Media
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.PagedMediaResponse
import com.example.myani.data.response.Title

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
                    id = it.mediaListEntry?.id ?: 0,
                    userId = it.mediaListEntry?.userId ?: 0,
                    mediaId = it.mediaListEntry?.mediaId ?: 0,
                    status = it.mediaListEntry?.status?.rawValue,
                    score = it.mediaListEntry?.score ?: 0.0,
                    progress = it.mediaListEntry?.progress ?: 0,
                    progressVolumes = it.mediaListEntry?.progressVolumes ?: 0,
                    repeat = it.mediaListEntry?.repeat ?: 0,
                    private = it.mediaListEntry?.private ?: false,
                    hiddenFromStatusLists = it.mediaListEntry?.hiddenFromStatusLists ?: false,
                    customLists = it.mediaListEntry?.customLists ?: listOf<Any>(),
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
                    updatedAt = it.mediaListEntry?.updatedAt ?: 0,
                    createdAt = it.mediaListEntry?.createdAt ?: 0

                ),
                format = it.format.toString(),
                meanScore = it.meanScore ?: 0
            )
        } ?: listOf()
    )

}