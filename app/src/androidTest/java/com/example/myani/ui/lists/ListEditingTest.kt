package com.example.myani.ui.lists

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.navigation.compose.rememberNavController
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.MediaList
import com.example.myani.data.user.datastore.User
import com.example.myani.ui.items.label
import com.example.myani.ui.lists.animelist.AnimeListScreen
import com.example.myani.ui.lists.animelist.AnimeListViewModel
import com.example.myani.ui.lists.mangalist.MangaListScreen
import com.example.myani.ui.lists.mangalist.MangaListViewModel
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.myani.ui.userlist.UserAnimeListScreen
import com.example.myani.ui.userlist.UserAnimeListViewModel
import java.time.LocalDate
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.flow.flowOf
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Searching, sorting and editing on the real list screens, against a fake AniList that remembers saves. */
class ListEditingTest {
    @get:Rule val compose = createComposeRule()

    private class FakeAniList(private val type: String) : HttpEngine {
        val saves = CopyOnWriteArrayList<JSONObject>()
        private val saved = JSONObject()

        private fun entry() = JSONObject(
            """{"id":101,"userId":9,"mediaId":1,"status":"CURRENT","score":0,"progress":0,"progressVolumes":0,
                "repeat":0,"private":false,"hiddenFromStatusLists":false,"customLists":null,"startedAt":null,
                "completedAt":null,"updatedAt":3,"createdAt":1,"notes":null}"""
        ).also { for (key in saved.keys()) it.put(key, saved.get(key)) }

        private fun show(id: Int, title: String, updated: Int): String {
            val entry = entry().put("id", 100 + id).put("mediaId", id).put("updatedAt", updated)
            val media = JSONObject(
                """{"id":$id,"type":"$type","status":"RELEASING","episodes":12,"chapters":12,"isFavourite":false,
                    "isFavouriteBlocked":false,"title":{"romaji":"$title","english":null,"native":null,"userPreferred":"$title"}}"""
            ).put("mediaListEntry", entry)
            // Bebop airs without a next episode being scheduled.
            if (id == 2) media.put("nextAiringEpisode", JSONObject("""{"airingAt":1800000000,"episode":5,"timeUntilAiring":60}"""))
            return JSONObject(entry.toString()).put("media", media).toString()
        }

        override suspend fun execute(request: HttpRequest): HttpResponse {
            val body = Buffer().also { request.body!!.writeTo(it) }.readUtf8()
            val data = when {
                "\"SaveMediaListEntry\"" in body -> {
                    val variables = JSONObject(body).getJSONObject("variables").also { saves += it }
                    for (key in listOf("progress", "notes", "startedAt", "completedAt")) {
                        if (variables.has(key)) saved.put(key, variables.get(key))
                    }
                    """{"SaveMediaListEntry":${entry()}}"""
                }
                "ListCollection\"" in body -> """{"MediaListCollection":{"lists":[
                    {"name":"Watching","status":"CURRENT","entries":[${show(1, "Bebop", 3)},${show(2, "Akira", 2)}]},
                    {"name":"Paused","status":"PAUSED","entries":[${show(3, "Trigun", 1)}]}]}}"""
                else -> """{"Media":${JSONObject(show(1, "Bebop", 3)).getJSONObject("media")}}"""
            }
            return HttpResponse.Builder(200).body(Buffer().writeUtf8("""{"data":$data}""")).build()
        }

        override fun close() = Unit
    }

    private val user = User(
        id = "9", name = "Me", avatar = null, bannerImage = null, scoreFormat = "POINT_10",
        displayAdultContent = null, titleLanguage = null, profileColor = null, updatedAt = null,
        animeEpisodesWatched = null, mangaChaptersRead = null, isLoggedIn = true, token = null,
        lastSaved = null, animeCustomLists = null, mangaCustomLists = null
    )
    private lateinit var aniList: FakeAniList

