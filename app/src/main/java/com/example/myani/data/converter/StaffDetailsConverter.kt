package com.example.myani.data.converter

import com.example.StaffCharactersQuery
import com.example.StaffDetailsQuery
import com.example.StaffMediaQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.Date
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.MediaListEntry
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.StaffCharacters
import com.example.myani.data.response.StaffCharactersCharacter
import com.example.myani.data.response.StaffCharactersEdge
import com.example.myani.data.response.StaffMedia
import com.example.myani.data.response.StaffMediaEdge
import com.example.myani.data.response.StaffMediaNode
import com.example.myani.data.response.Title
import com.example.myani.helper.parseMultiplePairs

fun StaffDetailsQuery.Data.convert() : com.example.myani.data.response.StaffDetails {
    return com.example.myani.data.response.StaffDetails(
        id = this.Staff?.id ?: 0,
        image = CharacterImage(
            large = this.Staff?.image?.large ?: "",
            medium = this.Staff?.image?.medium ?: ""
        ),
        name = com.example.myani.data.response.StaffName(
            userPreferred = this.Staff?.name?.userPreferred ?: "",
            full = this.Staff?.name?.full ?: "",
            first = this.Staff?.name?.first ?: "",
            last = this.Staff?.name?.last ?: "",
            middle = this.Staff?.name?.middle ?: "",
            native = this.Staff?.name?.native ?: "",
            alternative = (this.Staff?.name?.alternative ?: "").toString()
        ),
        isFavourite = this.Staff?.isFavourite == true,
        isFavouriteBlocked = this.Staff?.isFavouriteBlocked == true,
        occupations = this.Staff?.primaryOccupations?.filterNotNull().orEmpty(),
        language = this.Staff?.languageV2,
        favourites = this.Staff?.favourites ?: 0,
        age = this.Staff?.age ?: 0,
        bloodType = this.Staff?.bloodType ?: "Unknown",
        description = this.Staff?.description ?: "",
        gender = this.Staff?.gender ?: "Unknown",
        homeTown = this.Staff?.homeTown ?: "Unknown",
        siteUrl = this.Staff?.siteUrl ?: "",
        dateOfBirth = Date(
            day = this.Staff?.dateOfBirth?.day ?: 0,
            month = this.Staff?.dateOfBirth?.month ?: 0,
            year = this.Staff?.dateOfBirth?.year ?: 0
        ),
        dateOfDeath = Date(
            day = this.Staff?.dateOfDeath?.day ?: 0,
            month = this.Staff?.dateOfDeath?.month ?: 0,
            year = this.Staff?.dateOfDeath?.year ?: 0
        )
    )
}

fun StaffCharactersQuery.Data.convert() : StaffCharacters {
    return StaffCharacters(
        edges = this.Staff?.characterMedia?.edges?.map { it ->
            StaffCharactersEdge(
                id = it?.id ?: 0,
                node = com.example.myani.data.response.Media(
                    id = it?.node?.id ?: 0,
                    title = Title(
                        romaji = it?.node?.title?.romaji ?: "",
                        english = it?.node?.title?.english ?: "",
                        native = it?.node?.title?.native ?: "",
                        userPreferred = it?.node?.title?.userPreferred ?: ""
                    ),
                    coverImage = com.example.myani.data.response.CoverImage(
                        extraLarge = it?.node?.coverImage?.extraLarge ?: "",
                        large = it?.node?.coverImage?.large ?: "",
                        medium = it?.node?.coverImage?.medium ?: "",
                        color = it?.node?.coverImage?.color ?: ""
                    ),
                    averageScore = it?.node?.averageScore ?: 0,
                    isAdult = it?.node?.isAdult ?: false,
                    bannerImage = it?.node?.bannerImage ?: "",
                    status = it?.node?.status?.toString() ?: "",
                    genres = it?.node?.genres?.filterNotNull() ?: listOf(),
                    format = it?.node?.format?.toString() ?: "",
                    episodes = it?.node?.episodes ?: 0,
                    nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                        airingAt = it?.node?.nextAiringEpisode?.airingAt ?: 0,
                        episode = it?.node?.nextAiringEpisode?.episode,
                        timeUntilAiring = it?.node?.nextAiringEpisode?.timeUntilAiring ?: 0
                    ),
                    isFavourite = it?.node?.isFavourite ?: false,
                    isFavouriteBlocked = it?.node?.isFavouriteBlocked ?: false,
                    mediaListEntry = MediaListEntry(
                        id = it?.node?.mediaListEntry?.id,
                        mediaId = it?.node?.mediaListEntry?.mediaId,
                        userId = it?.node?.mediaListEntry?.userId,
                        status = it?.node?.mediaListEntry?.status,
                        score = it?.node?.mediaListEntry?.score,
                        progress = it?.node?.mediaListEntry?.progress,
                        progressVolumes = it?.node?.mediaListEntry?.progressVolumes,
                        repeat = it?.node?.mediaListEntry?.repeat,
                        private = it?.node?.mediaListEntry?.private,
                        hiddenFromStatusLists = it?.node?.mediaListEntry?.hiddenFromStatusLists,
                        customLists = parseMultiplePairs(it?.node?.mediaListEntry?.customLists),
                        startedAt = DateNullable(
                            day = it?.node?.mediaListEntry?.startedAt?.day,
                            month = it?.node?.mediaListEntry?.startedAt?.month,
                            year = it?.node?.mediaListEntry?.startedAt?.year
                        ),
                        completedAt = DateNullable(
                            day = it?.node?.mediaListEntry?.completedAt?.day,
                            month = it?.node?.mediaListEntry?.completedAt?.month,
                            year = it?.node?.mediaListEntry?.completedAt?.year
                        ),
                        updatedAt = it?.node?.mediaListEntry?.updatedAt,
                        createdAt = it?.node?.mediaListEntry?.createdAt,
                    )
                ),
                characters = it?.characters?.filterNotNull()?.map {
                    StaffCharactersCharacter(
                        id = it.id,
                        image = CharacterImage(
                            large = it.image?.large ?: "",
                            medium = it.image?.medium ?: ""
                        ),
                        name = it.name?.userPreferred ?: "",
                        favourites = it.favourites ?: 0,
                        isFavourite = it.isFavourite == true
                    )
                } ?: listOf()
            )
        } ?: listOf(),
        pageInfo = PageInfo(
            currentPage = this.Staff?.characterMedia?.pageInfo?.currentPage ?: 0,
            hasNextPage = this.Staff?.characterMedia?.pageInfo?.hasNextPage == true,
            perPage = this.Staff?.characterMedia?.pageInfo?.perPage ?: 0,
            total = this.Staff?.characterMedia?.pageInfo?.total ?: 0,
            lastPage = this.Staff?.characterMedia?.pageInfo?.lastPage ?: 0
        )
    )
}

