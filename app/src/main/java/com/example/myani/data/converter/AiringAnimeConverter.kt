package com.example.myani.data.converter

import com.example.AiringOnMyListQuery
import com.example.HomeQueriesQuery
import com.example.myani.data.response.MediaListStatus


fun HomeQueriesQuery.Airing.convert(): Page<AiringSchedule> {
    return Page(
        pageInfo = PageInfo(
            total = this.pageInfo?.total ?: 0,
            currentPage = this.pageInfo?.currentPage ?: 0,
            lastPage = this.pageInfo?.lastPage ?: 0,
            hasNextPage = this.pageInfo?.hasNextPage ?: false,
            perPage = this.pageInfo?.perPage
        ),
        airingSchedules = this.airingSchedules?.filterNotNull()?.map {
            AiringSchedule(
                media = Media(
                    id = it.media?.id ?: 0,
                    title = Title(
                        romaji = it.media?.title?.romaji ?: "",
                        english = it.media?.title?.english ?: "",
                        native = it.media?.title?.native ?: "",
                        userPreferred = it.media?.title?.userPreferred ?: ""
                    ),
                    bannerImage = it.media?.bannerImage ?: "",
                    coverImage = CoverImage(
                        extraLarge = it.media?.coverImage?.extraLarge ?: "",
                        large = it.media?.coverImage?.large ?: "",
                        medium = it.media?.coverImage?.medium ?: "",
                        color = it.media?.coverImage?.color
                    ),
                    averageScore = it.media?.averageScore ?: 0,
                    isAdult = it.media?.isAdult ?: false,
                    genres = it.media?.genres ?: listOf(),
                    episodes = it.media?.episodes ?: 0,
                    nextAiringEpisode = NextAiringEpisode(
                        airingAt = it.media?.nextAiringEpisode?.airingAt ?: 0,
                        episode = it.media?.nextAiringEpisode?.episode ?: 0,
                        timeUntilAiring = it.media?.nextAiringEpisode?.timeUntilAiring ?: 0
                    ),
                    isFavourite = it.media?.isFavourite ?: false,
                    isFavouriteBlocked = it.media?.isFavouriteBlocked ?: false,
                    mediaListEntry = MediaListEntry(
                        hiddenFromStatusLists = it.media?.mediaListEntry?.hiddenFromStatusLists ?: false,
                        customLists = it.media?.mediaListEntry?.customLists ?: 0,
                        id = it.media?.mediaListEntry?.id ?: 0,
                        mediaId = it.media?.mediaListEntry?.mediaId ?: 0,
                        private = it.media?.mediaListEntry?.private ?: false,
                        progress = it.media?.mediaListEntry?.progress ?: 0,
                        progressVolumes = it.media?.mediaListEntry?.progressVolumes ?: 0,
                        repeat = it.media?.mediaListEntry?.repeat ?: 0,
                        score = it.media?.mediaListEntry?.score ?: 0.0,
                        status = it.media?.mediaListEntry?.status.toString(),
                        startedAt = StartedAt(
                            day = it.media?.mediaListEntry?.startedAt?.day ?: 0,
                            month = it.media?.mediaListEntry?.startedAt?.month ?: 0,
                            year = it.media?.mediaListEntry?.startedAt?.year
                        ),
                        completedAt = CompletedAt(
                            day = it.media?.mediaListEntry?.completedAt?.day ?: 0,
                            month = it.media?.mediaListEntry?.completedAt?.month ?: 0,
                            year = it.media?.mediaListEntry?.completedAt?.year
                        ),
                        updatedAt = it.media?.mediaListEntry?.updatedAt ?: 0,
                        createdAt = it.media?.mediaListEntry?.createdAt ?: 0,
                        userId = it.media?.mediaListEntry?.userId ?: 0
                    ),
                    status = MediaListStatus(
                        it.media?.status.toString()
                    ).toString(),
                    meanScore = it.media?.meanScore ?: 0

                ),
                episode = it.episode,
                timeUntilAiring = it.timeUntilAiring,
                airingAt = it.airingAt
            )

        } ?: listOf(),
        size = this.airingSchedules?.size ?: 0
    )
}

/**
 * Turns the viewer's on-list releasing anime into "Airing Soon" entries, one per show,
 * using each show's next episode. Shows without a scheduled episode are dropped.
 */
