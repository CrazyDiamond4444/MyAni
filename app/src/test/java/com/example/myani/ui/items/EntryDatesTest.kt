package com.example.myani.ui.items

import com.apollographql.apollo.api.Optional
import com.example.myani.data.response.DateNullable
import com.example.type.FuzzyDateInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EntryDatesTest {
    private val none = DateNullable(null, null, null)
    private val date = DateNullable(24, 12, 2026)

    private fun sent(year: Int?, month: Int?, day: Int?) =
        Optional.present(FuzzyDateInput(year = Optional.present(year), month = Optional.present(month), day = Optional.present(day)))

    @Test fun aDateThatWasNeverSetIsLeftToAniList() {
        assertEquals(Optional.absent(), dateToSave(none, none))
        assertEquals(Optional.absent(), dateToSave(null, null))
    }

    @Test fun setAndClearedDatesAreSent() {
        assertEquals(sent(2026, 12, 24), dateToSave(date, none))
        assertEquals(sent(2026, 12, 24), dateToSave(date, date))
        assertEquals(sent(null, null, null), dateToSave(none, date))
    }

    @Test fun labelsForPartialAndImpossibleDates() {
        assertNull(none.label())
        assertNull(null.label())
        assertEquals("2024", DateNullable(null, null, 2024).label())
        assertEquals("2024-2-31", DateNullable(31, 2, 2024).label())
    }
}
