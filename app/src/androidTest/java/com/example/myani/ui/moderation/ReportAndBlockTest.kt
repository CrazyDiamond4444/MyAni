package com.example.myani.ui.moderation

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.test.platform.app.InstrumentationRegistry
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.cache.normalized.api.MemoryCacheFactory
import com.apollographql.apollo.cache.normalized.normalizedCache
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.data.user.datastore.BlockedUser
import com.example.myani.data.user.datastore.BlockedUsersRepository
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.ui.activity.ActivityFeedScreen
import com.example.myani.ui.activity.ActivityFeedViewModel
import com.example.myani.ui.activity.ActivityScreen
import com.example.myani.ui.activity.ActivityViewModel
import com.example.myani.ui.media.review.MediaReviewViewModel
import com.example.myani.ui.media.review.ReviewsSection
import com.example.myani.ui.notification.NotificationScreenFetch
import com.example.myani.ui.notification.NotificationScreenViewModel
import com.example.myani.ui.reviews.ReviewView
import com.example.myani.ui.reviews.ReviewsViewModel
import com.example.myani.ui.thread.ThreadView
import com.example.myani.ui.thread.ThreadViewModel
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import okio.Buffer
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Reporting and blocking on every kind of post, against a fake AniList and with the app's own storage. */
class ReportAndBlockTest {
    @get:Rule val compose = createComposeRule()

    /** Vicious (7) and Faye (8) write everything; you are 9. */
    private object FakeAniList : HttpEngine {
        private fun user(id: Int) =
            """{"__typename":"User","id":$id,"name":"${mapOf(7 to "Vicious", 8 to "Faye", 9 to "Me")[id]}","avatar":null}"""

        private fun status(id: Int, by: Int, text: String) = """{"__typename":"TextActivity","id":$id,"replyCount":1,
            "likeCount":0,"isLiked":false,"isLocked":false,"createdAt":1000,"text":"$text","user":${user(by)}}"""

        private fun reply(id: Int, by: Int) = """{"__typename":"ActivityReply","id":$id,"text":"Reply","likeCount":0,
            "isLiked":false,"createdAt":1000,"user":${user(by)}}"""

        private fun comment(id: Int, by: Int, replies: String = "[]") = """{"__typename":"ThreadComment","id":$id,
            "comment":"Comment","likeCount":0,"isLiked":false,"createdAt":1000,"isLocked":false,"user":${user(by)},
            "childComments":$replies}"""

        private fun review(id: Int, by: Int) = """{"id":$id,"body":"Body","createdAt":1000,"updatedAt":1000,"rating":1,
            "ratingAmount":2,"media":null,"mediaId":1,"userId":$by,"score":80,"siteUrl":"https://anilist.co/review/$id",
            "summary":"Review $id","userRating":null,"user":${user(by)}}"""

        private const val PAGE = """"pageInfo":{"currentPage":1,"hasNextPage":false,"lastPage":1,"perPage":50,"total":3}"""

        override suspend fun execute(request: HttpRequest): HttpResponse {
            val body = JSONObject(Buffer().also { request.body!!.writeTo(it) }.readUtf8())
            val data = when (val name = body.getString("operationName")) {
                "ActivityFeed" -> """{"Page":{"pageInfo":{"hasNextPage":false},"activities":[
                    ${status(1, 7, "From Vicious")},${status(2, 8, "From Faye")},${status(3, 9, "From me")}]}}"""
                "ActivityDetail" -> {
                    val activity = JSONObject(status(2, 8, "From Faye"))
                    activity.put("replies", org.json.JSONArray("[${reply(50, 7)},${reply(51, 9)}]"))
                    """{"Activity":$activity}"""
                }
                "Thread" -> """{"Thread":{"id":4,"title":"A thread","body":"Body","createdAt":1000,"isLiked":false,
                    "likeCount":0,"isLocked":false,"user":${user(8)}}}"""
                "CommentTree" -> """{"Page":{"threadComments":[${comment(60, 7, "[${comment(61, 8)}]")},
                    ${comment(62, 7)}],$PAGE}}"""
                "Review" -> """{"Review":${review(5, 7)}}"""
                "MediaReviews" -> """{"Media":{"reviews":{"edges":[{"node":${review(5, 7)}},{"node":${review(6, 8)}}],$PAGE}}}"""
                "Notifications" -> """{"Viewer":{"unreadNotificationCount":0},"Page":{"notifications":[
                    ${follow(70, 7)},${follow(71, 8)}]}}"""
                else -> return HttpResponse.Builder(500).build().also { println("not faked: $name") }
            }
            return HttpResponse.Builder(200).body(Buffer().writeUtf8("""{"data":$data}""")).build()
        }

