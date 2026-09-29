package com.example.myani.navigation

import android.net.Uri

/** Maps anilist.co web URLs to in-app navigation routes. */
object AniListUrlRouter {

    /** Returns an in-app route for [uri], or null if the link has no in-app screen. */
    fun routeFor(uri: Uri): String? {
        val host = uri.host?.removePrefix("www.")
        if (host != "anilist.co") return null

        val segments = uri.pathSegments
        val type = segments.getOrNull(0) ?: return null
        val id = segments.getOrNull(1)?.toIntOrNull()

        return when (type) {
            "anime", "manga" -> id?.let { "animeDetails/$it" }
            "character" -> id?.let { "character/$it" }
            "staff" -> id?.let { "staff/$it" }
            "studio" -> id?.let { "studio/$it" }
            "thread" -> id?.let { "thread/$it" }
            "user" -> id?.let { "profile2/$it" }
            else -> null
        }
    }
}
