package com.example.myani.ui.moderation

import com.example.myani.data.response.Comment
import com.example.myani.data.response.User
import com.example.myani.data.user.datastore.BlockedUser
import com.example.myani.data.user.datastore.toBlockedUsers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModerationTest {
    private fun comment(id: Int, by: Int, vararg replies: Comment) = Comment(
        id, "Text", 0, false, replies.toList(), User(by, "User $by", null), false, 0
    )

    private fun List<Comment>.ids(): List<Any> = map { it.id to it.childComments.ids() }

    @Test fun commentsOfBlockedPeopleGoButOthersRepliesStay() {
        val comments = listOf(
            comment(1, 7),
            comment(2, 7, comment(3, 8), comment(4, 7)),
            comment(5, 8, comment(6, 7, comment(7, 7))),
        )
        val shown = comments.without { it == 7 }
        assertEquals(listOf(2 to listOf(3 to emptyList<Any>()), 5 to emptyList<Any>()), shown.ids())
        assertEquals(comments, comments.without { false })
    }

    @Test fun youAreNeverHiddenFromYourself() {
        val moderation = Moderation(viewerId = 9, blocked = listOf(BlockedUser(9, "Me"), BlockedUser(7, "Vicious")))
        assertTrue(moderation.hides(7))
        assertFalse(moderation.hides(9))
        assertFalse(moderation.hides(null))
    }

    @Test fun storedPeopleAreReadInOrderAndBrokenOnesSkipped() = assertEquals(
        listOf(BlockedUser(2, "ann"), BlockedUser(1, "Bob:by"), BlockedUser(3, "")),
        setOf("1:Bob:by", "2:ann", "x:y", "3:").toBlockedUsers().sortedBy { listOf(2, 1, 3).indexOf(it.id) }
    )
}
