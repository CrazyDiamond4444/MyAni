package com.example.myani.ui.activity

import com.example.myani.ui.items.postedOn
import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityItemTest {
    @Test
    fun listUpdatesReadAsASentence() {
        assertEquals("Watched episode 1 - 10 of", listAction("watched episode", "1 - 10"))
        assertEquals("Completed", listAction("completed", null))
        assertEquals("Plans to watch", listAction("plans to watch", ""))
        assertEquals("Updated", listAction(null, null))
    }

    @Test
    fun recentTimesAreRelativeAndOldOnesAreDates() {
        val now = 1_798_068_402L
        fun ago(seconds: Long) = activityTime((now - seconds).toInt(), now)
        assertEquals("Just now", ago(59))
        assertEquals("Just now", ago(-30)) // The phone's clock may be behind.
        assertEquals("1 min ago", ago(60))
        assertEquals("59 min ago", ago(3_599))
        assertEquals("1 h ago", ago(3_600))
        assertEquals("23 h ago", ago(86_399))
        assertEquals("6 d ago", ago(7 * 86_400 - 1))
        assertEquals(postedOn((now - 7 * 86_400).toInt()), ago(7 * 86_400))
    }
}
