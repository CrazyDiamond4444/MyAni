package com.example.myani.ui.activity

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.data.user.datastore.User
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.flow.flowOf
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** The feed and the activity page, linked as in the app, against a fake AniList. */
class ActivityScreensTest {
    @get:Rule val compose = createComposeRule()

    private class FakeAniList : HttpEngine {
        val feeds = CopyOnWriteArrayList<JSONObject>()
        val replies = CopyOnWriteArrayList<JSONObject>()
        val posts = CopyOnWriteArrayList<String>()
        val deleted = CopyOnWriteArrayList<String>()
        @Volatile var failDeletes = false
        @Volatile var failPosts = false
        @Volatile var failLikes = false
        @Volatile var failFeed = false
        @Volatile var locked = false
        @Volatile var missing = false
        @Volatile var pages: (Int) -> List<String> = { listOf(status(1, "Hello there"), listUpdate(2, "Bebop")) }
        @Volatile var lastPage = 1

        fun user(name: String) =
            """{"__typename":"User","id":${if (name == "Faye") 6 else 5},"name":"$name","avatar":null}"""

        private fun common(id: Int) = """"id":$id,"replyCount":1,"likeCount":3,"isLiked":false,"isLocked":$locked,
            "createdAt":1000,"user":${user("Spike")}"""

        fun status(id: Int, text: String) = """{"__typename":"TextActivity",${common(id)},"text":"$text"}"""

        fun listUpdate(id: Int, title: String, adult: Boolean = false) =
            """{"__typename":"ListActivity",${common(id)},"status":"watched episode","progress":"5","media":{"id":1,
                "isAdult":$adult,"coverImage":null,
                "title":{"romaji":"$title","english":null,"native":null,"userPreferred":"$title"}}}"""

        private fun reply(id: Int, text: String) = """{"__typename":"ActivityReply","id":$id,"text":"$text","likeCount":0,
            "isLiked":false,"createdAt":1000,"user":${user("Faye")}}"""

        override suspend fun execute(request: HttpRequest): HttpResponse {
            val body = JSONObject(Buffer().also { request.body!!.writeTo(it) }.readUtf8())
            val variables = body.getJSONObject("variables")
            val data = when (body.getString("operationName")) {
                "ActivityFeed" -> {
                    feeds += variables
                    if (failFeed) return HttpResponse.Builder(500).build()
                    val page = variables.getInt("page")
                    """{"Page":{"pageInfo":{"hasNextPage":${page < lastPage}},"activities":${pages(page)}}}"""
                }
                "ActivityDetail" -> {
                    if (missing) return HttpResponse.Builder(404).build()
                    val activity = JSONObject(status(variables.getInt("id"), "Hello there"))
                    activity.put("replies", org.json.JSONArray("[${reply(50, "First reply")}]"))
                    """{"Activity":$activity}"""
                }
                "SaveActivityReply" -> {
                    replies += variables
                    """{"SaveActivityReply":${reply(51, variables.getString("text"))}}"""
                }
                "SaveTextActivity" -> {
                    if (failPosts) return HttpResponse.Builder(500).build()
                    posts += variables.getString("text")
                    """{"SaveTextActivity":${status(900, variables.getString("text"))}}"""
                }
                "DeleteActivity", "DeleteActivityReply" -> {
                    if (failDeletes) return HttpResponse.Builder(500).build()
                    val name = body.getString("operationName")
                    deleted += "$name ${variables.getInt("id")}"
                    """{"$name":{"deleted":true}}"""
                }
                "ToggleLike" -> {
                    if (failLikes) return HttpResponse.Builder(500).build()
                    """{"ToggleLike":[{"id":9}]}"""
                }
                else -> error("unexpected $body")
            }
            return HttpResponse.Builder(200).body(Buffer().writeUtf8("""{"data":$data}""")).build()
        }

        override fun close() = Unit
    }

    private val aniList = FakeAniList()
    private val client = ApolloClient.Builder().serverUrl("https://example.test").httpEngine(aniList).build()