fun StaffMediaQuery.Data.convert() : StaffMedia {
    return StaffMedia(
        pageInfo = PageInfo(
            hasNextPage = this.Staff?.staffMedia?.pageInfo?.hasNextPage == true,
            perPage = this.Staff?.staffMedia?.pageInfo?.perPage ?: 0,
            total = this.Staff?.staffMedia?.pageInfo?.total ?: 0,
            lastPage = this.Staff?.staffMedia?.pageInfo?.lastPage ?: 0,
            currentPage = this.Staff?.staffMedia?.pageInfo?.currentPage ?: 0
        ),
        edges = this.Staff?.staffMedia?.edges?.filterNotNull()?.map {
            StaffMediaEdge(
                id = it.id ?: 0,
                node = StaffMediaNode(
                    id = it.node?.id ?: 0,
                    isAdult = it.node?.isAdult == true,
                    title = Title(
                        romaji = it.node?.title?.romaji ?: "",
                        english = it.node?.title?.english ?: "",
                        native = it.node?.title?.native ?: "",
                        userPreferred = it.node?.title?.userPreferred ?: ""
                    ),
                    coverImage = com.example.myani.data.response.CoverImage(
                        extraLarge = it.node?.coverImage?.extraLarge ?: "",
                        large = it.node?.coverImage?.large ?: "",
                        medium = it.node?.coverImage?.medium ?: "",
                        color = it.node?.coverImage?.color ?: ""
                    ),
                    averageScore = it.node?.averageScore ?: 0,
                    format = (it.node?.format ?: "").toString(),
                    mediaListEntry = MediaListEntry(
                        id = it.node?.mediaListEntry?.id,
                        mediaId = it.node?.mediaListEntry?.mediaId,
                        userId = it.node?.mediaListEntry?.userId,
                        status = it.node?.mediaListEntry?.status,
                        score = it.node?.mediaListEntry?.score,
                        progress = it.node?.mediaListEntry?.progress,
                        progressVolumes = it.node?.mediaListEntry?.progressVolumes,
                        repeat = it.node?.mediaListEntry?.repeat,
                        private = it.node?.mediaListEntry?.private,
                        hiddenFromStatusLists = it.node?.mediaListEntry?.hiddenFromStatusLists,
                        customLists = parseMultiplePairs(it.node?.mediaListEntry?.customLists),
                        startedAt = DateNullable(
                            day = it.node?.mediaListEntry?.startedAt?.day,
                            month = it.node?.mediaListEntry?.startedAt?.month,
                            year = it.node?.mediaListEntry?.startedAt?.year
                        ),
                        completedAt = DateNullable(
                            day = it.node?.mediaListEntry?.startedAt?.day,
                            month = it.node?.mediaListEntry?.startedAt?.month,
                            year = it.node?.mediaListEntry?.startedAt?.year
                        ),
                        updatedAt = it.node?.mediaListEntry?.updatedAt,
                        createdAt = it.node?.mediaListEntry?.createdAt
                    )
                ),
                staffRole = it.staffRole ?: ""
            )
        } ?: listOf()
    )
}
