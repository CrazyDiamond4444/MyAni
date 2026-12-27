package com.example.myani.utils

import androidx.compose.ui.unit.dp
import com.example.myani.BuildConfig


const val CLIENT_ID = "20221"
const val REDIRECT_URI = "myani"


const val ANILIST_URL = "https://anilist.co"

const val ANILIST_API_URL = "$ANILIST_URL/api/v2"

const val ANILIST_AUTH_URL = "$ANILIST_API_URL/oauth/authorize"

const val MYANI_AUTH_URL =
    "${ANILIST_AUTH_URL}?client_id=${BuildConfig.CLIENT_ID}&response_type=token"

val mediaCoverImageHeight = 210.dp
val mediaCoverImageWidth = 145.dp

val statusList = listOf("CURRENT", "PLANNING", "COMPLETED", "DROPPED", "PAUSED", "REPEATING")

val listSortOptions = listOf("Last Updated", "Score", "Media Title")

const val ANILIST_ANIME_URL = "$ANILIST_URL/anime/"
const val ANILIST_MANGA_URL = "$ANILIST_URL/manga/"
const val ANILIST_THREAD_URL = "$ANILIST_URL/forum/thread/"
const val ANILIST_ACTIVITY_URL = "$ANILIST_URL/activity/"
const val ANILIST_REVIEW_URL = "$ANILIST_URL/review/"

const val UNKNOWN_CHAR = "─"