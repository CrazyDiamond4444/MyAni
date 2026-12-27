package com.example.myani.data.converter

import com.example.GetAnimeDetailsQuery
import com.example.myani.data.response.CharacterEdge
import com.example.myani.data.response.CharacterNode
import com.example.myani.data.response.Characters
import com.example.myani.data.response.CoverImage
import com.example.myani.data.response.EndDate
import com.example.myani.data.response.ExternalLink
import com.example.myani.data.response.MediaDetails
import com.example.myani.data.response.StartDate
import com.example.myani.data.response.Studios
import com.example.myani.data.response.Tag
import com.example.myani.data.response.Title
import com.example.myani.data.response.VoiceActorNode
import com.example.myani.data.response.Recommendation
import com.example.myani.data.response.RelatedMedia
import com.example.myani.data.response.Staff2
import com.example.myani.data.response.Trailer
import com.example.myani.helper.parseMultiplePairs

fun GetAnimeDetailsQuery.Data.convert(): MediaDetails {
    return this.Media.let { media ->
        MediaDetails(
            id = media?.id ?: 0,
            title = Title(
                romaji = media?.title?.romaji ?: "",
                english = media?.title?.english ?: "",
                native = media?.title?.native ?: "",
                userPreferred = media?.title?.userPreferred ?: ""
            ),
            coverImage = CoverImage(
                extraLarge = media?.coverImage?.extraLarge ?: "",
                large = media?.coverImage?.large ?: "",
                medium = media?.coverImage?.medium ?: "",
                color = media?.coverImage?.color ?: ""
            ),
            averageScore = media?.averageScore ?: 0,
            isAdult = media?.isAdult ?: false,
            bannerImage = media?.bannerImage,
            description = media?.description,
            startDate = StartDate(
                day = media?.startDate?.day,
                month = media?.startDate?.month,
                year = media?.startDate?.year
            ),
            episodes = media?.episodes,
            duration = media?.duration,
            status = media?.status?.toString(),
            genres = media?.genres?.filterNotNull() ?: listOf(),
            type = media?.type?.toString() ?: "",
            format = media?.format?.toString() ?: "",
            season = media?.season?.toString(),
            seasonYear = media?.seasonYear,
            favorites = media?.favourites ?: 0,
            popularity = media?.popularity ?: 0,
            tags = media?.tags?.map { tag ->
                Tag(
                    name = tag?.name ?: "",
                    rank = tag?.rank ?: 0
                )
            } ?: listOf(),
            studios = Studios(
                nodes = media?.studios?.nodes?.filterNotNull()?.map { node ->
                    com.example.myani.data.response.NodeStudio(
                        id = node.id,
                        name = node.name,
                        isAnimationStudio = node.isAnimationStudio
                    )
                } ?: listOf()
            ),
            characters = Characters(
                edges = media?.characters?.edges?.filterNotNull()?.map {
                    CharacterEdge(
                        id = it.id ?: 0,
                        node = CharacterNode(
                            name = com.example.myani.data.response.CharacterName(
                                full = it.node?.name?.full ?: "",
                                native = it.node?.name?.native ?: "",
                                userPreferred = it.node?.name?.userPreferred ?: ""
                            ),
                            age = (it.node?.age ?: 0).toString(),
                            description = it.node?.description ?: "",
                            gender = it.node?.gender ?: "",
                            favourites = it.node?.favourites ?: 0,
                            image = com.example.myani.data.response.CharacterImage(
                                large = it.node?.image?.large ?: "",
                                medium = it.node?.image?.medium ?: ""
                            ),
                            id = it.node?.id ?: 0,
                            isFavourite = it.node?.isFavourite ?: false,
                        ),
                        role = it.role?.toString(),
                        voiceActors = it.voiceActors?.filterNotNull()?.map { va ->
                            VoiceActorNode(
                                isFavourite = va.isFavourite,
                                id = va.id,
                                name = com.example.myani.data.response.VoiceActorName(
                                    userPreferred = va.name?.userPreferred ?: "",
                                ),
                                image = com.example.myani.data.response.VoiceActorImage(
                                    large = va.image?.large ?: "",
                                    medium = va.image?.medium ?: ""
                                ),
                                languageV2 = va.languageV2.toString()
                            )
                        }
                    )


                }
            ),
            nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                airingAt = media?.nextAiringEpisode?.airingAt ?: 0,
                episode = media?.nextAiringEpisode?.episode,
                timeUntilAiring = media?.nextAiringEpisode?.timeUntilAiring ?: 0
            ),
            source = media?.source?.toString() ?: "",
            externalLinks = media?.externalLinks?.map { links->
                ExternalLink(
                    color = links?.color ?: "",
                    icon = links?.icon ?: "",
                    site = links?.site ?: "",
                    siteId = links?.siteId ?: 0,
                    url = links?.url ?: "",
                    type = links?.type?.toString() ?: "",
                    language = links?.language ?: ""
                )
            },
            isFavourite = media?.isFavourite,
            isFavouriteBlocked = media?.isFavouriteBlocked,
            mediaListEntry = com.example.myani.data.response.MediaListEntry(
                id = media?.mediaListEntry?.id,
                mediaId = media?.mediaListEntry?.mediaId,
                userId = media?.mediaListEntry?.userId,
                status = media?.mediaListEntry?.status,
                score = media?.mediaListEntry?.score,
                progress = media?.mediaListEntry?.progress,
                progressVolumes = media?.mediaListEntry?.progressVolumes,
                repeat = media?.mediaListEntry?.repeat,
                private = media?.mediaListEntry?.private,
                hiddenFromStatusLists = media?.mediaListEntry?.hiddenFromStatusLists,
                customLists = parseMultiplePairs(media?.mediaListEntry?.customLists),
                startedAt = com.example.myani.data.response.DateNullable(
                    day = media?.mediaListEntry?.startedAt?.day,
                    month = media?.mediaListEntry?.startedAt?.month,
                    year = media?.mediaListEntry?.startedAt?.year
                ),
                completedAt = com.example.myani.data.response.DateNullable(
                    day = media?.mediaListEntry?.completedAt?.day,
                    month = media?.mediaListEntry?.completedAt?.month,
                    year = media?.mediaListEntry?.completedAt?.year
                ),
                updatedAt = media?.mediaListEntry?.updatedAt,
                createdAt = media?.mediaListEntry?.createdAt,
                notes = media?.mediaListEntry?.notes,
            ),
            siteUrl = media?.siteUrl,
            recommendations = Recommendation(
                edges = media?.recommendations?.edges?.filterNotNull()?.map {
                    com.example.myani.data.response.MediaRecommendationEdge(
                        node = com.example.myani.data.response.MediaRecommendationNode(
                            id = it.node?.mediaRecommendation?.id ?: 0,
                            title = Title(
                                romaji = it.node?.mediaRecommendation?.title?.romaji,
                                english = it.node?.mediaRecommendation?.title?.english,
                                native = it.node?.mediaRecommendation?.title?.native,
                                userPreferred = it.node?.mediaRecommendation?.title?.userPreferred
                            ),
                            coverImage = CoverImage(
                                extraLarge = it.node?.mediaRecommendation?.coverImage?.extraLarge,
                                large = it.node?.mediaRecommendation?.coverImage?.large,
                                medium = it.node?.mediaRecommendation?.coverImage?.medium,
                                color = it.node?.mediaRecommendation?.coverImage?.color
                            ),
                            averageScore = it.node?.mediaRecommendation?.averageScore ?: 0,
                            format = it.node?.mediaRecommendation?.format?.toString() ?: "",
                            rating = it.node?.rating ?: 0,
                            meanScore = it.node?.mediaRecommendation?.meanScore ?: 0,
                            isAdult = it.node?.mediaRecommendation?.isAdult == true
                        )
                    )
                } ?: listOf()
            ),
            relatedMedia = RelatedMedia(
                edge = media?.relations?.edges?.filterNotNull()?.map {
                    com.example.myani.data.response.RelatedMediaEdge(
                        relationType = it.relationType?.rawValue,
                        node = com.example.myani.data.response.MediaNode(
                            id = it.node?.id ?: 0,
                            title = Title(
                                romaji = it.node?.title?.romaji ?: "",
                                english = it.node?.title?.english ?: "",
                                native = it.node?.title?.native ?: "",
                                userPreferred = it.node?.title?.userPreferred ?: ""
                            ),
                            coverImage = CoverImage(
                                extraLarge = it.node?.coverImage?.extraLarge ?: "",
                                large = it.node?.coverImage?.large ?: "",
                                medium = it.node?.coverImage?.medium ?: "",
                                color = it.node?.coverImage?.color ?: ""
                            ),
                            averageScore = it.node?.averageScore ?: 0,
                            format = it.node?.format?.toString() ?: "",
                            meanScore = it.node?.meanScore ?: 0,
                            isAdult = it.node?.isAdult == true
                        )
                    )
                } ?: listOf()
            ),
            chapters = media?.chapters,
            volumes = media?.volumes ?: 0,
            countryOfOrigin = media?.countryOfOrigin.toString(),
            trailer = Trailer(
                id = media?.trailer?.id ?: "",
                site = media?.trailer?.site ?: "",
                thumbnail = media?.trailer?.thumbnail ?: ""
            ),
            synonyms = media?.synonyms ?: listOf(),
            endDate = EndDate(
                day = media?.endDate?.day ?: 0,
                month = media?.endDate?.month ?: 0,
                year = media?.endDate?.year ?: 0
            ),
            meanScore = media?.meanScore ?: 0,
            staff = Staff2(
                edges = media?.staff?.edges?.filterNotNull()?.map {
                    com.example.myani.data.response.StaffEdge(
                        node = com.example.myani.data.response.StaffNode(
                            id = it.node?.id ?: 0,
                            name = it.node?.name?.userPreferred.toString(),
                            image = com.example.myani.data.response.CharacterImage(
                                large = it.node?.image?.large ?: "",
                                medium = it.node?.image?.medium ?: ""
                            ),
                            isFavourite = it.node?.isFavourite ?: false,
                            favourites = it.node?.favourites ?: 0,
                            languageV2 = it.node?.languageV2 ?: ""
                        ),
                        role = it.role ?: "",
                        id = it.id ?: 0
                    )
                } ?: listOf()
            ),
            streamingEpisodes = media?.streamingEpisodes?.map {
                com.example.myani.data.response.StreamingEpisode(
                    site = it?.site ?: "",
                    thumbnail = it?.thumbnail ?: "",
                    title = it?.title ?: "",
                    url = it?.url ?: ""
                )
            } ?: listOf()
        )
    }
}
