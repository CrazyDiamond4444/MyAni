package com.example.myani.data.notification

import com.example.NotificationsQuery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNotificationTest {

    private val mediaKinds = setOf(
        AppNotificationKind.AIRING,
        AppNotificationKind.RELATED_MEDIA_ADDITION,
        AppNotificationKind.MEDIA_DATA_CHANGE,
        AppNotificationKind.MEDIA_MERGE,
    )
    private val threadKinds = setOf(
        AppNotificationKind.THREAD_COMMENT_MENTION,
        AppNotificationKind.THREAD_COMMENT_REPLY,
        AppNotificationKind.THREAD_SUBSCRIBED,
        AppNotificationKind.THREAD_COMMENT_LIKE,
        AppNotificationKind.THREAD_LIKE,
    )

    @Test
    fun samplesCoverEveryKindWithUniqueIds() {
        val samples = sampleNotifications(viewerId = 42, viewerName = "Tester")
        assertEquals(AppNotificationKind.entries.toSet(), samples.map { it.kind }.toSet())
        assertEquals(samples.size, samples.map { it.id }.toSet().size)
    }

    @Test
    fun everyKindOpensAnAllowedRoute() {
        sampleNotifications(42, "Tester").forEach {
            val content = it.toContent()
            assertTrue("${it.kind} -> ${content.route}", NotificationRoutes.isAllowed(content.route))
            assertTrue("${it.kind} has text", content.title.isNotBlank() && content.text.isNotBlank())
        }
    }

    @Test
    fun mediaNotificationsOpenTheAnimeOrMangaPage() {
        sampleNotifications(42, "Tester").filter { it.kind in mediaKinds }.forEach {
            assertEquals(it.kind.name, "animeDetails/${it.mediaId}", it.toContent().route)
        }
    }

    @Test
    fun threadNotificationsOpenTheThread() {
        sampleNotifications(42, "Tester").filter { it.kind in threadKinds }.forEach {
            assertEquals(it.kind.name, "thread/${it.threadId}", it.toContent().route)
        }
    }

    @Test
    fun activityNotificationsOpenTheActivity() {
        val samples = sampleNotifications(42, "Tester").filter { it.kind.name.startsWith("ACTIVITY_") }
        assertEquals(6, samples.size)
        samples.forEach { assertEquals(it.kind.name, "activity/${it.activityId}", it.toContent().route) }
    }

    @Test
    fun followOpensProfileAndDeletionOpensNotificationsList() {
        val samples = sampleNotifications(42, "Tester").associateBy { it.kind }
        assertEquals("profile2/42", samples.getValue(AppNotificationKind.FOLLOWING).toContent().route)
        assertEquals(
            NotificationRoutes.NOTIFICATIONS, samples.getValue(AppNotificationKind.MEDIA_DELETION).toContent().route
        )
    }

    @Test
    fun missingIdsFallBackToNotificationsList() {
        val airing = AppNotification(id = 1, kind = AppNotificationKind.AIRING, createdAt = 0, episode = 3)
        assertEquals(NotificationRoutes.NOTIFICATIONS, airing.toContent().route)
        assertTrue(airing.toContent().text.contains("Episode 3"))
        val like = AppNotification(id = 2, kind = AppNotificationKind.ACTIVITY_LIKE, createdAt = 0)
        assertEquals(NotificationRoutes.NOTIFICATIONS, like.toContent().route)
    }

    @Test
    fun textIncludesNamesTitlesAndReasons() {
        val s = sampleNotifications(42, "Tester").associateBy { it.kind }
        assertEquals("Episode 26 of Cowboy Bebop just aired.", s.getValue(AppNotificationKind.AIRING).toContent().text)
        assertTrue(s.getValue(AppNotificationKind.FOLLOWING).toContent().text.startsWith("Tester"))
        assertTrue(s.getValue(AppNotificationKind.THREAD_LIKE).toContent().text.contains("New User Intro Thread"))
        assertTrue(s.getValue(AppNotificationKind.MEDIA_MERGE).toContent().text.contains("Reason: Duplicate entry"))
    }

    @Test
    fun routeAllowListRejectsAnythingElse() {
        assertTrue(NotificationRoutes.isAllowed("animeDetails/1"))
        assertTrue(NotificationRoutes.isAllowed("notifications"))
        assertFalse(NotificationRoutes.isAllowed(null))
        assertFalse(NotificationRoutes.isAllowed("settings"))
        assertFalse(NotificationRoutes.isAllowed("login"))
        assertFalse(NotificationRoutes.isAllowed("animeDetails/abc"))
        assertFalse(NotificationRoutes.isAllowed("thread/1/../settings"))
    }

    // --- Mapping from the real Apollo response types ---

    @Test
    fun mapsAiringNotificationFromApollo() {
        val n = notification(
            "AiringNotification",
            airing = NotificationsQuery.OnAiringNotification(
                id = 7, contexts = null, animeId = 1, episode = 5,
                media = NotificationsQuery.Media(
                    title = NotificationsQuery.Title(userPreferred = "Cowboy Bebop"),
                    coverImage = NotificationsQuery.CoverImage(medium = "cover.png", large = null)
                ),
                type = null, createdAt = 1_700_000_000
            )
        ).toAppNotification()

        assertNotNull(n)
        assertEquals(AppNotificationKind.AIRING, n!!.kind)
        assertEquals(1_700_000_000L, n.createdAt)
        assertEquals("animeDetails/1", n.toContent().route)
        assertEquals("cover.png", n.imageUrl)
        assertEquals("Episode 5 of Cowboy Bebop just aired.", n.toContent().text)
    }

    @Test
    fun mapsThreadReplyFromApollo() {
        val n = notification(
            "ThreadCommentReplyNotification",
            threadReply = NotificationsQuery.OnThreadCommentReplyNotification(
                id = 8, context = null, commentId = 99,
                thread = NotificationsQuery.Thread1(id = 1234, title = "Episode 5 discussion"),
                userId = 55, user = NotificationsQuery.User8(name = "Spike", avatar = null),
                type = null, createdAt = 1
            )
        ).toAppNotification()!!

        assertEquals(AppNotificationKind.THREAD_COMMENT_REPLY, n.kind)
        assertEquals("thread/1234", n.toContent().route)
        assertEquals("Spike replied to your comment in \"Episode 5 discussion\".", n.toContent().text)
    }

    @Test
    fun mapsActivityReplyFromApollo() {
        val n = notification(
            "ActivityReplyNotification",
            activityReply = NotificationsQuery.OnActivityReplyNotification(
                id = 10, context = null, activityId = 777, userId = 55,
                user = NotificationsQuery.User3(name = "Ed", avatar = null), type = null, createdAt = 1
            )
        ).toAppNotification()!!

        assertEquals("activity/777", n.toContent().route)
    }

    @Test
    fun mapsFollowingFromApollo() {
        val n = notification(
            "FollowingNotification",
            following = NotificationsQuery.OnFollowingNotification(
                id = 9, context = null, userId = 55,
                user = NotificationsQuery.User(name = "Faye", avatar = NotificationsQuery.Avatar(medium = "a.png")),
                type = null, createdAt = 1
            )
        ).toAppNotification()!!

        assertEquals("profile2/55", n.toContent().route)
        assertEquals("a.png", n.imageUrl)
    }

    @Test
    fun unknownTypeIsSkipped() {
        assertEquals(null, notification("SomeFutureNotification").toAppNotification())
    }

    private fun notification(
        typename: String,
        airing: NotificationsQuery.OnAiringNotification? = null,
        following: NotificationsQuery.OnFollowingNotification? = null,
        threadReply: NotificationsQuery.OnThreadCommentReplyNotification? = null,
        activityReply: NotificationsQuery.OnActivityReplyNotification? = null,
    ) = NotificationsQuery.Notification(
        __typename = typename,
        onAiringNotification = airing,
        onFollowingNotification = following,
        onActivityMessageNotification = null,
        onActivityMentionNotification = null,
        onActivityReplyNotification = activityReply,
        onActivityReplySubscribedNotification = null,
        onActivityLikeNotification = null,
        onActivityReplyLikeNotification = null,
        onThreadCommentMentionNotification = null,
        onThreadCommentReplyNotification = threadReply,
        onThreadCommentSubscribedNotification = null,
        onThreadCommentLikeNotification = null,
        onThreadLikeNotification = null,
        onRelatedMediaAdditionNotification = null,
        onMediaDataChangeNotification = null,
        onMediaMergeNotification = null,
        onMediaDeletionNotification = null,
    )
}
