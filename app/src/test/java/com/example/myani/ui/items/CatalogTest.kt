package com.example.myani.ui.items

import com.example.myani.data.response.Date
import com.example.myani.data.response.Title
import java.time.LocalDateTime
import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    @Test
    fun datesOmitMissingFields() {
        assertEquals("2 Jan 1995", Date(2, 1, 1995).profileDate())
        assertEquals("2 Jan", Date(2, 1, 0).profileDate())
        assertEquals("1995", Date(0, 0, 1995).profileDate())
        assertNull(Date(0, 0, 0).profileDate())
    }

    @Test
    fun captionsHandlePartialData() {
        assertEquals("Title", Title("Title", "Other", null, "null").displayTitle())
        assertEquals("Native", Title(null, "", "Native", null).displayTitle())
        assertEquals("TV short", "TV_SHORT".formatLabel())
        assertEquals("ONA", "ONA".formatLabel())
        assertNull("Unknown".usable())
        assertNull("  ".usable())
    }

    @Test
    fun episodeTimeShowsLocalDayAndLeadingZeroes() {
        val time = LocalDateTime.of(2026, 3, 1, 6, 9)
        assertEquals("01/03", airingDay(time))
        assertEquals("06:09", airingClock(time))
    }
}