fun AiringOnMyListQuery.Data.toAiringSchedules(): List<AiringSchedule> =
    Page?.media?.filterNotNull()?.mapNotNull { m ->
        val next = m.nextAiringEpisode ?: return@mapNotNull null
        AiringSchedule(
            media = Media(
                id = m.id,
                title = Title(
                    romaji = m.title?.romaji ?: "",
                    english = m.title?.english ?: "",
                    native = m.title?.native ?: "",
                    userPreferred = m.title?.userPreferred ?: ""
                ),
                bannerImage = m.bannerImage ?: "",
                coverImage = CoverImage(
                    extraLarge = m.coverImage?.extraLarge ?: "",
                    large = m.coverImage?.large ?: "",
                    medium = m.coverImage?.medium ?: "",
                    color = m.coverImage?.color
                ),
                averageScore = m.averageScore ?: 0,
                isAdult = m.isAdult ?: false,
                genres = m.genres ?: listOf(),
                episodes = m.episodes ?: 0,
                nextAiringEpisode = NextAiringEpisode(
                    airingAt = next.airingAt,
                    episode = next.episode,
                    timeUntilAiring = next.timeUntilAiring
                ),
                isFavourite = m.isFavourite,
                isFavouriteBlocked = m.isFavouriteBlocked,
                mediaListEntry = MediaListEntry(
                    hiddenFromStatusLists = m.mediaListEntry?.hiddenFromStatusLists ?: false,
                    customLists = m.mediaListEntry?.customLists ?: 0,
                    id = m.mediaListEntry?.id ?: 0,
                    mediaId = m.mediaListEntry?.mediaId ?: 0,
                    private = m.mediaListEntry?.private ?: false,
                    progress = m.mediaListEntry?.progress ?: 0,
                    progressVolumes = m.mediaListEntry?.progressVolumes ?: 0,
                    repeat = m.mediaListEntry?.repeat ?: 0,
                    score = m.mediaListEntry?.score ?: 0.0,
                    status = m.mediaListEntry?.status.toString(),
                    startedAt = StartedAt(
                        day = m.mediaListEntry?.startedAt?.day ?: 0,
                        month = m.mediaListEntry?.startedAt?.month ?: 0,
                        year = m.mediaListEntry?.startedAt?.year
                    ),
                    completedAt = CompletedAt(
                        day = m.mediaListEntry?.completedAt?.day ?: 0,
                        month = m.mediaListEntry?.completedAt?.month ?: 0,
                        year = m.mediaListEntry?.completedAt?.year
                    ),
                    updatedAt = m.mediaListEntry?.updatedAt ?: 0,
                    createdAt = m.mediaListEntry?.createdAt ?: 0,
                    userId = m.mediaListEntry?.userId ?: 0
                ),
                status = MediaListStatus(m.status.toString()).toString(),
                meanScore = m.meanScore ?: 0
            ),
            episode = next.episode,
            timeUntilAiring = next.timeUntilAiring,
            airingAt = next.airingAt
        )
    } ?: emptyList()

data class Page<T>(
    val pageInfo: PageInfo,
    val airingSchedules: List<AiringSchedule>, override val size: Int
) : List<AiringSchedule> {
    override fun contains(element: AiringSchedule): Boolean {
        return airingSchedules.contains(element)
    }

    override fun containsAll(elements: Collection<AiringSchedule>): Boolean {
        return airingSchedules.containsAll(elements)
    }

    override fun get(index: Int): AiringSchedule {
        return airingSchedules[index]
    }

    override fun isEmpty(): Boolean {
        return airingSchedules.isEmpty()
    }

    override fun iterator(): Iterator<AiringSchedule> {
        return airingSchedules.iterator()
    }

    override fun listIterator(): ListIterator<AiringSchedule> {
        return airingSchedules.listIterator()
    }

    override fun listIterator(index: Int): ListIterator<AiringSchedule> {
        return airingSchedules.listIterator(index)
    }

    override fun subList(fromIndex: Int, toIndex: Int): List<AiringSchedule> {
        return airingSchedules.subList(fromIndex, toIndex)
    }

    override fun lastIndexOf(element: AiringSchedule): Int {
        return airingSchedules.lastIndexOf(element)
    }

    override fun indexOf(element: AiringSchedule): Int {
        return airingSchedules.indexOf(element)
    }

}

data class PageInfo(
    val total: Int?,
    val currentPage: Int?,
    val lastPage: Int?,
    val hasNextPage: Boolean?,
    val perPage: Int?
)

data class AiringSchedule(
    val media: Media,
    val episode: Int?,
    val timeUntilAiring: Int?,
    val airingAt: Int?
)

data class Media(
    val bannerImage: String?,
    val genres: List<String?>?,
    val episodes: Int?,
    val averageScore: Int?,
    val coverImage: CoverImage?,
    val title: Title?,
    val id: Int?,
    val isAdult: Boolean?,
    val nextAiringEpisode: NextAiringEpisode?,
    val isFavourite: Boolean?,
    val mediaListEntry: MediaListEntry?,
    val isFavouriteBlocked: Boolean?,
    val status: String?,
    val meanScore: Int?
)

data class CoverImage(
    val color: String?,
    val large: String?,
    val medium: String?,
    val extraLarge: String?
)

data class Title(
    val english: String?,
    val native: String?,
    val romaji: String?,
    val userPreferred: String?
)

