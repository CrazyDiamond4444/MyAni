package com.example.myani.ui.search

import com.apollographql.apollo.api.Optional
import com.example.type.CharacterSort
import com.example.type.MediaSort
import com.example.type.StaffSort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SearchQueryTest {
    @Test
    fun blankSearchBrowsesByFavouritesWithoutSendingAnEmptyTerm() {
        val characters = characterSearchQuery("  ", 1)
        assertSame(Optional.Absent, characters.search)
        assertEquals(Optional.present(listOf(CharacterSort.FAVOURITES_DESC)), characters.sort)

        val staff = staffSearchQuery("", 2)
        assertSame(Optional.Absent, staff.search)
        assertEquals(Optional.present(listOf(StaffSort.FAVOURITES_DESC)), staff.sort)
        assertEquals(Optional.present(2), staff.page)
    }

    @Test
    fun namesUseMatchOrder() {
        val characters = characterSearchQuery(" Luffy ", 3)
        assertEquals(Optional.present("Luffy"), characters.search)
        assertEquals(Optional.present(listOf(CharacterSort.SEARCH_MATCH)), characters.sort)
        assertEquals(Optional.present(3), characters.page)
        assertEquals(Optional.present(listOf(StaffSort.SEARCH_MATCH)), staffSearchQuery("Oda", 1).sort)
    }

    @Test
    fun mediaDefaultsToPopularOnlyWhileBrowsingAndKeepsAChosenSort() {
        assertEquals(MediaSort.POPULARITY_DESC, mediaSearchSort("Matching", ""))
        assertEquals(MediaSort.SEARCH_MATCH, mediaSearchSort("Matching", "naruto"))
        assertEquals(MediaSort.SCORE_DESC, mediaSearchSort("Score", ""))
    }
}
