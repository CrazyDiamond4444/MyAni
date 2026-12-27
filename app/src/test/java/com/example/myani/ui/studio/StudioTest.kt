package com.example.myani.ui.studio

import com.apollographql.apollo.api.Optional
import com.example.StudioDetailsQuery
import com.example.myani.ui.search.studioSearchQuery
import com.example.type.StudioSort
import org.junit.Assert.*
import org.junit.Test

class StudioTest {
    @Test
    fun blankSearchBrowsesByFavouritesWithoutSendingAnEmptyTerm() {
        val query = studioSearchQuery("  ", 1)
        assertSame(Optional.Absent, query.search)
        assertEquals(listOf(StudioSort.FAVOURITES_DESC), query.sort)
    }

    @Test
    fun studioNamesUseMatchOrderAndKeepTheRequestedPage() {
        val query = studioSearchQuery("  Kyoto Animation  ", 3)
        assertEquals(Optional.present("Kyoto Animation"), query.search)
        assertEquals(listOf(StudioSort.SEARCH_MATCH), query.sort)
        assertEquals(3, query.page)
    }

    @Test
    fun mergesPagesInOrderWithoutDuplicatesOrNullRows() {
        val first = StudioState(loading = true).withPage(page(true, node(3), null, node(4)))
        assertTrue(first.hasMore)
        val second = first.copy(failed = true).withPage(page(false, node(4), node(5)))
        assertEquals(listOf(3, 4, 5), second.works.map { it.id })
        assertEquals(2, second.page)
        assertFalse(second.loading)
        assertFalse(second.failed)
        assertFalse(second.hasMore)
    }

    @Test
    fun aFilteredPageDoesNotHideTheNextPageOrExposeRestrictedArtwork() {
        val state = StudioState().withPage(page(true, node(1, adult = true)))
        assertTrue(state.visibleWorks(showAdult = false).isEmpty())
        assertTrue(state.hasMore)
        val next = state.withPage(page(false, node(2)))
        assertEquals(listOf(2), next.visibleWorks(showAdult = false).map { it.id })
        assertEquals(listOf(1, 2), next.visibleWorks(showAdult = true).map { it.id })
    }

    private fun node(id: Int, adult: Boolean = false) = StudioDetailsQuery.Node(
        id = id, title = null, format = null, startDate = null, averageScore = null,
        bannerImage = "banner-$id", coverImage = null, isAdult = adult
    )

    private fun page(hasMore: Boolean, vararg nodes: StudioDetailsQuery.Node?) =
        StudioDetailsQuery.Studio(
            id = 42, name = "Test Studio", isAnimationStudio = true,
            isFavourite = false, favourites = null, siteUrl = null,
            media = StudioDetailsQuery.Media(StudioDetailsQuery.PageInfo(hasMore), nodes.toList())
        )
}