    private fun user(loggedIn: Boolean, adult: Boolean, id: String) = User(
        id = id, name = "Me", avatar = null, bannerImage = null, scoreFormat = null,
        displayAdultContent = adult.toString(), titleLanguage = null, profileColor = null, updatedAt = null,
        animeEpisodesWatched = null, mangaChaptersRead = null, isLoggedIn = loggedIn, token = null,
        lastSaved = null, animeCustomLists = null, mangaCustomLists = null
    )

    private fun open(
        start: String = "activities", loggedIn: Boolean = true, adult: Boolean = false, id: String = "9"
    ) {
        val user = flowOf(user(loggedIn, adult, id))
        compose.setContent {
            val nav = rememberNavController()
            NavHost(nav, start) {
                composable("activities") {
                    ActivityFeedScreen(nav, viewModel { ActivityFeedViewModel(client, user, createSavedStateHandle()) })
                }
                composable("activity/{activityId}", listOf(navArgument("activityId") {
                    type = NavType.IntType; defaultValue = 1
                })) {
                    ActivityScreen(nav, client, viewModel { ActivityViewModel(client, user, createSavedStateHandle()) })
                }
            }
        }
    }

    /** Post and reply bodies are Android views that Compose tests can't read, so those wait for the author. */
    private fun waitForText(text: String) =
        compose.waitUntil(5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun likes(description: String) = compose.onAllNodesWithContentDescription(description, useUnmergedTree = true)

    @Test fun loggedInStartsWithFollowingAndLoadsGlobalOnce() {
        open()
        waitForText("Hello there")
        compose.onNodeWithText("Watched episode 5 of Bebop").assertIsDisplayed()
        compose.onNodeWithText("Global").performClick()
        compose.waitUntil(5_000) { aniList.feeds.size == 2 }
        waitForText("Hello there")
        compose.onNodeWithText("Following").performClick()
        waitForText("Hello there")
        assertEquals("both tabs stay loaded", 2, aniList.feeds.size)
        val (following, global) = aniList.feeds
        assertTrue(following.getBoolean("isFollowing"))
        assertFalse(following.has("hasRepliesOrTypeText"))
        assertFalse(global.has("isFollowing"))
        assertTrue(global.getBoolean("hasRepliesOrTypeText"))
    }

    @Test fun loggedOutShowsOnlyTheGlobalFeed() {
        open(loggedIn = false)
        waitForText("Hello there")
        compose.onAllNodesWithText("Following").assertCountEquals(0)
        assertFalse(aniList.feeds.single().has("isFollowing"))
    }

    @Test fun adultTitlesFollowTheAccountSetting() {
        aniList.pages = { listOf(aniList.status(1, "Hello there"), aniList.listUpdate(2, "Adult show", adult = true)) }
        open()
        waitForText("Hello there")
        compose.onAllNodesWithText("Adult show", substring = true).assertCountEquals(0)
    }

    @Test fun adultTitlesShowWhenTheAccountAllowsThem() {
        aniList.pages = { listOf(aniList.listUpdate(2, "Adult show", adult = true)) }
        open(adult = true)
        waitForText("Watched episode 5 of Adult show")
    }

    @Test fun pagesLoadOnlyWhenTheEndIsNear() {
        aniList.lastPage = 3
        // The last item of a page comes back on the next one, as when new activities arrive in between.
        aniList.pages = { page -> (0..20).map { aniList.status((page - 1) * 20 + it + 1, "Post ${(page - 1) * 20 + it + 1}") } }
        open()
        waitForText("Post 1")
        Thread.sleep(500)
        compose.waitForIdle()
        assertEquals("nothing more until scrolling", 1, aniList.feeds.size)
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Post 21"))
        compose.waitUntil(5_000) { aniList.feeds.size == 2 }
        Thread.sleep(500)
        compose.waitForIdle()
        assertEquals("one page at a time", 2, aniList.feeds.size)
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Post 41"))
        compose.waitUntil(5_000) { aniList.feeds.size == 3 }
        compose.waitForIdle()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Post 61"))
        assertEquals(listOf(1, 2, 3), aniList.feeds.map { it.getInt("page") })
    }

    @Test fun pagesOfHiddenTitlesDoNotKeepLoading() {
        aniList.lastPage = 9
        aniList.pages = { listOf(aniList.listUpdate(it, "Adult show", adult = true)) }
        open()
        waitForText("Load more")
        Thread.sleep(500)
        compose.waitForIdle()
        assertEquals(1, aniList.feeds.size)
        compose.onNodeWithText("Load more").performClick()
        compose.waitUntil(5_000) { aniList.feeds.size == 2 }
    }

    @Test fun failedFeedCanBeRetried() {
        aniList.failFeed = true
        open()
        waitForText("Retry")
        aniList.failFeed = false
        compose.onNodeWithText("Retry").performClick()
        waitForText("Hello there")
    }

    @Test fun likesAndRepliesOnThePageShowInTheFeed() {
        open()
        waitForText("Hello there")
        compose.onNodeWithText("Hello there").performClick()
        waitForText("Faye")
        likes("Like").onFirst().performClick()
        compose.waitUntil(5_000) { likes("Unlike").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("4").assertIsDisplayed()

        compose.onNode(hasSetTextAction()).performTextInput("  My reply ")
        compose.onNodeWithContentDescription("Send").performClick()
        compose.waitUntil(5_000) { aniList.replies.size == 1 }
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Faye").fetchSemanticsNodes().size == 2 }
        assertEquals("My reply", aniList.replies.single().getString("text"))
        assertEquals(1, aniList.replies.single().getInt("activityId"))

        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Watched episode 5 of Bebop")
        compose.waitForIdle()
        likes("Unlike").assertCountEquals(1)
        compose.onNodeWithText("4").assertIsDisplayed()
        compose.onNodeWithText("2").assertIsDisplayed()
        assertEquals("no reload needed", 1, aniList.feeds.size)
    }

    @Test fun failedLikeIsTakenBack() {
        aniList.failLikes = true
        open()
        waitForText("Hello there")
        likes("Like").onFirst().performClick()
        compose.waitUntil(5_000) { likes("Unlike").fetchSemanticsNodes().isEmpty() }
        likes("Like").assertCountEquals(2)
        compose.onAllNodesWithText("3").assertCountEquals(2)
    }

    @Test fun lockedAndLoggedOutActivitiesHaveNoReplyField() {
        aniList.locked = true
        open("activity/{activityId}")
        waitForText("Faye")
        compose.onNodeWithText("Locked").assertIsDisplayed()
        compose.onAllNodesWithText("Write a reply…").assertCountEquals(0)
    }

    @Test fun loggedOutHasNoReplyField() {
        open("activity/{activityId}", loggedIn = false)
        waitForText("Faye")
        compose.onAllNodesWithText("Write a reply…").assertCountEquals(0)
    }

    @Test fun deletedActivitySaysSo() {
        aniList.missing = true
        open("activity/{activityId}")
        waitForText("This activity was deleted, or you can’t see it.")
    }

    private fun write(text: String) {
        compose.onNodeWithContentDescription("Write a status").performClick()
        compose.onNode(hasSetTextAction()).performTextInput(text)
        compose.onNodeWithText("Post").performClick()
    }

    @Test fun aPostedStatusShowsOnTopOfTheScrolledFeed() {
        aniList.pages = { (1..20).map { id -> aniList.status(id, "Item $id") } }
        open()
        waitForText("Item 1")
        compose.onNodeWithText("Global").performClick()
        waitForText("Item 1")
        compose.onNodeWithText("Following").performClick()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Item 15"))
        write("  My status ")
        waitForText("My status")
        compose.onNodeWithText("My status").assertIsDisplayed()
        compose.onAllNodesWithText("Write a status").assertCountEquals(0)
        assertEquals(listOf("My status"), aniList.posts.toList())
        compose.onNodeWithText("Global").performClick()
        waitForText("My status")
        assertEquals("no reload needed", 2, aniList.feeds.size)
        compose.onNodeWithContentDescription("Write a status").performClick()
        compose.onAllNodesWithText("My status").assertCountEquals(1) // The draft is gone.
    }

    @Test fun aStatusThatFailsStaysWrittenAndCanBeSentAgain() {
        aniList.failPosts = true
        open()
        waitForText("Hello there")
        write("Draft")
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Anyone on AniList can see this.").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithText("Cancel").performClick()
        compose.onAllNodesWithText("Draft").assertCountEquals(0)
        compose.onNodeWithContentDescription("Write a status").performClick()
        compose.onNodeWithText("Draft").assertIsDisplayed()
        aniList.failPosts = false
        compose.onNodeWithText("Post").performClick()
        compose.waitUntil(5_000) { aniList.posts.size == 1 }
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Cancel").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithText("Draft").assertIsDisplayed()
    }

    @Test fun refreshingShowsWhatIsNew() {
        aniList.pages = { (1..20).map { id -> aniList.status(id, "Item $id") } }
        open()
        waitForText("Item 1")
        aniList.pages = { (40 downTo 1).map { id -> aniList.status(id, "Item $id") } }
        compose.onNode(hasScrollToNodeAction()).performTouchInput { swipeDown() }
        compose.waitUntil(5_000) { aniList.feeds.size == 2 }
        waitForText("Item 40")
        compose.onNodeWithText("Item 40").assertIsDisplayed()
    }

    private fun writeButtons() = compose.onAllNodesWithContentDescription("Write a status")

    @Test fun loggedOutCannotPost() {
        open(loggedIn = false)
        waitForText("Hello there")
        writeButtons().assertCountEquals(0)
    }

    private fun openFirstActivity() {
        waitForText("Hello there")
        compose.onNodeWithText("Hello there").performClick()
        waitForText("Faye")
    }

    @Test fun deletingYourActivityAsksFirstAndRemovesItFromTheFeed() {
        open(id = "5")
        openFirstActivity()
        compose.onAllNodesWithText("Delete").assertCountEquals(0) // Not on someone else's reply.
        compose.onNodeWithContentDescription("Delete").performClick()
        compose.onNodeWithText("Delete this activity?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.waitForIdle()
        assertTrue(aniList.deleted.isEmpty())

        compose.onNodeWithContentDescription("Delete").performClick()
        compose.onNodeWithText("Delete").performClick()
        waitForText("Watched episode 5 of Bebop")
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Hello there").fetchSemanticsNodes().isEmpty() }
        assertEquals(listOf("DeleteActivity 1"), aniList.deleted.toList())
        assertEquals("no reload needed", 1, aniList.feeds.size)
    }

    @Test fun deletingYourReplyLowersTheCountInTheFeed() {
        open(id = "6")
        openFirstActivity()
        compose.onAllNodesWithContentDescription("Delete").assertCountEquals(0) // Not on someone else's activity.
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete this reply?").assertIsDisplayed()
        compose.onAllNodesWithText("Delete").let { it[it.fetchSemanticsNodes().lastIndex] }.performClick()
        waitForText("No replies yet.")
        assertEquals(listOf("DeleteActivityReply 50"), aniList.deleted.toList())
        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Watched episode 5 of Bebop")
        compose.onNodeWithText("0").assertIsDisplayed()
    }

    @Test fun failedDeleteKeepsTheActivity() {
        aniList.failDeletes = true
        open(id = "5")
        openFirstActivity()
        compose.onNodeWithContentDescription("Delete").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("It will be removed", substring = true).fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithText("Delete this activity?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Faye").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Hello there")
    }

    @Test fun othersAndLoggedOutCannotDelete() {
        open(loggedIn = false, id = "5")
        openFirstActivity()
        compose.onAllNodesWithContentDescription("Delete").assertCountEquals(0)
        compose.onAllNodesWithText("Delete").assertCountEquals(0)
    }

    @Test fun aButtonGoesBackToTheTopOfTheFeed() {
        aniList.pages = { (1..20).map { aniList.status(it, "Post $it") } }
        open()
        waitForText("Post 1")
        compose.onAllNodesWithContentDescription("Back to top").assertCountEquals(0)
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Post 20"))
        compose.onNodeWithContentDescription("Back to top").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Post 1").assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Back to top").assertCountEquals(0)
    }
}
