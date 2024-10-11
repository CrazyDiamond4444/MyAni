package com.example.myani.data.converter

import com.example.StaffCharactersQuery
import com.example.StaffDetailsQuery
import com.example.StaffMediaQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.Date
import com.example.myani.data.response.MediaListEntry
import com.example.myani.data.response.PageInfo
import com.example.myani.data.response.StaffCharacters
import com.example.myani.data.response.StaffCharactersCharacter
import com.example.myani.data.response.StaffCharactersEdge
import com.example.myani.data.response.StaffCharactersNode
import com.example.myani.data.response.StaffMedia
import com.example.myani.data.response.StaffMediaEdge
import com.example.myani.data.response.StaffMediaNode
import com.example.myani.data.response.Title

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
        isFavourite = this.Staff?.isFavourite ?: false,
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
        edges = this.Staff?.staffMedia?.edges?.map { it ->
            StaffCharactersEdge(
                id = it?.id ?: 0,
                node = StaffCharactersNode(
                    id = it?.node?.id ?: 0,
                    title = it?.node?.title?.userPreferred ?: ""
                ),
                characters = it?.characters?.filterNotNull()?.map {
                    StaffCharactersCharacter(
                        id = it.id,
                        image = CharacterImage(
                            large = it.image?.large ?: "",
                            medium = it.image?.medium ?: ""
                        ),
                        name = it.name?.userPreferred ?: ""
                    )
                } ?: listOf()
            )
        } ?: listOf(),
        pageInfo = PageInfo(
            currentPage = this.Staff?.staffMedia?.pageInfo?.currentPage ?: 0,
            hasNextPage = this.Staff?.staffMedia?.pageInfo?.hasNextPage ?: false,
            perPage = this.Staff?.staffMedia?.pageInfo?.perPage ?: 0,
            total = this.Staff?.staffMedia?.pageInfo?.total ?: 0,
            lastPage = this.Staff?.staffMedia?.pageInfo?.lastPage ?: 0
        )
    )
}

fun StaffMediaQuery.Data.convert() : StaffMedia {
    return StaffMedia(
        pageInfo = PageInfo(
            hasNextPage = this.Staff?.staffMedia?.pageInfo?.hasNextPage ?: false,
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
                        id = it.node?.mediaListEntry?.id ?: 0,
                        mediaId = it.node?.mediaListEntry?.mediaId ?: 0,
                        userId = it.node?.mediaListEntry?.userId ?: 0,
                        status = com.example.myani.data.response.MediaListStatus(
                            it.node?.mediaListEntry?.status.toString()
                        ),
                        score = it.node?.mediaListEntry?.score ?: 0.0,
                        progress = it.node?.mediaListEntry?.progress ?: 0,
                        progressVolumes = it.node?.mediaListEntry?.progressVolumes ?: 0,
                        repeat = it.node?.mediaListEntry?.repeat ?: 0,
                        private = it.node?.mediaListEntry?.private ?: false,
                        hiddenFromStatusLists = it.node?.mediaListEntry?.hiddenFromStatusLists ?: false,
                        customLists = (it.node?.mediaListEntry?.customLists ?: listOf<String>()) as List<String>,
                        startedAt = Date(
                            day = it.node?.mediaListEntry?.startedAt?.day ?: 0,
                            month = it.node?.mediaListEntry?.startedAt?.month ?: 0,
                            year = it.node?.mediaListEntry?.startedAt?.year ?: 0
                        ),
                        completedAt = Date(
                            day = it.node?.mediaListEntry?.startedAt?.day ?: 0,
                            month = it.node?.mediaListEntry?.startedAt?.month ?: 0,
                            year = it.node?.mediaListEntry?.startedAt?.year ?: 0
                        ),
                        updatedAt = it.node?.mediaListEntry?.updatedAt ?: 0,
                        createdAt = it.node?.mediaListEntry?.createdAt ?: 0
                    )
                ),
                staffRole = it.staffRole ?: ""
            )
        } ?: listOf()
    )
}