        private fun follow(id: Int, by: Int) = """{"__typename":"FollowingNotification","id":$id,"type":"FOLLOWING",
            "context":" started following you.","contexts":null,"createdAt":1000,"userId":$by,"user":${user(by)}}"""

        override fun close() = Unit
    }

    /** Catches what would open in the browser. */
    private class Browser : Instrumentation.ActivityMonitor() {
        val opened = CopyOnWriteArrayList<Intent>()
        override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult? {
            if (intent.action != Intent.ACTION_VIEW) return null
            opened += intent
            return Instrumentation.ActivityResult(Activity.RESULT_OK, null)
        }
    }

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val store = instrumentation.targetContext.dataStore
    private val people = BlockedUsersRepository(store)
    private val browser = Browser()
    private val client = ApolloClient.Builder().serverUrl("https://example.test").httpEngine(FakeAniList)
        .normalizedCache(MemoryCacheFactory(1_000_000)).build()
    private lateinit var before: Preferences

    @Before fun setUp() = runBlocking {
        before = store.data.first()
        people.blocked.first().forEach { people.unblock(it.id) }
        instrumentation.addMonitor(browser)
    }

    @After fun restore() {
        instrumentation.removeMonitor(browser)
        runBlocking { store.updateData { before } }
    }

    private fun blocked() = runBlocking { people.blocked.first() }

    private fun open(start: String) {
        val user = flowOf(User(
            id = "9", name = "Me", avatar = null, bannerImage = null, scoreFormat = null,
            displayAdultContent = "false", titleLanguage = null, profileColor = null, updatedAt = null,
            animeEpisodesWatched = null, mangaChaptersRead = null, isLoggedIn = true, token = null,
            lastSaved = null, animeCustomLists = null, mangaCustomLists = null
        ))
        compose.setContent {
            ProvideModeration(viewerId = 9) {
                val nav = rememberNavController()
                NavHost(nav, start) {
                    composable("activities") {
                        ActivityFeedScreen(nav, viewModel { ActivityFeedViewModel(client, user, createSavedStateHandle()) })
                    }
                    composable("activity/{activityId}", listOf(navArgument("activityId") {
                        type = NavType.IntType; defaultValue = 2
                    })) {
                        ActivityScreen(nav, client, viewModel { ActivityViewModel(client, user, createSavedStateHandle()) })
                    }
                    composable("thread") { ThreadView(4, viewModel { ThreadViewModel(client) }, nav, client) }
                    composable("review") { ReviewView(5, viewModel { ReviewsViewModel(client) }, client, nav) }
                    composable("reviews") {
                        ReviewsSection(viewModel { MediaReviewViewModel(client) }, 1, client, nav)
                    }
                    composable("notifications") {
                        NotificationScreenFetch(viewModel { NotificationScreenViewModel(client) }, nav)
                    }
                    composable("settings") { BlockedPeopleSetting() }
                    composable("profile2/{id}") { Text("Opened profile") }
                }
            }
        }
    }

