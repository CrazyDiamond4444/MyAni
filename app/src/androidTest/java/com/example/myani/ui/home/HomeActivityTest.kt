package com.example.myani.ui.home

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.test.platform.app.InstrumentationRegistry
import coil.ImageLoader
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.UserSettingsRepositoryImpl
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.ui.activity.ActivityFeedViewModel
import com.example.myani.ui.activity.HOME_ACTIVITY
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flowOf
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Other people's activity at the bottom of Home, against a fake AniList. */
class HomeActivityTest {
    @get:Rule val compose = createComposeRule()

    private class FakeAniList : HttpEngine {
        val feeds = CopyOnWriteArrayList<JSONObject>()
        val homeLoads = CopyOnWriteArrayList<String>()
        /** Otherwise the shelves above the activity stay on their placeholders. */
        @Volatile var homeFails = false
        @Volatile var lastPage = 1
        @Volatile var word = "Post"

        private fun status(id: Int, userId: Int, name: String, text: String) = """{"__typename":"TextActivity","id":$id,
            "replyCount":0,"likeCount":0,"isLiked":false,"isLocked":false,"createdAt":1000,"text":"$text",
            "user":{"__typename":"User","id":$userId,"name":"$name","avatar":null}}"""

        override suspend fun execute(request: HttpRequest): HttpResponse {
            val body = JSONObject(Buffer().also { request.body!!.writeTo(it) }.readUtf8())
            val name = body.getString("operationName")
            if (name != "ActivityFeed") {
                homeLoads += name
                if (homeFails) return HttpResponse.Builder(500).build()
                awaitCancellation()
            }
            val variables = body.getJSONObject("variables")
            feeds += variables
            val page = variables.getInt("page")
            val first = (page - 1) * 10 + 1
            val activities = listOf(status(1000 + page, 9, "Me", "My own post")) +
                (first..first + 9).map { status(it, 5, "Spike", "$word $it") }
            return HttpResponse.Builder(200).body(Buffer().writeUtf8(
                """{"data":{"Page":{"pageInfo":{"hasNextPage":${page < lastPage}},"activities":$activities}}}"""
            )).build()
        }

        override fun close() = Unit
    }

    private val aniList = FakeAniList()
    private val client = ApolloClient.Builder().serverUrl("https://example.test").httpEngine(aniList).build()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun open(loggedIn: Boolean = true) {
        val user = User(
            id = "9".takeIf { loggedIn }, name = "Me", avatar = null, bannerImage = null, scoreFormat = null,
            displayAdultContent = "false", titleLanguage = null, profileColor = null, updatedAt = null,
            animeEpisodesWatched = null, mangaChaptersRead = null, isLoggedIn = loggedIn, token = null,
            lastSaved = null, animeCustomLists = null, mangaCustomLists = null
        )
        val settings = UserSettingsRepositoryImpl(context.dataStore)
        compose.setContent {
            val nav = rememberNavController()
            NavHost(nav, "home") {
                composable("home", listOf(navArgument(HOME_ACTIVITY) {
                    type = NavType.BoolType; defaultValue = true
                })) {
                    HomeView(
                        nav, ImageLoader(context), user, client,
                        viewModel { HomeViewModel(client, flowOf(user), settings) },
                        viewModel { ActivityFeedViewModel(client, flowOf(user), createSavedStateHandle()) }
                    )
                }
                composable("activities") { Text("Opened the feed") }
                listOf("activity/{id}", "profile2/{id}").forEach { route ->
                    composable(route) { Text("Opened $route ${it.arguments?.getString("id")}") }
                }
            }
        }
    }

    private fun waitForText(text: String) =
        compose.waitUntil(5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun page() = compose.onAllNodes(hasScrollToKeyAction()).onFirst()

    private fun settle() {
        Thread.sleep(500)
        compose.waitForIdle()
    }

    private fun scrollToActivity() {
        page().performScrollToKey("activity")
        waitForText("Post 1")
    }

    @Test fun loadsOnlyWhenScrolledToAndKeepsLoading() {
        aniList.lastPage = 2
        open()
        settle()
        assertTrue("nothing asked while it is out of view", aniList.feeds.isEmpty())
        scrollToActivity()
        settle()
        assertEquals(1, aniList.feeds.size)
        assertTrue(aniList.feeds.single().getBoolean("isFollowing"))
        page().performScrollToNode(hasText("Post 10"))
        compose.waitUntil(5_000) { aniList.feeds.size == 2 }
        compose.waitForIdle()
        page().performScrollToNode(hasText("Post 20"))
        compose.onNodeWithText("Post 20").performClick()
        waitForText("Opened activity/{id} 20")
    }

    @Test fun yourOwnActivityIsLeftOut() {
        open()
        scrollToActivity()
        compose.onAllNodesWithText("My own post").assertCountEquals(0)
    }

    @Test fun globalIsOneTapAway() {
        open()
        scrollToActivity()
        page().performScrollToKey("activity")
        compose.onNodeWithText("Global").performClick()
        compose.waitUntil(5_000) { aniList.feeds.size == 2 }
        assertFalse(aniList.feeds.last().has("isFollowing"))
        waitForText("Post 1")
        compose.onNodeWithText("Following").performClick()
        waitForText("Post 1")
        assertEquals("both stay loaded", 2, aniList.feeds.size)
    }

    @Test fun loggedOutHasNoActivity() {
        aniList.homeFails = true // Leaves Home short enough for the activity to be in view.
        open(loggedIn = false)
        waitForText("Sign in")
        settle()
        compose.onAllNodesWithText("Activity").assertCountEquals(0)
        compose.onAllNodesWithContentDescription("Activity").assertCountEquals(0)
        assertTrue(aniList.feeds.isEmpty())
    }

    @Test fun aButtonGoesBackToTheTop() {
        open()
        settle()
        compose.onAllNodesWithContentDescription("Back to top").assertCountEquals(0)
        scrollToActivity()
        page().performScrollToNode(hasText("Post 10"))
        compose.onNodeWithContentDescription("Back to top").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Notifications").assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Activity").assertCountEquals(0)
        compose.onAllNodesWithContentDescription("Back to top").assertCountEquals(0)
    }

    @Test fun peopleAndTheWholeFeedOpen() {
        open()
        scrollToActivity()
        compose.onAllNodesWithText("Spike").onFirst().performClick()
        waitForText("Opened profile2/{id} 5")
        androidx.test.espresso.Espresso.pressBack()
        waitForText("Activity")
        page().performScrollToKey("activity")
        // The shelves above have the same button.
        compose.onAllNodesWithText("See all").onLast().performClick()
        waitForText("Opened the feed")
    }

    @Test fun pullingDownReloadsHomeAndTheActivity() {
        aniList.homeFails = true
        open()
        waitForText("Post 1")
        val loads = aniList.homeLoads.size
        aniList.word = "Newer"
        page().performTouchInput { swipeDown() }
        waitForText("Newer 1")
        compose.waitUntil(5_000) { aniList.homeLoads.size > loads }
        settle()
        compose.onNodeWithText("Newer 1").assertIsDisplayed()
        assertEquals(2, aniList.feeds.size)
    }
}