    private fun client(type: String): ApolloClient {
        aniList = FakeAniList(type)
        return ApolloClient.Builder().serverUrl("https://example.test").httpEngine(aniList).build()
    }

    private fun showScreen(content: @Composable () -> Unit) {
        compose.setContent(content)
        waitForText("Bebop")
    }

    private fun openAnime(): () -> MediaList {
        val vm = AnimeListViewModel(client("ANIME"), flowOf(user))
        showScreen { AnimeListScreen(vm, rememberNavController(), user) }
        return { vm.uiState.value.animeList!! }
    }

    private fun openManga(): () -> MediaList {
        val vm = MangaListViewModel(client("MANGA"), flowOf(user))
        showScreen { MangaListScreen(vm, rememberNavController(), user) }
        return { vm.uiState.value.mangaList!! }
    }

    private fun waitForText(text: String) =
        compose.waitUntil(5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun top(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.top

    private fun searchAndSort(list: () -> MediaList) {
        assertTrue("last updated first", top("Bebop") < top("Akira"))
        compose.onNodeWithContentDescription("Sort").performClick()
        compose.onNodeWithText("Title").performClick()
        compose.waitUntil(5_000) { top("Akira") < top("Bebop") }

        compose.onNodeWithContentDescription("Search").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("trig")
        waitForText("Trigun")
        compose.onNodeWithText("Paused").assertIsDisplayed()
        compose.onNodeWithText("Bebop").assertDoesNotExist()
        compose.onNodeWithText("Next Episode").performClick()
        compose.waitForIdle()
        assertEquals(listOf(listOf(0, 0), listOf(1)), list().lists.map { group -> group.entries.map { it.progress } })

        compose.onNodeWithContentDescription("Clear").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("nothing like this")
        waitForText("No titles match “nothing like this”")
        compose.onNodeWithContentDescription("Close search").performClick()
        waitForText("Bebop")
        assertTrue("the sort is kept", top("Akira") < top("Bebop"))
    }

    @Test fun animeSearchAndSort() = searchAndSort(openAnime())
    @Test fun mangaSearchAndSort() = searchAndSort(openManga())

    private fun onlyScheduledEpisodesAreShown() {
        compose.onAllNodesWithText("Ep ", substring = true).assertCountEquals(1)
        compose.onNodeWithText("Ep 5 airing 2027", substring = true).assertIsDisplayed()
        compose.onNodeWithText("RELEASING").assertIsDisplayed()
    }

    @Test fun ownListShowsOnlyScheduledEpisodes() {
        openAnime()
        onlyScheduledEpisodesAreShown()
    }

    @Test fun otherUsersListShowsOnlyScheduledEpisodes() {
        val vm = UserAnimeListViewModel(client("ANIME"), 9)
        showScreen { UserAnimeListScreen(vm, rememberNavController(), 9, "blue") }
        onlyScheduledEpisodesAreShown()
    }

    private fun save() {
        val before = aniList.saves.size
        compose.onNodeWithText("Save").performClick()
        compose.waitUntil(5_000) {
            aniList.saves.size > before && compose.onAllNodesWithText("Start date").fetchSemanticsNodes().isEmpty()
        }
    }

    private fun setAndClearDatesAndNotes(list: () -> MediaList) {
        val today = LocalDate.now()
        compose.onNodeWithText("Bebop").performTouchInput { longClick() }
        waitForText("Start date")
        compose.onNodeWithText("Start date").performClick()
        compose.onNodeWithText("OK").performClick()
        compose.onNodeWithText(DateNullable(today.dayOfMonth, today.monthValue, today.year).label()!!).assertIsDisplayed()
        compose.onNodeWithText("Notes").performClick()
        // The progress fields in the sheet behind it take text too.
        compose.onNode(hasSetTextAction() and hasAnyAncestor(hasAnyDescendant(hasText("Done"))))
            .performTextInput("Rewatch with sound")
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithText("Rewatch with sound").assertIsDisplayed()
        save()
        aniList.saves.last().let {
            assertEquals("""{"year":${today.year},"month":${today.monthValue},"day":${today.dayOfMonth}}""", it.getJSONObject("startedAt").toString())
            assertEquals("Rewatch with sound", it.getString("notes"))
            assertFalse("never set, so not sent", it.has("completedAt"))
        }
        compose.waitUntil(5_000) { list().lists[0].entries[0].startedAt?.year == today.year }

        compose.onNodeWithText("Bebop").performTouchInput { longClick() }
        waitForText("Rewatch with sound")
        compose.onNodeWithContentDescription("Clear start date").performClick()
        save()
        assertEquals("""{"year":null,"month":null,"day":null}""", aniList.saves.last().getJSONObject("startedAt").toString())
    }

    @Test fun animeDatesAndNotes() = setAndClearDatesAndNotes(openAnime())
    @Test fun mangaDatesAndNotes() = setAndClearDatesAndNotes(openManga())

    private fun onMain(block: () -> Unit) = compose.runOnUiThread(block)

    /** Swiping the editor away keeps the changes on screen, so reopening it must still save them. */
    @Test fun datesAreSavedAfterReopeningTheEditor() {
        val vm = AnimeListViewModel(client("ANIME"), flowOf(user))
        onMain { vm.loadAnimeListIfNeeded() }
        compose.waitUntil(5_000) { vm.uiState.value.animeList != null }
        fun saveAfterReopening(date: DateNullable): JSONObject {
            val before = aniList.saves.size
            onMain { vm.currentIndex(0, 0); vm.modalBottomSheetLaunched(); vm.setCompletedAt(date); vm.currentIndex(0, 0); vm.save() }
            compose.waitUntil(5_000) {
                aniList.saves.size > before && !vm.isSaving.value && !vm.uiState.value.isLoading &&
                    vm.uiState.value.animeList!!.lists[0].entries[0].completedAt?.year == date.year
            }
            return aniList.saves.last().getJSONObject("completedAt")
        }
        assertEquals(2020, saveAfterReopening(DateNullable(1, 2, 2020)).getInt("year"))
        assertTrue(saveAfterReopening(DateNullable(null, null, null)).isNull("year"))
    }

    @Test fun cancelRestoresDatesAndNotes() {
        val vm = AnimeListViewModel(client("ANIME"), flowOf(user))
        onMain { vm.loadAnimeListIfNeeded() }
        compose.waitUntil(5_000) { vm.uiState.value.animeList != null }
        onMain { vm.currentIndex(0, 0); vm.setStartedAt(DateNullable(1, 2, 2020)); vm.setNotes("x"); vm.cancel() }
        val entry = vm.uiState.value.animeList!!.lists[0].entries[0].media.mediaListEntry!!
        assertNull(entry.startedAt?.year)
        assertNull(entry.notes)
    }

    @Test fun detailPageSavesDatesAndNotes() {
        val vm = AnimeDetailsViewModel(client("ANIME"), user)
        onMain { vm.fetchAnimeDetails(1) }
        compose.waitUntil(5_000) { vm.uiState.value.mediaDetails != null }
        onMain { vm.modalBottomSheetLaunched(); vm.setCompletedAt(DateNullable(3, 4, 2021)); vm.setNotes("Good"); vm.save() }
        compose.waitUntil(5_000) { !vm.isSaving.value }
        assertEquals("Good", aniList.saves.last().getString("notes"))
        assertEquals(2021, aniList.saves.last().getJSONObject("completedAt").getInt("year"))
        assertFalse(aniList.saves.last().has("startedAt"))

        onMain { vm.setCompletedAt(DateNullable(null, null, null)); vm.setNotes(""); vm.modalBottomSheetLaunched(); vm.save() }
        compose.waitUntil(5_000) { !vm.isSaving.value }
        assertTrue(aniList.saves.last().getJSONObject("completedAt").isNull("year"))
        assertEquals("", aniList.saves.last().getString("notes"))
    }
}
