package com.example.myani.ui.lists

import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.Entry
import com.example.myani.data.response.Lists
import com.example.myani.data.response.Media
import com.example.myani.data.response.MediaList
import com.example.myani.data.response.Title
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListRowsTest {
    private fun entry(
        id: Int, title: String, english: String? = null, score: Double = 0.0, updated: Int = 0, created: Int = 0,
        started: DateNullable? = null, finished: DateNullable? = null
    ) = Entry(
        score, "CURRENT", Media(id = id, title = Title(null, english, null, title)), progress = 0, repeat = 0,
        updatedAt = updated, createdAt = created, startedAt = started, completedAt = finished
    )

    private val bebop = entry(
        1, "Cowboy Bebop", score = 9.0, updated = 10, created = 3,
        started = DateNullable(5, 3, 2020), finished = DateNullable(null, null, 2021)
    )
    private val akira = entry(2, "akira", score = 7.0, updated = 30, created = 1, started = DateNullable(null, 3, 2020))
    private val trigun = entry(3, "Trigun", score = 9.0, updated = 20, created = 2, finished = DateNullable(1, 1, 2021))
    private val kimi = entry(4, "Kimi no Na wa.", english = "Your Name.")
    private val lists = MediaList(listOf(
        Lists(listOf(bebop, akira, trigun), "Watching", "CURRENT"),
        Lists(listOf(kimi, bebop), "Favourites", "null")
    ))

    private fun ids(sort: ListSort) = lists.rows(0, "", sort).map { it.entry.media.id }

    @Test fun sorts() {
        assertEquals(listOf(2, 3, 1), ids(ListSort.UPDATED))
        assertEquals("ignores case", listOf(2, 1, 3), ids(ListSort.TITLE))
        assertEquals("last updated first between equal scores", listOf(3, 1, 2), ids(ListSort.SCORE))
        assertEquals(listOf(1, 3, 2), ids(ListSort.ADDED))
        assertEquals("a date without a day comes before one with; no date is last", listOf(1, 2, 3), ids(ListSort.STARTED))
        assertEquals(listOf(3, 1, 2), ids(ListSort.FINISHED))
    }

    @Test fun everyRowKnowsItsPlaceInTheLoadedLists() {
        for (sort in ListSort.entries) for (query in listOf("", "a", "i")) {
            for (row in lists.rows(1, query, sort)) {
                assertEquals(lists.lists[row.list].entries[row.position], row.entry)
            }
        }
    }

    @Test fun searchCoversEveryListAndEveryTitle() {
        assertEquals(listOf(4), lists.rows(0, " your name ", ListSort.UPDATED).map { it.entry.media.id })
        assertEquals("in two lists, found once", listOf(0 to 0),
            lists.rows(1, "BEBOP", ListSort.TITLE).map { it.list to it.position })
        assertTrue(lists.rows(0, "zzz", ListSort.UPDATED).isEmpty())
    }

    @Test fun aListThatIsGoneHasNoRows() {
        assertTrue(lists.rows(5, "", ListSort.UPDATED).isEmpty())
        assertTrue(MediaList(emptyList()).rows(0, "a", ListSort.TITLE).isEmpty())
    }
}
