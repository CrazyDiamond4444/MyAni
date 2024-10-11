package com.example.myani.utils


const val CLIENT_ID = "20418"
const val REDIRECT_URI = "myani://oauth2redirect"


const val ANILIST_URL = "https://anilist.co"

const val ANILIST_API_URL = "$ANILIST_URL/api/v2"

const val ANILIST_AUTH_URL = "$ANILIST_API_URL/oauth/authorize"

const val MYANI_AUTH_URL =
    "${ANILIST_AUTH_URL}?client_id=${CLIENT_ID}&response_type=token"