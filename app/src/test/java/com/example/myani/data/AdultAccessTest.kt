package com.example.myani.data

import com.example.myani.data.response.Entry
import com.example.myani.data.response.Lists
import com.example.myani.data.response.Media
import com.example.myani.data.response.MediaList
import com.example.myani.data.user.datastore.AdultAccess
import com.example.myani.data.user.datastore.adultAccess
import com.example.myani.data.user.datastore.isAdult
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdultAccessTest {
    @Test fun everyConditionIsNeeded() {
        assertEquals(AdultAccess.LOGGED_OUT, adultAccess(loggedIn = false, onAniList = true, ageChecked = true))
        assertEquals(AdultAccess.OFF_ON_ANILIST, adultAccess(loggedIn = true, onAniList = false, ageChecked = true))
        assertEquals(AdultAccess.AGE_UNKNOWN, adultAccess(loggedIn = true, onAniList = true, ageChecked = null))
        assertEquals(AdultAccess.TOO_YOUNG, adultAccess(loggedIn = true, onAniList = true, ageChecked = false))
        assertEquals(AdultAccess.ALLOWED, adultAccess(loggedIn = true, onAniList = true, ageChecked = true))
    }

    @Test fun eighteenStartsOnTheBirthday() {
        val birth = LocalDate.of(2008, 3, 10)
        assertFalse(isAdult(birth, LocalDate.of(2026, 3, 9)))
        assertTrue(isAdult(birth, LocalDate.of(2026, 3, 10)))
        assertFalse(isAdult(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 10)))
    }

    @Test fun listsLoseTheirAdultTitlesAndEmptyLists() {
        fun entry(id: Int, adult: Boolean) =
            Entry(score = null, status = null, media = Media(id = id, isAdult = adult), progress = 0, repeat = null)
        val list = MediaList(listOf(
            Lists(listOf(entry(1, false), entry(2, true)), "Watching", "CURRENT"),
            Lists(listOf(entry(3, true)), "Hidden", "CURRENT")
        ))
        assertEquals(listOf("Watching" to listOf(1)),
            list.withoutAdult().lists.map { it.name to it.entries.map { entry -> entry.media.id } })
    }
}
