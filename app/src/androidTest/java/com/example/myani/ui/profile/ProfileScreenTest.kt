package com.example.myani.ui.profile

import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.printToString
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
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.api.MemoryCacheFactory
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.apollographql.apollo.cache.normalized.normalizedCache
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.data.user.datastore.User
import com.example.myani.ui.activity.ActivityFeedViewModel
import com.example.myani.ui.activity.OWN_ACTIVITY
import com.example.myani.ui.moderation.LocalModeration
import com.example.myani.ui.moderation.Moderation
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.flow.flowOf
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.example.myani.data.user.datastore.BlockedUser

/** The profile page with the routes and arguments the app uses, against a fake AniList. */
class ProfileScreenTest {
    @get:Rule val compose = createComposeRule()

    private class FakeAniList : HttpEngine {
        val requests = CopyOnWriteArrayList<Pair<String, JSONObject>>()
        @Volatile var failing = setOf<String>()
        @Volatile var favorites = true
        @Volatile var lastActivityPage = 1
        @Volatile var adultShow = 0

        fun sent(name: String) = requests.filter { it.first == name }.map { it.second }

        private fun media(ids: IntRange, more: Boolean) = connection("MediaConnection", more, ids.map {
            """{"id":$it,"isAdult":${it == adultShow},"title":{"romaji":"Show $it","english":null,"native":null,"userPreferred":"Show $it"},"coverImage":null}"""
        })

        private fun connection(type: String, more: Boolean, nodes: List<String>) =
            """{"__typename":"$type","pageInfo":{"hasNextPage":$more},"nodes":${if (favorites) nodes else emptyList()}}"""

        private fun studios(vararg names: String) = connection("StudioConnection", false,
            names.mapIndexed { id, name -> """{"id":${id + 1},"name":"$name"}""" })

        private fun profile(id: Int) = """{"__typename":"User","id":$id,"name":"Spike","about":null,"siteUrl":null,
            "createdAt":1397079561,"bannerImage":null,"avatar":null,"options":{"profileColor":"blue"},
            "isFollower":true,"isFollowing":false,"unreadNotificationCount":7,
            "statistics":{"anime":{"count":196,"episodesWatched":1701},"manga":{"count":12,"chaptersRead":345}},
            "favourites":{"anime":${media(1..25, true)},"manga":${connection("MediaConnection", false, emptyList())},
            "characters":${connection("CharacterConnection", false, emptyList())},
            "staff":${connection("StaffConnection", false, emptyList())},"studios":${studios("TRIGGER", "Shaft")}}}"""

        private fun status(id: Int, text: String) = """{"__typename":"TextActivity","id":$id,"replyCount":1,"likeCount":3,
            "isLiked":false,"isLocked":false,"createdAt":1000,"text":"$text",
            "user":{"__typename":"User","id":5,"name":"Spike","avatar":null}}"""

        override suspend fun execute(request: HttpRequest): HttpResponse {
            val body = JSONObject(Buffer().also { request.body!!.writeTo(it) }.readUtf8())
            val variables = body.optJSONObject("variables") ?: JSONObject()
            val name = body.getString("operationName")
            requests += name to variables
            if (name in failing) return HttpResponse.Builder(500).build()
            val data = when (name) {
                "ViewerProfile" -> """{"Viewer":${profile(5)}}"""
                "UserProfile" -> """{"User":${profile(variables.getInt("userId"))}}"""
                "UserFavoritesPage" -> """{"User":{"favourites":{"anime":${media(25..40, false)}}}}"""
                "ActivityFeed" -> {
                    val page = variables.getInt("page")
                    val first = (page - 1) * 25 + 1
                    """{"Page":{"pageInfo":{"hasNextPage":${page < lastActivityPage}},
                        "activities":${(first..first + 24).map { status(it, "Post $it") }}}}"""
                }
                "SaveTextActivity" -> """{"SaveTextActivity":${status(900, variables.getString("text"))}}"""
                "ToggleFollow" -> """{"ToggleFollow":{"isFollowing":true}}"""
                "FollowerQuery" -> {
                    val page = variables.getInt("page")
                    val people = ((page - 1) * 50 + 1..page * 50).map { """{"id":$it,"name":"Fan $it","avatar":null}""" }
                    """{"Page":{"pageInfo":{"currentPage":$page,"hasNextPage":${page < 2},"lastPage":2,"perPage":50,"total":100},
                        "followers":$people}}"""
                }
                else -> error("unexpected $body")
            }
            return HttpResponse.Builder(200).body(Buffer().writeUtf8("""{"data":$data}""")).build()
        }