    private fun shown(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun waitForText(text: String, count: Int? = null) = compose.waitUntil(5_000) {
        if (count == null) shown(text) > 0 else shown(text) == count
    }

    private fun menus(what: String) = compose.onAllNodesWithContentDescription("More about this $what")

    @Test fun blockingFromTheFeedHidesEverythingTheyPostedAndLasts() {
        open("activities")
        waitForText("From Vicious")
        menus("post").assertCountEquals(2) // Not on your own.
        menus("post").onFirst().performClick()
        compose.onNodeWithText("Block Vicious").performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("From Vicious").assertIsDisplayed()

        menus("post").onFirst().performClick()
        compose.onNodeWithText("Block Vicious").performClick()
        compose.onNodeWithText("Block").performClick()
        waitForText("From Vicious", 0)
        compose.onNodeWithText("From Faye").assertIsDisplayed()
        assertEquals(listOf(BlockedUser(7, "Vicious")), blocked())
        assertTrue("nothing opens unless asked", browser.opened.isEmpty())
    }

    @Test fun reportingOpensThePostInTheBrowserAndCanBlockToo() {
        open("activities")
        waitForText("From Vicious")
        menus("post").onFirst().performClick()
        compose.onNodeWithText("Report").performClick()
        compose.onNodeWithText("Report this post?").assertIsDisplayed()
        compose.onNodeWithText("Also block Vicious").performClick()
        compose.onNodeWithText("Continue on AniList").performClick()
        waitForText("From Vicious", 0)
        val intent = browser.opened.single()
        assertEquals("https://anilist.co/activity/1", intent.dataString)
        // Without this the link could come straight back to MyAni.
        assertNotNull(intent.selector)
    }

    @Test fun blockingCanAlsoOpenTheirAniListProfile() {
        open("activities")
        waitForText("From Vicious")
        menus("post").onFirst().performClick()
        compose.onNodeWithText("Block Vicious").performClick()
        compose.onNodeWithText("Open their AniList profile").performClick()
        compose.onNodeWithText("Block").performClick()
        waitForText("From Vicious", 0)
        assertEquals("https://anilist.co/user/7", browser.opened.single().dataString)
    }

    @Test fun repliesOfBlockedPeopleAreHidden() {
        open("activity/{activityId}")
        waitForText("Vicious")
        menus("reply").assertCountEquals(1)
        menus("reply").onFirst().performClick()
        compose.onNodeWithText("Block Vicious").performClick()
        compose.onNodeWithText("Block").performClick()
        waitForText("Vicious", 0)
        compose.onNodeWithText("Me").assertIsDisplayed()
    }

    @Test fun aBlockedPersonsPostOpensAsANotice() {
        runBlocking { people.block(BlockedUser(8, "Faye")) }
        open("activity/{activityId}")
        waitForText("You blocked Faye")
        menus("post").assertCountEquals(0)
        compose.onNodeWithText("Unblock").performClick()
        waitForText("You blocked Faye", 0)
        menus("post").assertCountEquals(1)
        assertTrue(blocked().isEmpty())
    }

    @Test fun threadCommentsAreReportedAndHidden() {
        open("thread")
        waitForText("Vicious", 2)
        menus("comment").onLast().performClick()
        compose.onNodeWithText("Report").performClick()
        compose.onNodeWithText("Continue on AniList").performClick()
        compose.waitUntil(5_000) { browser.opened.size == 1 }
        assertEquals("https://anilist.co/forum/thread/4/comment/62", browser.opened.single().dataString)

        menus("comment").onFirst().performClick()
        compose.onNodeWithText("Block Vicious").performClick()
        compose.onNodeWithText("Block").performClick()
        // The one Faye replied to keeps its place, the other goes.
        waitForText("Comment by someone you blocked", 1)
        compose.onAllNodesWithText("Vicious").assertCountEquals(0)
        compose.onAllNodesWithText("Faye").assertCountEquals(2)
    }

    @Test fun reviewsAreHiddenInTheListAndOnTheirPage() {
        open("reviews")
        waitForText("Review 5")
        menus("review").onFirst().performClick()
        compose.onNodeWithText("Block Vicious").performClick()
        compose.onNodeWithText("Block").performClick()
        waitForText("Review 5", 0)
        compose.onNodeWithText("Review 6").assertIsDisplayed()
    }

    @Test fun aBlockedPersonsReviewOpensAsANotice() {
        runBlocking { people.block(BlockedUser(7, "Vicious")) }
        open("review")
        waitForText("You blocked Vicious")
        compose.onAllNodesWithText("Full review").assertCountEquals(0)
    }

    @Test fun notificationsFromBlockedPeopleAreHidden() {
        open("notifications")
        waitForText("New Follower")
        val both = shown("New Follower")
        runBlocking { people.block(BlockedUser(7, "Vicious")) }
        waitForText("New Follower", both / 2)
    }

    @Test fun settingsListsBlockedPeopleAndUnblocks() {
        runBlocking {
            people.block(BlockedUser(7, "Vicious"))
            people.block(BlockedUser(8, "Faye"))
        }
        open("settings")
        waitForText("2 people")
        compose.onNodeWithText("Blocked people").performClick()
        compose.onNodeWithText("Vicious").assertIsDisplayed()
        compose.onAllNodesWithText("Unblock").onLast().performClick()
        waitForText("Vicious", 0)
        assertEquals(listOf(BlockedUser(8, "Faye")), blocked())
    }
}
