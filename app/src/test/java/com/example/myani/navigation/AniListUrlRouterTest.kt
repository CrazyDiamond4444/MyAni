package com.example.myani.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AniListUrlRouterTest {
    @Test
    fun routesSupportedAniListUrls() {
        assertEquals("animeDetails/16498", route("https://anilist.co/anime/16498/Attack-on-Titan"))
        assertEquals("animeDetails/30013", route("https://anilist.co/manga/30013/One-Piece"))
        assertEquals("character/40882", route("https://anilist.co/character/40882/Mikasa-Ackerman"))
        assertEquals("staff/95075", route("https://anilist.co/staff/95075/Hiroshi-Kamiya"))
        assertEquals("studio/11", route("https://anilist.co/studio/11/MADHOUSE"))
        assertEquals("studio/11", route("https://anilist.co/studio/11?tab=anime"))
        assertEquals("thread/12345", route("https://anilist.co/thread/12345"))
        assertEquals("activity/6", route("https://anilist.co/activity/6"))
        assertEquals("thread/12345", route("https://anilist.co/forum/thread/12345"))
        assertEquals("thread/12345", route("https://anilist.co/forum/thread/12345/comment/678"))
    }

    @Test
    fun rejectsUnsupportedOrMalformedUrls() {
        assertNull(route("https://example.com/anime/16498"))
        assertNull(route("http://anilist.co/anime/16498"))
        assertNull(route("https://anilist.co/anime/not-an-id"))
        assertNull(route("https://anilist.co/user/someone"))
        assertNull(route("https://anilist.co/studio/0"))
        assertNull(route("https://anilist.co/forum/recent"))
        assertNull(route("https://anilist.co/studio/not-an-id"))
    }

    private fun route(value: String) = AniListUrlRouter.routeFor(value)
}