        override fun close() = Unit
    }

    private val aniList = FakeAniList()
    private val client = ApolloClient.Builder().serverUrl("https://example.test").httpEngine(aniList)
        .normalizedCache(MemoryCacheFactory(1_000_000)).fetchPolicy(FetchPolicy.NetworkOnly).build()

    private var moderation: Moderation by mutableStateOf(Moderation(
        viewerId = 9,
        onBlock = { person -> moderation = moderation.copy(blocked = listOf(person)) },
        onUnblock = { moderation = moderation.copy(blocked = emptyList()) }
    ))

    private fun open(start: String = "profile", loggedIn: Boolean = true, id: String = "5") {
        val user = flowOf(User(
            id = id, name = "Me", avatar = null, bannerImage = null, scoreFormat = null,
            displayAdultContent = "false", titleLanguage = null, profileColor = null, updatedAt = null,
            animeEpisodesWatched = null, mangaChaptersRead = null, isLoggedIn = loggedIn, token = null,
            lastSaved = null, animeCustomLists = null, mangaCustomLists = null
        ))
        compose.setContent {
            val nav = rememberNavController()
            CompositionLocalProvider(LocalModeration provides moderation) { NavHost(nav, start) {
                composable("profile", listOf(navArgument(OWN_ACTIVITY) {
                    type = NavType.BoolType; defaultValue = true
                })) {
                    ProfileScreen(nav, viewModel { ProfileViewModel(client, user, createSavedStateHandle()) },
                        viewModel { ActivityFeedViewModel(client, user, createSavedStateHandle()) })
                }
                composable("profile2/{userId}", listOf(navArgument("userId") {
                    type = NavType.IntType; defaultValue = 5
                })) {
                    ProfileScreen(nav, viewModel { ProfileViewModel(client, user, createSavedStateHandle()) },
                        viewModel { ActivityFeedViewModel(client, user, createSavedStateHandle()) })
                }
                listOf("anime_list/{id}/{color}", "manga_list/{id}/{color}", "studio/{id}", "settings", "notifications",
                    "activity/{id}").forEach { route ->
                    composable(route) { Text("Opened $route ${it.arguments?.getString("id")}") }
                }
            } }
        }
    }