data class NextAiringEpisode(
    val airingAt: Int?,
    val episode: Int?,
    val timeUntilAiring: Int?
)

data class MediaListEntry(
    val id: Int?,
    val userId: Int?,
    val mediaId: Int?,
    val status: String?,
    val score: Double?,
    val progress: Int?,
    val progressVolumes: Int?,
    val repeat: Int?,
    val private: Boolean?,
    val hiddenFromStatusLists: Boolean?,
    val customLists: Any,
    val startedAt: StartedAt?,
    val completedAt: CompletedAt?,
    val updatedAt: Int?,
    val createdAt: Int?
)

data class StartedAt(
    val day: Int?,
    val month: Int?,
    val year: Int?
)

data class CompletedAt(
    val day: Int?,
    val month: Int?,
    val year: Int?
)


//My greatest shame
/*
fun AiringAnimeQuery.Data.convert() : AiringPage<AiringSchedule<Media>>  {

    return AiringPage(
        pageInfo = PageInfo(
            total = Page?.pageInfo?.total ?: 0,
            currentPage = Page?.pageInfo?.currentPage ?: 0,
            lastPage = Page?.pageInfo?.lastPage ?: 0,
            hasNextPage = Page?.pageInfo?.hasNextPage ?: false,
            perPage = Page?.pageInfo?.perPage ?: 0
        ),



        airingSchedules = Page?.airingSchedules?.filterNotNull()?.map {
            AiringSchedule<Media>(
                timeUntilAiring = it.timeUntilAiring,
                airingAt = it.airingAt,
                episode = it.episode,
                media = Page.airingSchedules.filterNotNull().map {
                    Media(
                        id = it.media?.id ?: 0,
                        Title(
                            romaji = it.media?.title?.romaji ?: "",
                            english = it.media?.title?.english ?: "",
                            native = it.media?.title?.native ?: "",
                            userPreferred = it.media?.title?.userPreferred ?: ""
                        ),
                        CoverImage(
                            extraLarge = it.media?.coverImage?.extraLarge ?: "",
                            large = it.media?.coverImage?.large ?: "",
                            medium = it.media?.coverImage?.medium ?: "",
                            color = it.media?.coverImage?.color ?: ""
                        ),
                        averageScore = it.media?.averageScore ?: 0,
                        isAdult = it.media?.isAdult ?: false,
                        genres = it.media?.genres ?: listOf(),
                        episodes = it.media?.episodes ?: 0,
                        bannerImage = it.media?.bannerImage ?: "",
                        nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                            airingAt = it.media?.nextAiringEpisode?.airingAt ?: 0,
                            episode = it.media?.nextAiringEpisode?.episode ?: 0,
                            timeUntilAiring = it.media?.nextAiringEpisode?.timeUntilAiring ?: 0
                        ),
                        isFavourite = it.media?.isFavourite ?: false,
                        isFavouriteBlocked = it.media?.isFavouriteBlocked ?: false,
                        mediaListEntry = com.example.myani.data.response.MediaListEntry(
                            id = it.media?.mediaListEntry?.id ?: 0,
                            userId = it.media?.mediaListEntry?.userId ?: 0,
                            mediaId = it.media?.mediaListEntry?.mediaId ?: 0,
                            status = com.example.myani.data.response.MediaListStatus(
                                it.media?.mediaListEntry?.status.toString()
                            ),
                            score = it.media?.mediaListEntry?.score ?: 0.0,
                            progress = it.media?.mediaListEntry?.progress ?: 0,
                            progressVolumes = it.media?.mediaListEntry?.progressVolumes ?: 0,
                            repeat = it.media?.mediaListEntry?.repeat ?: 0,
                            private = it.media?.mediaListEntry?.private ?: false,
                            hiddenFromStatusLists = it.media?.mediaListEntry?.hiddenFromStatusLists ?: false,
                            customLists = (it.media?.mediaListEntry?.customLists ?: listOf<Any>()) as List<String>,
                            startedAt = com.example.myani.data.response.Date(
                                it.media?.mediaListEntry?.startedAt?.day ?: 0,
                                it.media?.mediaListEntry?.startedAt?.month ?: 0,
                                it.media?.mediaListEntry?.startedAt?.year ?: 0
                            ),
                            completedAt = com.example.myani.data.response.Date(
                                it.media?.mediaListEntry?.completedAt?.day ?: 0,
                                it.media?.mediaListEntry?.completedAt?.month ?: 0,
                                it.media?.mediaListEntry?.completedAt?.year ?: 0
                            ),
                            updatedAt = it.media?.mediaListEntry?.updatedAt ?: 0,
                            createdAt = it.media?.mediaListEntry?.createdAt ?: 0

                        ),
                        status = it.media?.status?.toString() ?: "",
                    )
                },
                size = Page.airingSchedules.size

            )


        },
        size = Page?.airingSchedules?.size ?: 0

    )
}

 */