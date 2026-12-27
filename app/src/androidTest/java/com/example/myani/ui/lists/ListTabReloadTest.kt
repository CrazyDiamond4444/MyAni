package com.example.myani.ui.lists

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.data.response.DateNullable
import com.example.myani.data.user.datastore.User
import com.example.myani.ui.lists.animelist.AnimeListViewModel
import com.example.myani.ui.lists.mangalist.MangaListViewModel
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.type.MediaListStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The Anime and Manga tabs against a fake AniList: nothing here touches the network. */
@RunWith(AndroidJUnit4::class)
class ListTabReloadTest {

    private class FakeAniList : HttpEngine {
        @Volatile var progress = 1
        @Volatile var type = "ANIME"
        @Volatile var failSaves = false
        @Volatile var failLists = false
        @Volatile var startedAt = "null"
        @Volatile var completedAt = "null"
        @Volatile var gate: CompletableDeferred<Unit>? = null
        val requests = java.util.concurrent.CopyOnWriteArrayList<String>()

        fun lists() = requests.count { "ListCollection\"" in it }
        fun saves() = requests.filter { "\"SaveMediaListEntry\"" in it }

        override suspend fun execute(request: HttpRequest): HttpResponse {
            val body = Buffer().also { request.body!!.writeTo(it) }.readUtf8()
            requests += body
            val entry = """{"id":70,"userId":9,"mediaId":7,"status":"CURRENT","score":0,"progress":$progress,
                "progressVolumes":0,"repeat":0,"private":false,"hiddenFromStatusLists":false,"customLists":null,
                "startedAt":$startedAt,"completedAt":$completedAt,"updatedAt":1,"createdAt":1}"""
            val data = when {
                "ListCollection\"" in body -> {
                    if (failLists) return HttpResponse.Builder(500).build()
                    val seen = entry
                    val shown = progress
                    gate?.await()
                    """{"MediaListCollection":{"lists":[{"name":"Watching","entries":[{"id":70,"score":0,
                        "status":"CURRENT","progress":$shown,"repeat":0,"media":{"id":7,"type":"$type","episodes":12,
                        "isFavourite":false,"isFavouriteBlocked":false,"mediaListEntry":$seen}}]}]}}"""
                }
                "\"SaveMediaListEntry\"" in body ->
                    if (failSaves) return HttpResponse.Builder(500).build()
                    else """{"SaveMediaListEntry":$entry}"""
                else -> """{"Media":{"id":7,"type":"$type","episodes":12,"isFavourite":false,
                    "isFavouriteBlocked":false,"mediaListEntry":$entry}}"""
            }
            return HttpResponse.Builder(200).body(Buffer().writeUtf8("""{"data":$data}""")).build()
        }

        override fun close() = Unit
    }

    private val aniList = FakeAniList()
    private val client = ApolloClient.Builder().serverUrl("https://example.test").httpEngine(aniList).build()
    private val user = User(
        id = "9", name = "Me", avatar = null, bannerImage = null, scoreFormat = null,
        displayAdultContent = null, titleLanguage = null, profileColor = null, updatedAt = null,
        animeEpisodesWatched = null, mangaChaptersRead = null, isLoggedIn = true, token = null,
        lastSaved = null, animeCustomLists = null, mangaCustomLists = null
    )

