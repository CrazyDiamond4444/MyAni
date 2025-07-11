package com.example.myani.data.response

data class Media(
    val id: Int? = 0,
    val title: Title? = Title("","","",""),
    val coverImage: CoverImage? = CoverImage("","","",""),
    val averageScore: Int? = 0,
    val isAdult: Boolean = false,
    val genres: List<String?> = listOf<String>(),
    val episodes: Int? = 0,
    val volumes: Int? = 0,
    val bannerImage: String? = "",
    val nextAiringEpisode: NextAiringEpisode? = NextAiringEpisode(0,0,0),
    val isFavourite: Boolean = false,
    val isFavouriteBlocked: Boolean = false,
    val mediaListEntry: MediaListEntry? = null,
    val status: String? = "",
    val format: String = "",
    val meanScore: Int? = 0,
    val favorites: Int? = 0,
)

