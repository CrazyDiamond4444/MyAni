package com.example.myani.ui.adult

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.platform.app.InstrumentationRegistry
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.api.MemoryCacheFactory
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.apollographql.apollo.cache.normalized.normalizedCache
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.data.user.datastore.AdultAccess
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.UserSettingsRepositoryImpl
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.myani.ui.media.MediaDetailsScreen
import com.example.myani.ui.search.SearchScreenRewrite
import com.example.myani.ui.search.SearchViewModel
import com.example.myani.ui.settings.SettingsView
import com.example.myani.ui.settings.SettingsViewModel
import com.example.myani.ui.theme.MyAniTheme
import com.example.myani.ui.userlist.UserAnimeListScreen
import com.example.myani.ui.userlist.UserAnimeListViewModel
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okio.Buffer
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.printToString
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.ImageLoader

/** Runs whole screens against a fake AniList. Uses the app's own storage, and puts back what was there. */
class AdultContentTest {
    @get:Rule val compose = createComposeRule()

    private class FakeAniList : HttpEngine {
        /** The isAdult of every title search, in order. */
        val searches = CopyOnWriteArrayList<String>()
        val asked = CopyOnWriteArrayList<String>()

        private fun title(name: String) =
            """{"romaji":"$name","english":null,"native":null,"userPreferred":"$name"}"""

        private fun media(id: Int, name: String, adult: Boolean, more: String = "") =
            """{"__typename":"Media","id":$id,"isFavourite":false,"isFavouriteBlocked":false,
                "isAdult":$adult,"title":${title(name)},"coverImage":null$more}"""

        private fun entry(id: Int, name: String, adult: Boolean) =
            """{"score":0,"status":"CURRENT","progress":1,"repeat":0,"media":${media(id, name, adult)}}"""

        override suspend fun execute(request: HttpRequest): HttpResponse {
            val body = JSONObject(Buffer().also { request.body!!.writeTo(it) }.readUtf8())
            val variables = body.optJSONObject("variables") ?: JSONObject()
            asked += body.getString("operationName")
            val data = when (body.getString("operationName")) {
                "SearchAnimeQuery" -> {
                    searches += variables.optString("isAdult")
                    val adult = variables.optBoolean("isAdult")
                    """{"Page":{"pageInfo":{"hasNextPage":false,"total":1,"perPage":50,"currentPage":1,"lastPage":1},
                        "media":[${media(if (adult) 2 else 1, if (adult) "Adult show" else "Clean show", adult)}]}}"""
                }
                "GetAnimeDetailsQuery" -> {
                    val id = variables.getInt("id")
                    val related = ""","relations":{"edges":[
                        {"relationType":"SEQUEL","node":${media(3, "Clean sequel", false)}},
                        {"relationType":"SEQUEL","node":${media(4, "Adult sequel", true)}}]}"""
                    """{"Media":${media(id, if (id == 2) "Adult show" else "Clean show", id == 2, related)}}"""
                }
                "AnimeListCollection" -> """{"MediaListCollection":{"lists":[{"name":"Watching","status":"CURRENT",
                    "entries":[${entry(1, "Clean show", false)},${entry(2, "Adult show", true)}]}]}}"""
                else -> return HttpResponse.Builder(500).build()
            }
            return HttpResponse.Builder(200).body(Buffer().writeUtf8("""{"data":$data}""")).build()
        }

        override fun close() = Unit
    }

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val store = instrumentation.targetContext.dataStore
    private val account = UserPreferencesRepository(store)
    private val settings = UserSettingsRepositoryImpl(store)
    private val aniList = FakeAniList()
    private lateinit var before: Preferences