    private fun waitForText(text: String) = try {
        compose.waitUntil(5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    } catch (e: ComposeTimeoutException) {
        throw AssertionError("No \"$text\" after ${aniList.requests.map { it.first }}\n" +
            compose.onAllNodes(isRoot()).printToString(maxDepth = 30), e)
    }

    /** The page itself; the favorites row scrolls too, but comes after it. */
    private fun page() = compose.onAllNodes(hasScrollToKeyAction()).onFirst()

    private fun settle() {
        Thread.sleep(500)
        compose.waitForIdle()
    }

    @Test fun activityLoadsOnThePageWhenScrolledTo() {
        aniList.lastActivityPage = 2
        open()
        waitForText("196")
        compose.onNodeWithText("1,701 episodes").assertIsDisplayed()
        compose.onNodeWithText("Joined Apr 2014").assertIsDisplayed()
        page().performScrollToNode(hasText("Activity"))
        page().performTouchInput { down(center); moveBy(androidx.compose.ui.geometry.Offset(0f, -600f)); up() }
        waitForText("Post 1")
        settle()
        assertEquals("one page until scrolling on", 1, aniList.sent("ActivityFeed").size)
        assertEquals(5, aniList.sent("ActivityFeed").single().getInt("userId"))
        page().performScrollToNode(hasText("Post 25"))
        compose.waitUntil(5_000) { aniList.sent("ActivityFeed").size == 2 }
        compose.waitForIdle()
        page().performScrollToNode(hasText("Post 50"))
        compose.onNodeWithText("Post 50").performClick()
        waitForText("Opened activity/{id} 50")
        assertEquals("the profile itself loads once", 1, aniList.sent("ViewerProfile").size)
    }

    @Test fun aStatusCanBeWrittenOnYourOwnProfile() {
        open()
        waitForText("196")
        page().performScrollToNode(hasText("Post 1"))
        page().performScrollToNode(hasContentDescription("Write a status"))
        compose.onNodeWithContentDescription("Write a status").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Mine")
        compose.onNodeWithText("Post").performClick()
        waitForText("Mine")
        assertEquals(1, aniList.sent("ActivityFeed").size)
    }

    @Test fun favoriteStudiosAreShownAndOpen() {
        open()
        waitForText("Studios")
        // Categories without anything in them aren't offered.
        compose.onAllNodesWithText("Characters").assertCountEquals(0)
        compose.onNodeWithText("Studios").performScrollTo().performClick()
        page().performScrollToNode(hasText("Shaft"))
        page().performScrollToNode(hasText("Post 20"))
        compose.onAllNodesWithText("TRIGGER").assertCountEquals(0)
        page().performScrollToNode(hasText("Studios"))
        compose.onNodeWithText("TRIGGER").assertIsDisplayed()
        compose.onNodeWithText("Shaft").performClick()
        waitForText("Opened studio/{id} 2")
    }

    @Test fun moreFavoritesLoadAtTheEndAndOnlyARetryFollowsAFailure() {
        aniList.failing = setOf("UserFavoritesPage")
        open()
        waitForText("Show 1")
        settle()
        assertTrue(aniList.sent("UserFavoritesPage").isEmpty())
        val row = compose.onAllNodes(hasScrollToKeyAction())[2]
        row.performScrollToNode(hasText("Show 25"))
        compose.waitUntil(5_000) { aniList.sent("UserFavoritesPage").size == 1 }
        settle()
        assertEquals("no automatic retries", 1, aniList.sent("UserFavoritesPage").size)
        aniList.failing = emptySet()
        row.performScrollToNode(hasText("Retry"))
        compose.onNodeWithText("Retry").performClick()
        compose.waitUntil(5_000) { aniList.sent("UserFavoritesPage").size == 2 }
        compose.waitForIdle()
        row.performScrollToNode(hasText("Show 40"))
        val asked = aniList.sent("UserFavoritesPage").last()
        assertEquals(2, asked.getInt("page"))
        assertTrue(asked.getBoolean("includeAnime") && !asked.getBoolean("includeStudios"))
        settle()
        assertEquals(2, aniList.sent("UserFavoritesPage").size)
    }

    @Test fun someoneElseCanBeFollowedAndHasNoPrivateButtons() {
        open("profile2/{userId}", id = "9")
        waitForText("196")
        compose.onNodeWithText("Joined Apr 2014  ·  Follows you").assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Settings").assertCountEquals(0)
        compose.onAllNodesWithContentDescription("Notifications").assertCountEquals(0)
        compose.onNodeWithText("Follow").performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Follow").fetchSemanticsNodes().isEmpty() }
        assertEquals(5, aniList.sent("ToggleFollow").single().getInt("userId"))
        page().performScrollToNode(hasText("Post 1"))
        compose.onAllNodesWithContentDescription("Write a status").assertCountEquals(0)
    }

    @Test fun aFailedFollowChangesNothing() {
        aniList.failing = setOf("ToggleFollow")
        open("profile2/{userId}", id = "9")
        waitForText("Follow")
        compose.onNodeWithText("Follow").performClick()
        compose.waitUntil(5_000) { aniList.sent("ToggleFollow").size == 1 }
        settle()
        compose.onNodeWithText("Follow").assertIsDisplayed()
    }

    @Test fun yourProfileOpenedFromElsewhereIsStillYours() {
        open("profile2/{userId}", id = "5")
        waitForText("196")
        compose.onAllNodesWithText("Follow").assertCountEquals(0)
        compose.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }

    @Test fun loggedOutCannotFollow() {
        open("profile2/{userId}", loggedIn = false)
        waitForText("196")
        compose.onAllNodesWithText("Follow").assertCountEquals(0)
    }

    @Test fun openingNotificationsClearsTheBadge() {
        open()
        waitForText("7")
        compose.onNodeWithContentDescription("Notifications").performClick()
        waitForText("Opened notifications null")
        androidx.test.espresso.Espresso.pressBack()
        waitForText("196")
        compose.waitForIdle()
        compose.onAllNodesWithText("7").assertCountEquals(0)
    }

    @Test fun followersLoadPageByPageAndOpen() {
        open()
        waitForText("Followers")
        compose.onNodeWithText("Followers").performClick()
        waitForText("Fan 1")
        settle()
        assertEquals(1, aniList.sent("FollowerQuery").size)
        val sheet = { compose.onNode(hasScrollToKeyAction().and(androidx.compose.ui.test.hasAnyChild(hasText("Fan", substring = true)))) }
        sheet().performScrollToNode(hasText("Fan 50"))
        compose.waitUntil(5_000) { aniList.sent("FollowerQuery").size == 2 }
        compose.waitForIdle()
        sheet().performScrollToNode(hasText("Fan 100"))
        compose.onNodeWithText("Fan 100").performClick()
        compose.waitUntil(5_000) { aniList.sent("UserProfile").size == 1 }
        assertEquals(100, aniList.sent("UserProfile").single().getInt("userId"))
    }

    @Test fun aProfileThatFailsCanBeRetriedAndLeadsToSettings() {
        aniList.failing = setOf("ViewerProfile")
        open()
        waitForText("Retry")
        compose.onNodeWithContentDescription("Settings").assertIsDisplayed()
        aniList.failing = emptySet()
        compose.onNodeWithText("Retry").performClick()
        waitForText("196")
    }

    @Test fun withoutFavoritesItSaysSo() {
        aniList.favorites = false
        open()
        waitForText("No favorites yet")
    }

    @Test fun pullingDownReloadsTheProfile() {
        open()
        waitForText("196")
        page().performTouchInput { swipeDown() }
        compose.waitUntil(5_000) { aniList.sent("ViewerProfile").size == 2 }
        settle()
        assertTrue("the activity starts over too", aniList.sent("ActivityFeed").all { it.getInt("page") == 1 })
        compose.onNodeWithText("196").assertIsDisplayed()
    }

    @Test fun aBlockedProfileShowsNothingUntilUnblocked() {
        open("profile2/{userId}", id = "9")
        waitForText("196")
        compose.onNodeWithContentDescription("More about this profile").performClick()
        compose.onNodeWithText("Block Spike").performClick()
        compose.onNodeWithText("Block").performClick()
        waitForText("You blocked Spike")
        compose.onAllNodesWithText("196").assertCountEquals(0)
        compose.onAllNodesWithText("Follow").assertCountEquals(0)
        compose.onNodeWithText("Unblock").performClick()
        waitForText("196")
        compose.onNodeWithText("Follow").assertIsDisplayed()
    }

    @Test fun theActivityOfSomeoneAlreadyBlockedIsNotAskedFor() {
        moderation = moderation.copy(blocked = listOf(BlockedUser(5, "Spike")))
        open("profile2/{userId}", id = "9")
        waitForText("You blocked Spike")
        settle()
        assertEquals(0, aniList.sent("ActivityFeed").size)
    }

    @Test fun yourOwnProfileHasNoReportMenu() {
        open()
        waitForText("196")
        compose.onAllNodesWithContentDescription("More about this profile").assertCountEquals(0)
    }

    @Test fun someoneElsesAdultFavoritesAreLeftOut() {
        aniList.adultShow = 2
        open("profile2/{userId}", id = "9")
        waitForText("Show 1")
        waitForText("Show 3")
        compose.onAllNodesWithText("Show 2").assertCountEquals(0)
    }

    @Test fun aButtonGoesBackToTheTop() {
        open()
        waitForText("196")
        page().performScrollToNode(hasText("Post 20"))
        compose.onNodeWithContentDescription("Back to top").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("196").assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Back to top").assertCountEquals(0)
    }
}
