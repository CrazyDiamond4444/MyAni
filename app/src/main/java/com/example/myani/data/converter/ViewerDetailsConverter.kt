package com.example.myani.data.converter

import com.example.ViewerInformationQuery
import com.example.myani.data.response.AnimeFavorites
import com.example.myani.data.response.CharacterFavorites
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.CharacterName
import com.example.myani.data.response.CharacterNode
import com.example.myani.data.response.Favorites
import com.example.myani.data.response.MangaFavorites
import com.example.myani.data.response.Options
import com.example.myani.data.response.PreviousName
import com.example.myani.data.response.StaffFavorites
import com.example.myani.data.response.StaffFavoritesNode
import com.example.myani.data.response.ViewerDetails
import com.example.myani.helper.parseMultiplePairs

fun ViewerInformationQuery.Data.converter(): ViewerDetails {
    return ViewerDetails(
        avatar = CharacterImage(
            large = this.Viewer?.avatar?.large ?: "",
            medium = this.Viewer?.avatar?.medium ?: ""
        ),
        about = this.Viewer?.about,
        bannerImage = this.Viewer?.bannerImage,
        createdAt = this.Viewer?.createdAt,
        favourites = Favorites(
            animeFavorites = AnimeFavorites(
                nodes = this.Viewer?.favourites?.anime?.nodes?.map {
                    com.example.myani.data.response.Media(
                        id = it?.id ?: 0,
                        title = com.example.myani.data.response.Title(
                            romaji = it?.title?.romaji ?: "",
                            english = it?.title?.english ?: "",
                            native = it?.title?.native ?: "",
                            userPreferred = it?.title?.userPreferred ?: ""
                        ),
                        coverImage = com.example.myani.data.response.CoverImage(
                            extraLarge = it?.coverImage?.extraLarge ?: "",
                            large = it?.coverImage?.large ?: "",
                            medium = it?.coverImage?.medium ?: "",
                            color = it?.coverImage?.color ?: ""
                        ),
                        averageScore = it?.averageScore ?: 0,
                        isAdult = it?.isAdult == true,
                        bannerImage = it?.bannerImage ?: "",
                        status = it?.status?.rawValue.toString(),
                        genres = it?.genres?.filterNotNull() ?: listOf(),
                        episodes = it?.episodes ?: 0,
                        isFavourite = it?.isFavourite == true,
                        isFavouriteBlocked = it?.isFavouriteBlocked == true,
                        favorites = it?.favourites,
                        mediaListEntry = com.example.myani.data.response.MediaListEntry(
                            id = it?.mediaListEntry?.id,
                            mediaId = it?.mediaListEntry?.mediaId,
                            userId = it?.mediaListEntry?.userId,
                            status = it?.mediaListEntry?.status,
                            score = it?.mediaListEntry?.score,
                            progress = it?.mediaListEntry?.progress,
                            progressVolumes = it?.mediaListEntry?.progressVolumes,
                            repeat = it?.mediaListEntry?.repeat,
                            private = it?.mediaListEntry?.private,
                            hiddenFromStatusLists = it?.mediaListEntry?.hiddenFromStatusLists,
                            customLists = parseMultiplePairs(it?.mediaListEntry?.customLists),
                            startedAt = com.example.myani.data.response.DateNullable(
                                day = it?.mediaListEntry?.startedAt?.day,
                                month = it?.mediaListEntry?.startedAt?.month,
                                year = it?.mediaListEntry?.startedAt?.year
                            ),
                            completedAt = com.example.myani.data.response.DateNullable(
                                day = it?.mediaListEntry?.completedAt?.day,
                                month = it?.mediaListEntry?.completedAt?.month,
                                year = it?.mediaListEntry?.completedAt?.year
                            ),
                            updatedAt = it?.mediaListEntry?.updatedAt,
                            createdAt = it?.mediaListEntry?.createdAt,
                        ),
                        meanScore = it?.meanScore ?: 0,
                        nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                            airingAt = it?.nextAiringEpisode?.airingAt ?: 0,
                            episode = it?.nextAiringEpisode?.episode,
                            timeUntilAiring = it?.nextAiringEpisode?.timeUntilAiring ?: 0
                        )
                    )
                } ?: emptyList(),
                pageInfo = com.example.myani.data.response.PageInfo(
                    total = this.Viewer?.favourites?.anime?.pageInfo?.total ?: 0,
                    perPage = this.Viewer?.favourites?.anime?.pageInfo?.perPage ?: 0,
                    currentPage = this.Viewer?.favourites?.anime?.pageInfo?.currentPage ?: 0,
                    lastPage = this.Viewer?.favourites?.anime?.pageInfo?.lastPage ?: 0,
                    hasNextPage = this.Viewer?.favourites?.anime?.pageInfo?.hasNextPage == true
                )
            ),
            charactersFavorites = CharacterFavorites(
                nodes = this.Viewer?.favourites?.characters?.nodes?.map {
                    CharacterNode(
                        id = it?.id ?: 0,
                        name = CharacterName(
                            full = it?.name?.full ?: "",
                            native = it?.name?.native ?: "",
                            userPreferred = it?.name?.userPreferred ?: ""
                        ),
                        image = CharacterImage(
                            large = it?.image?.large ?: "",
                            medium = it?.image?.medium ?: "",
                        ),
                        favourites = it?.favourites ?: 0,
                        age = it?.age ?: "",
                        description = it?.description ?: "",
                        gender = it?.gender ?: "",
                        isFavourite = it?.isFavourite == true
                    )
                } ?: emptyList(),
                pageInfo = com.example.myani.data.response.PageInfo(
                    total = this.Viewer?.favourites?.characters?.pageInfo?.total ?: 0,
                    perPage = this.Viewer?.favourites?.characters?.pageInfo?.perPage ?: 0,
                    lastPage = this.Viewer?.favourites?.characters?.pageInfo?.lastPage ?: 0,
                    currentPage = this.Viewer?.favourites?.characters?.pageInfo?.currentPage ?: 0,
                    hasNextPage = this.Viewer?.favourites?.characters?.pageInfo?.hasNextPage == true
                )
            ),
            mangaFavorites = MangaFavorites(
                nodes = this.Viewer?.favourites?.anime?.nodes?.map {
                    com.example.myani.data.response.Media(
                        id = it?.id ?: 0,
                        title = com.example.myani.data.response.Title(
                            romaji = it?.title?.romaji ?: "",
                            english = it?.title?.english ?: "",
                            native = it?.title?.native ?: "",
                            userPreferred = it?.title?.userPreferred ?: ""
                        ),
                        coverImage = com.example.myani.data.response.CoverImage(
                            extraLarge = it?.coverImage?.extraLarge ?: "",
                            large = it?.coverImage?.large ?: "",
                            medium = it?.coverImage?.medium ?: "",
                            color = it?.coverImage?.color ?: ""
                        ),
                        averageScore = it?.averageScore ?: 0,
                        isAdult = it?.isAdult == true,
                        bannerImage = it?.bannerImage ?: "",
                        status = it?.status?.rawValue.toString(),
                        genres = it?.genres?.filterNotNull() ?: listOf(),
                        episodes = it?.episodes ?: 0,
                        isFavourite = it?.isFavourite == true,
                        favorites = it?.favourites,
                        isFavouriteBlocked = it?.isFavouriteBlocked == true,
                        mediaListEntry = com.example.myani.data.response.MediaListEntry(
                            id = it?.mediaListEntry?.id,
                            mediaId = it?.mediaListEntry?.mediaId,
                            userId = it?.mediaListEntry?.userId,
                            status = it?.mediaListEntry?.status,
                            score = it?.mediaListEntry?.score,
                            progress = it?.mediaListEntry?.progress,
                            progressVolumes = it?.mediaListEntry?.progressVolumes,
                            repeat = it?.mediaListEntry?.repeat,
                            private = it?.mediaListEntry?.private,
                            hiddenFromStatusLists = it?.mediaListEntry?.hiddenFromStatusLists,
                            customLists = parseMultiplePairs(it?.mediaListEntry?.customLists),
                            startedAt = com.example.myani.data.response.DateNullable(
                                day = it?.mediaListEntry?.startedAt?.day,
                                month = it?.mediaListEntry?.startedAt?.month,
                                year = it?.mediaListEntry?.startedAt?.year
                            ),
                            completedAt = com.example.myani.data.response.DateNullable(
                                day = it?.mediaListEntry?.completedAt?.day,
                                month = it?.mediaListEntry?.completedAt?.month,
                                year = it?.mediaListEntry?.completedAt?.year
                            ),
                            updatedAt = it?.mediaListEntry?.updatedAt,
                            createdAt = it?.mediaListEntry?.createdAt,
                        ),
                        meanScore = it?.meanScore ?: 0,
                        nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                            airingAt = it?.nextAiringEpisode?.airingAt ?: 0,
                            episode = it?.nextAiringEpisode?.episode,
                            timeUntilAiring = it?.nextAiringEpisode?.timeUntilAiring ?: 0
                        )
                    )
                } ?: emptyList(),
                pageInfo = com.example.myani.data.response.PageInfo(
                    total = this.Viewer?.favourites?.anime?.pageInfo?.total ?: 0,
                    perPage = this.Viewer?.favourites?.anime?.pageInfo?.perPage ?: 0,
                    currentPage = this.Viewer?.favourites?.anime?.pageInfo?.currentPage ?: 0,
                    lastPage = this.Viewer?.favourites?.anime?.pageInfo?.lastPage ?: 0,
                    hasNextPage = this.Viewer?.favourites?.anime?.pageInfo?.hasNextPage == true
                )
            ),
            staffFavorites = StaffFavorites(
                nodes = this.Viewer?.favourites?.staff?.nodes?.map {
                    StaffFavoritesNode(
                        name = it?.name?.userPreferred,
                        image = CharacterImage(
                            large = it?.image?.large ?: "",
                            medium = it?.image?.medium ?: "",
                        ),
                        id = it?.id ?: 0,
                    )
                } ?: emptyList(),
                pageInfo = com.example.myani.data.response.PageInfo(
                    total = this.Viewer?.favourites?.staff?.pageInfo?.total ?: 0,
                    perPage = this.Viewer?.favourites?.staff?.pageInfo?.perPage ?: 0,
                    currentPage = this.Viewer?.favourites?.staff?.pageInfo?.currentPage ?: 0,
                    lastPage = this.Viewer?.favourites?.staff?.pageInfo?.lastPage ?: 0,
                    hasNextPage = this.Viewer?.favourites?.staff?.pageInfo?.hasNextPage == true
                )
            )
        ),
        id = this.Viewer?.id,
        name = this.Viewer?.name,
        options = Options(
            displayAdultContent = this.Viewer?.options?.displayAdultContent,
            profileColor = this.Viewer?.options?.profileColor,
            titleLanguage = this.Viewer?.options?.titleLanguage
        ),
        previousNames = this.Viewer?.previousNames?.map {
            PreviousName(
                name = it?.name
            )
        },
        siteUrl = this.Viewer?.siteUrl,
        unreadNotificationCount = this.Viewer?.unreadNotificationCount,
        updatedAt = this.Viewer?.updatedAt,
        isFollowing = this.Viewer?.isFollowing
    )
}