package com.example.myani.navigation

import android.net.Uri
import java.net.URI

/** Converts supported AniList web URLs into routes used by the Compose NavHost. */
object AniListUrlRouter {
    fun routeFor(uri: Uri?): String? = uri?.toString()?.let(::routeFor)

    fun routeFor(url: String): String? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        if (uri.scheme != "https" || uri.host != "anilist.co") return null

        // AniList's own thread links are /forum/thread/{id}.
        val segments = uri.path.orEmpty().removePrefix("/forum").split('/').filter(String::isNotEmpty)
        if (segments.size < 2) return null

        val id = segments[1].toIntOrNull()?.takeIf { it > 0 } ?: return null
        return when (segments[0].lowercase()) {
            "anime", "manga" -> "animeDetails/$id"
            "character" -> "character/$id"
            "staff" -> "staff/$id"
            "studio" -> "studio/$id"
            "thread" -> "thread/$id"
            "activity" -> "activity/$id"
            else -> null
        }
    }
}