    private fun onMain(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync(block)

    private fun waitFor(what: String, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 5_000
        while (!condition()) {
            assertTrue("timed out waiting for $what; requests: ${aniList.requests}", System.currentTimeMillis() < end)
            Thread.sleep(20)
        }
    }

    private fun AnimeListViewModel.shown() = uiState.value.animeList?.lists?.firstOrNull()?.entries?.firstOrNull()?.progress

    private fun openAnimeTab(): AnimeListViewModel {
        lateinit var tab: AnimeListViewModel
        onMain { tab = AnimeListViewModel(client, flowOf(user)); tab.loadAnimeListIfNeeded() }
        waitFor("first load") { tab.shown() == 1 && !tab.uiState.value.isLoading }
        return tab
    }

    /** Saves through the same view model the Home editor and the detail pages use. */
    private fun editElsewhere() {
        lateinit var page: AnimeDetailsViewModel
        onMain { page = AnimeDetailsViewModel(client, user); page.fetchAnimeDetails(7) }
        waitFor("details") { page.uiState.value.mediaDetails != null }
        aniList.progress = 5
        val before = aniList.saves().size
        onMain { page.save() }
        waitFor("save") { aniList.saves().size > before }
        if (!aniList.failSaves) waitFor("save to finish") { !page.isSaving.value } else Thread.sleep(300)
    }

    @Test
    fun tabReloadsOnceAfterAnEditElsewhere() {
        val tab = openAnimeTab()
        onMain { tab.loadAnimeListIfNeeded() }
        Thread.sleep(200)
        assertEquals("nothing changed, nothing to load", 1, aniList.lists())

        editElsewhere()
        onMain { tab.loadAnimeListIfNeeded() }
        waitFor("reload") { tab.shown() == 5 && !tab.uiState.value.isLoading }
        onMain { tab.loadAnimeListIfNeeded() }
        Thread.sleep(200)
        assertEquals(2, aniList.lists())
    }

    @Test
    fun failedSaveDoesNotReload() {
        val tab = openAnimeTab()
        aniList.failSaves = true
        editElsewhere()
        onMain { tab.loadAnimeListIfNeeded() }
        Thread.sleep(200)
        assertEquals(1, aniList.lists())
    }

    @Test
    fun unsavedPlusOneSurvives() {
        val tab = openAnimeTab()
        onMain { tab.enableSaveButton(); tab.nextEpisodeButton(0, 0, 70) }
        editElsewhere()
        onMain { tab.loadAnimeListIfNeeded() }
        Thread.sleep(200)
        assertEquals(2, tab.shown())
        assertEquals(1, aniList.lists())
        assertTrue(tab.isSaveButtonEnabled.value)
    }

    @Test
    fun plusOneTappedDuringTheReloadSurvives() {
        val tab = openAnimeTab()
        editElsewhere()
        val gate = CompletableDeferred<Unit>().also { aniList.gate = it }
        onMain { tab.loadAnimeListIfNeeded() }
        waitFor("reload to start") { aniList.lists() == 2 }
        onMain { tab.enableSaveButton(); tab.nextEpisodeButton(0, 0, 70) }
        gate.complete(Unit)
        waitFor("reload to end") { !tab.uiState.value.isLoading }
        assertEquals(2, tab.shown())
        assertTrue(tab.isSaveButtonEnabled.value)
    }

    @Test
    fun savedPlusOnesAreNotSentAgain() {
        val tab = openAnimeTab()
        onMain { tab.enableSaveButton(); tab.nextEpisodeButton(0, 0, 70); tab.saveButtonClicked() }
        waitFor("list after save") { aniList.lists() == 2 && !tab.uiState.value.isLoading }
        onMain { tab.saveButtonClicked() }
        waitFor("list after second save") { aniList.lists() == 3 }
        assertEquals(1, aniList.saves().size)
    }

    @Test
    fun mangaTabReloadsForMangaButNotForAnime() {
        lateinit var tab: MangaListViewModel
        fun shown() = tab.uiState.value.mangaList?.lists?.firstOrNull()?.entries?.firstOrNull()?.progress
        onMain { tab = MangaListViewModel(client, flowOf(user)); tab.loadMangaListIfNeeded() }
        waitFor("first load") { shown() == 1 && !tab.uiState.value.isLoading }

        editElsewhere()
        onMain { tab.loadMangaListIfNeeded() }
        Thread.sleep(200)
        assertEquals(1, aniList.lists())

        aniList.type = "MANGA"
        editElsewhere()
        onMain { tab.loadMangaListIfNeeded() }
        waitFor("reload") { shown() == 5 }
        assertEquals(2, aniList.lists())
    }

    @Test
    fun failedPlusOneSaveIsKeptAndCanBeRetried() {
        val tab = openAnimeTab()
        aniList.failSaves = true
        onMain { tab.enableSaveButton(); tab.nextEpisodeButton(0, 0, 70); tab.saveButtonClicked() }
        val message = runBlocking { withTimeout(5_000) { tab.messages.first() } }
        assertTrue(message, message.startsWith("Progress not saved."))
        assertEquals(2, tab.shown())
        assertTrue(tab.isSaveButtonEnabled.value)

        aniList.failSaves = false
        onMain { tab.saveButtonClicked() }
        waitFor("retry") { aniList.saves().size == 2 && !tab.isSaveButtonEnabled.value }
        assertTrue(aniList.saves().last(), "\"progress\":2" in aniList.saves().last())
    }

    @Test
    fun failedMangaPlusOneSaveIsKept() {
        aniList.type = "MANGA"
        val tab = openMangaTab()
        aniList.failSaves = true
        onMain { tab.enableSaveButton(); tab.nextEpisodeButton(0, 0, 70); tab.saveButtonClicked() }
        runBlocking { withTimeout(5_000) { tab.messages.first() } }
        assertEquals(2, tab.uiState.value.mangaList!!.lists[0].entries[0].progress)
        assertTrue(tab.isSaveButtonEnabled.value)
    }

    @Test
    fun refreshingKeepsUnsavedPlusOnes() {
        val tab = openAnimeTab()
        onMain { tab.enableSaveButton(); tab.nextEpisodeButton(0, 0, 70) }
        for (fail in listOf(false, true)) {
            aniList.failLists = fail
            val before = aniList.lists()
            onMain { tab.fetchAnimeListRefresh() }
            waitFor("refresh") { aniList.lists() > before && !tab.isRefreshing.value }
            assertEquals(2, tab.shown())
            assertTrue(tab.isSaveButtonEnabled.value)
        }
    }

    @Test
    fun unsavedPlusOneGivesWayToNewerProgress() {
        val tab = openAnimeTab()
        onMain { tab.enableSaveButton(); tab.nextEpisodeButton(0, 0, 70) }
        aniList.progress = 5
        onMain { tab.fetchAnimeListRefresh() }
        waitFor("refresh") { tab.shown() == 5 && !tab.isRefreshing.value }
        assertTrue(!tab.isSaveButtonEnabled.value)
    }

    @Test
    fun cancellingTheEditorKeepsTheDates() {
        aniList.startedAt = """{"day":1,"month":2,"year":2020}"""
        aniList.completedAt = """{"day":3,"month":4,"year":2021}"""
        val anime = openAnimeTab()
        val manga = openMangaTab()
        onMain { anime.currentIndex(0, 0); anime.cancel(); manga.currentIndex(0, 0); manga.cancel() }
        for (list in listOf(anime.uiState.value.animeList!!, manga.uiState.value.mangaList!!)) {
            val entry = list.lists[0].entries[0].media.mediaListEntry!!
            assertEquals(DateNullable(1, 2, 2020), entry.startedAt)
            assertEquals(DateNullable(3, 4, 2021), entry.completedAt)
        }
    }

    @Test
    fun failedEditorSaveKeepsTheEditorOpenWithTheChanges() {
        val anime = openAnimeTab()
        val manga = openMangaTab()
        val listsBefore = aniList.lists()
        aniList.failSaves = true
        onMain {
            anime.currentIndex(0, 0); anime.modalBottomSheetLaunched(); anime.setProgress(4, 12); anime.save()
            manga.currentIndex(0, 0); manga.modalBottomSheetLaunched(); manga.setProgress(4, 12); manga.save()
        }
        for (messages in listOf(anime.messages, manga.messages)) {
            val message = runBlocking { withTimeout(5_000) { messages.first() } }
            assertTrue(message, message.startsWith("Not saved."))
        }
        Thread.sleep(200)
        assertTrue("isSaving turns false to close the editor", anime.isSaving.value && manga.isSaving.value)
        assertEquals("a reload would drop the changes", listsBefore, aniList.lists())
        for (list in listOf(anime.uiState.value.animeList!!, manga.uiState.value.mangaList!!)) {
            val entry = list.lists[0].entries[0].media.mediaListEntry!!
            assertEquals(4, entry.progress)
            assertEquals(MediaListStatus.CURRENT, entry.status)
        }

        aniList.failSaves = false
        onMain { anime.save(); manga.save() }
        waitFor("retry to close the editors") { !anime.isSaving.value && !manga.isSaving.value }
        for (save in aniList.saves().takeLast(2)) {
            assertTrue(save, "\"progress\":4" in save && "\"status\":\"CURRENT\"" in save)
        }
    }

    @Test
    fun cancellingAfterAFailedEditorSaveRestoresTheEntry() {
        val tab = openAnimeTab()
        aniList.failSaves = true
        onMain { tab.currentIndex(0, 0); tab.setProgress(4, 12); tab.save() }
        runBlocking { withTimeout(5_000) { tab.messages.first() } }
        onMain { tab.cancel() }
        val entry = tab.uiState.value.animeList!!.lists[0].entries[0].media.mediaListEntry!!
        assertEquals(1, entry.progress)
        assertEquals(MediaListStatus.CURRENT, entry.status)
    }

    private fun openMangaTab(): MangaListViewModel {
        lateinit var tab: MangaListViewModel
        onMain { tab = MangaListViewModel(client, flowOf(user)); tab.loadMangaListIfNeeded() }
        waitFor("first load") { tab.uiState.value.mangaList != null && !tab.uiState.value.isLoading }
        return tab
    }
}