    @Before fun setUp() = runBlocking {
        if (Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.grantRuntimePermission(
            instrumentation.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS
        )
        before = store.data.first()
        store.edit { it.clear() }
        Unit
    }

    @After fun restore(): Unit = runBlocking { store.updateData { before } }

    private fun logIn(allowsAdult: Boolean) = runBlocking {
        account.setLoggedIn()
        account.saveToken("not-a-real-token")
        account.setLoginDate()
        store.edit {
            it[stringPreferencesKey("user_name")] = "Tester"
            it[stringPreferencesKey("user_id")] = "9"
            it[stringPreferencesKey("user_display_adult_content")] = allowsAdult.toString()
        }
    }

    private fun access() = runBlocking { account.getUser2().first()!!.adultAccess }

    /** The screens as the app shows them, with who is logged in read from the app's storage. */
    private fun openApp(route: String, test: () -> Unit) {
        val client = ApolloClient.Builder().serverUrl("https://example.test").httpEngine(aniList)
            .normalizedCache(MemoryCacheFactory(1_000_000)).fetchPolicy(FetchPolicy.NetworkOnly).build()
        val settingsViewModel = SettingsViewModel(settings)
        compose.setContent {
            val user = account.getUser2().collectAsState(null).value ?: return@setContent
            val scope = rememberCoroutineScope()
            val adult = AdultContent(user.adultAccess) { scope.launch { account.setAgeChecked(it) } }
            MyAniTheme(settingsViewModel) { CompositionLocalProvider(LocalAdultContent provides adult) {
                val nav = rememberNavController()
                NavHost(nav, route) {
                    composable("explore") {
                        SearchScreenRewrite(
                            nav, client, ImageLoader(LocalContext.current), viewModel { SearchViewModel(client) }
                        )
                    }
                    listOf(1, 2).forEach { id ->
                        composable("animeDetails/$id") {
                            MediaDetailsScreen(viewModel { AnimeDetailsViewModel(client, user) }, id, nav, client, user)
                        }
                    }
                    composable("anime_list/7/blue") {
                        UserAnimeListScreen(viewModel { UserAnimeListViewModel(client, 7) }, nav, 7, "blue")
                    }
                    composable("settings") { SettingsView(nav, settingsViewModel) }
                }
            } }
        }
        test()
    }

    private fun shown(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private fun waitForText(text: String) = try {
        compose.waitUntil(10_000) { shown(text) }
    } catch (e: ComposeTimeoutException) {
        throw AssertionError("No \"$text\" after ${aniList.asked}\n" +
            compose.onAllNodes(isRoot()).onLast().printToString(maxDepth = 30), e)
    }

    private fun waitUntilGone(text: String) = compose.waitUntil(10_000) { !shown(text) }

    private fun enterBirthDate(digits: String) {
        waitForText("Your date of birth")
        compose.onNode(hasSetTextAction() and hasText("Date", substring = true)).performTextInput(digits)
        compose.onAllNodesWithText("Continue").onLast().performClick()
        waitUntilGone("Your date of birth")
    }

    private fun openFilters() {
        waitForText("Clean show")
        compose.onNodeWithContentDescription("Filters").performClick()
        waitForText("Country of Origin")
        compose.onAllNodes(hasScrollToNodeAction()).onLast().performScrollToNode(hasText("On my list"))
    }

    @Test fun loggedOutSearchOffersNothingFor18() = openApp("explore") {
        openFilters()
        compose.onAllNodesWithText("Adult (18+)").assertCountEquals(0)
        assertEquals(setOf("false"), aniList.searches.toSet())
    }

    @Test fun anAccountWithoutItOffersNothingFor18() {
        logIn(allowsAdult = false)
        openApp("explore") {
            openFilters()
            compose.onAllNodesWithText("Adult (18+)").assertCountEquals(0)
        }
    }

    @Test fun searchAsksForAnAgeOnceAndThenFinds18() {
        logIn(allowsAdult = true)
        openApp("explore") {
            openFilters()
            compose.onNodeWithText("Adult (18+)").performClick()
            waitForText("Your date of birth")
            compose.onNodeWithText("Cancel").performClick()
            waitUntilGone("Your date of birth")
            assertEquals("nothing is decided by closing it", AdultAccess.AGE_UNKNOWN, access())

            compose.onNodeWithText("Adult (18+)").performClick()
            enterBirthDate("01012000")
            compose.waitUntil(5_000) { access() == AdultAccess.ALLOWED }
            compose.onNodeWithText("Adult (18+)").performClick()
            compose.onNodeWithText("Adult (18+)").performClick() // Off and on again, without being asked.
            assertFalse(shown("Your date of birth"))
            compose.onAllNodes(hasScrollToNodeAction()).onLast().performScrollToNode(hasText("Apply"))
            compose.onNodeWithText("Apply").performClick()
            waitForText("Adult show")
        }
    }

    @Test fun someoneTooYoungIsNotAskedAgain() {
        logIn(allowsAdult = true)
        openApp("explore") {
            openFilters()
            compose.onNodeWithText("Adult (18+)").performClick()
            enterBirthDate("01012020")
            waitUntilGone("Adult (18+)")
            assertEquals(AdultAccess.TOO_YOUNG, access())
            assertEquals(setOf("false"), aniList.searches.toSet())
        }
    }

    @Test fun aLinkToAn18TitleShowsNothingLoggedOut() = openApp("animeDetails/2") {
        waitForText("This title is 18+")
        compose.onAllNodesWithText("Adult show").assertCountEquals(0)
        compose.onAllNodesWithText("Continue").assertCountEquals(0)
    }

    @Test fun aLinkToAn18TitleOpensAfterTheAgeCheck() {
        logIn(allowsAdult = true)
        openApp("animeDetails/2") {
            waitForText("This title is 18+")
            compose.onNodeWithText("Continue").performClick()
            enterBirthDate("01012000")
            waitUntilGone("This title is 18+")
            waitForText("Adult show")
        }
    }

    @Test fun relatedTitlesLeaveOut18() = openApp("animeDetails/1") {
        waitForText("Clean show")
        compose.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Relations"))
        waitForText("Clean sequel")
        compose.onAllNodesWithText("Adult sequel").assertCountEquals(0)
    }

    @Test fun someoneElsesListLeavesOut18() = openApp("anime_list/7/blue") {
        waitForText("Clean show")
        compose.onAllNodesWithText("Adult show").assertCountEquals(0)
    }

    @Test fun theAiringSoonSwitchNeedsTheAgeCheckToo() {
        logIn(allowsAdult = true)
        openApp("settings") {
            val row = "Airing Soon: show 18+ titles"
            waitForText("Settings")
            compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(row))
            compose.onAllNodes(isSwitch).onLast().performClick()
            enterBirthDate("01012000")
            compose.waitUntil(5_000) { runBlocking { settings.getAiringShowAdultFlow().first() } }
            assertEquals(AdultAccess.ALLOWED, access())
        }
    }

    @Test fun loggingOutForgetsTheAgeCheck() = runBlocking {
        logIn(allowsAdult = true)
        account.setAgeChecked(true)
        assertEquals(AdultAccess.ALLOWED, access())
        account.clearViewer()
        assertEquals(AdultAccess.LOGGED_OUT, access())
        logIn(allowsAdult = true)
        assertEquals(AdultAccess.AGE_UNKNOWN, access())
    }

    private val isSwitch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)
}
