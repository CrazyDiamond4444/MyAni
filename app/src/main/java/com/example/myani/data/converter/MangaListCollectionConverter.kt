package com.example.myani.data.converter

import com.example.MangaListCollectionQuery
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.Entry
import com.example.myani.data.response.Lists
import com.example.myani.data.response.Media
import com.example.myani.data.response.MediaList
import com.example.myani.helper.parseMultiplePairs

fun MangaListCollectionQuery.Data.convert(): MediaList? {
    return MediaList(
        lists = this.MediaListCollection?.lists?.map {
            Lists(
                entries = it?.entries?.map {
                    Entry(
                        score = it?.score,
                        status = it?.status.toString(),
                        progress = it?.progress ?: 0,
                        media = Media(
                            id = it?.media?.id ?: 0,
                            title = com.example.myani.data.response.Title(
                                romaji = it?.media?.title?.romaji ?: "",
                                english = it?.media?.title?.english ?: "",
                                native = it?.media?.title?.native ?: "",
                                userPreferred = it?.media?.title?.userPreferred ?: ""
                            ),
                            coverImage = com.example.myani.data.response.CoverImage(
                                extraLarge = it?.media?.coverImage?.extraLarge ?: "",
                                large = it?.media?.coverImage?.large ?: "",
                                medium = it?.media?.coverImage?.medium ?: "",
                                color = it?.media?.coverImage?.color ?: ""
                            ),
                            averageScore = it?.media?.averageScore ?: 0,
                            isAdult = it?.media?.isAdult ?: false,
                            bannerImage = it?.media?.bannerImage ?: "",
                            status = it?.media?.status?.toString() ?: "",
                            genres = it?.media?.genres?.filterNotNull() ?: listOf(),
                            format = it?.media?.format?.toString() ?: "",
                            episodes = it?.media?.chapters ?: 0,
                            volumes = it?.media?.volumes ?: 0,
                            nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                                airingAt = it?.media?.nextAiringEpisode?.airingAt ?: 0,
                                episode = it?.media?.nextAiringEpisode?.episode,
                                timeUntilAiring = it?.media?.nextAiringEpisode?.timeUntilAiring ?: 0
                            ),
                            isFavourite = it?.media?.isFavourite ?: false,
                            isFavouriteBlocked = it?.media?.isFavouriteBlocked ?: false,
                            mediaListEntry = com.example.myani.data.response.MediaListEntry(
                                id = it?.media?.mediaListEntry?.id,
                                mediaId = it?.media?.mediaListEntry?.mediaId,
                                userId = it?.media?.mediaListEntry?.userId,
                                status = it?.media?.mediaListEntry?.status,
                                score = it?.media?.mediaListEntry?.score,
                                progress = it?.media?.mediaListEntry?.progress,
                                progressVolumes = it?.media?.mediaListEntry?.progressVolumes,
                                repeat = it?.media?.mediaListEntry?.repeat,
                                private = it?.media?.mediaListEntry?.private,
                                hiddenFromStatusLists = it?.media?.mediaListEntry?.hiddenFromStatusLists,
                                customLists = parseMultiplePairs(it?.media?.mediaListEntry?.customLists),
                                startedAt = com.example.myani.data.response.DateNullable(
                                    day = it?.media?.mediaListEntry?.startedAt?.day,
                                    month = it?.media?.mediaListEntry?.startedAt?.month,
                                    year = it?.media?.mediaListEntry?.startedAt?.year
                                ),
                                completedAt = com.example.myani.data.response.DateNullable(
                                    day = it?.media?.mediaListEntry?.completedAt?.day,
                                    month = it?.media?.mediaListEntry?.completedAt?.month,
                                    year = it?.media?.mediaListEntry?.completedAt?.year
                                ),
                                updatedAt = it?.media?.mediaListEntry?.updatedAt,
                                createdAt = it?.media?.mediaListEntry?.createdAt,
                                notes = it?.media?.mediaListEntry?.notes,
                            ),
                            meanScore = it?.media?.meanScore ?: 0
                        ),
                        progressVolumes = it?.progressVolumes ?: 0,
                        repeat = it?.repeat ?: 0,
                        updatedAt = it?.updatedAt,
                        createdAt = it?.createdAt,
                        startedAt = it?.startedAt?.let { date -> DateNullable(date.day, date.month, date.year) },
                        completedAt = it?.completedAt?.let { date -> DateNullable(date.day, date.month, date.year) },
                    )

                } ?: emptyList(),
                name = it?.name ?: "",
                status = it?.status?.rawValue.toString()
            )
        } ?: emptyList()
    )
}