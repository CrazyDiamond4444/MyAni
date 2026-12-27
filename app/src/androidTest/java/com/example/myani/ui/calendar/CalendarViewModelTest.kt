package com.example.myani.ui.calendar

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.platform.app.InstrumentationRegistry
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.UserSettingsRepositoryImpl
import com.example.myani.ui.lists.ListEdits
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The calendar against a fake AniList: nothing here touches the network. */
class CalendarViewModelTest {
    private class FakeAniList : HttpEngine {
        @Volatile var fail = false
        val requests = CopyOnWriteArrayList<JSONObject>()

        private fun episode(id: Int, adult: Boolean = false, status: String? = null) =
            """{"id":$id,"airingAt":${1_000 + id},"episode":$id,"media":{"id":${id * 10},"isAdult":$adult,
                "episodes":null,"title":{"romaji":"R$id","english":null,"native":null,"userPreferred":"Show $id"},
                "coverImage":null,"mediaListEntry":${status?.let { """{"id":$id,"status":"$it","progress":1}""" }}}}"""

        override suspend fun execute(request: HttpRequest): HttpResponse {
            val body = Buffer().also { request.body!!.writeTo(it) }.readUtf8()
            val variables = JSONObject(body).getJSONObject("variables").also { requests += it }
            if (fail) return HttpResponse.Builder(500).build()
            val first = variables.getInt("page") == 1
            // The second page repeats an episode, as AniList does when the schedule shifts in between.
            val episodes = if (first) listOf(episode(1), episode(2, adult = true)) else listOf(episode(1), episode(3, status = "CURRENT"))
            return HttpResponse.Builder(200).body(Buffer().writeUtf8(
                """{"data":{"Page":{"pageInfo":{"hasNextPage":$first},"airingSchedules":$episodes}}}"""
            )).build()
        }

        override fun close() = Unit
    }

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val aniList = FakeAniList()
    private val client = ApolloClient.Builder().serverUrl("https://example.test").httpEngine(aniList).build()
    private val settings = UserSettingsRepositoryImpl(PreferenceDataStoreFactory.create {
        File(instrumentation.targetContext.cacheDir, "calendar-${System.nanoTime()}.preferences_pb")
    })

    private fun user(loggedIn: Boolean, adult: Boolean = false) = User(
        id = "9", name = "Me", avatar = null, bannerImage = null, scoreFormat = null,
        displayAdultContent = adult.toString(), titleLanguage = null, profileColor = null, updatedAt = null,
        animeEpisodesWatched = null, mangaChaptersRead = null, isLoggedIn = loggedIn, token = null,
        lastSaved = null, animeCustomLists = null, mangaCustomLists = null
    )

    /** Watches [CalendarViewModel.state] like the screen does. */
    private inner class Screen(user: User) {
        lateinit var vm: CalendarViewModel
        @Volatile var state: CalendarState? = null

        init {
            onMain { vm = CalendarViewModel(client, flowOf(user), settings) }
            Thread { runBlocking { vm.state.collect { state = it } } }.apply { isDaemon = true }.start()
        }

        fun shows(vararg ids: Int) = waitFor("episodes ${ids.toList()}, showing ${state?.episodes?.map { it.id }}") {
            state?.episodes?.map { it.id } == ids.toList()
        }
    }

    private fun onMain(block: () -> Unit) = instrumentation.runOnMainSync(block)

    private fun waitFor(what: String, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 5_000
        while (!condition()) {
            assertTrue("timed out waiting for $what", System.currentTimeMillis() < end)
            Thread.sleep(20)
        }
    }

    @Test fun loadsEachDayOnceWhenItIsOpened() {
        val screen = Screen(user(loggedIn = false))
        screen.shows(1, 3)
        val today = LocalDate.now()
        fun midnight(day: LocalDate) = day.atStartOfDay(ZoneId.systemDefault()).toEpochSecond()
        assertEquals(listOf(1, 2), aniList.requests.map { it.getInt("page") })
        for (request in aniList.requests) {
            assertEquals("exclusive, so midnight itself counts", midnight(today) - 1, request.getLong("after"))
            assertEquals(midnight(today.plusDays(1)), request.getLong("before"))
        }

        onMain { screen.vm.select(today.plusDays(1)) }
        waitFor("tomorrow") { screen.state?.let { it.day == today.plusDays(1) && it.episodes != null } == true }
        assertEquals(4, aniList.requests.size)
        onMain { screen.vm.select(today) }
        waitFor("today") { screen.state?.let { it.day == today && it.episodes != null } == true }
        assertEquals("already loaded", 4, aniList.requests.size)
    }

    @Test fun adultTitlesNeedBothTheAccountAndTheSetting() {
        val allowed = Screen(user(loggedIn = true, adult = true))
        val notAllowed = Screen(user(loggedIn = true, adult = false))
        allowed.shows(1, 3)
        runBlocking { settings.setAiringShowAdult(true) }
        allowed.shows(1, 2, 3)
        notAllowed.shows(1, 3)
    }

    @Test fun myListFollowsTheSettingUntilChosenHere() {
        runBlocking { settings.setAiringOnlyMyList(true) }
        Screen(user(loggedIn = false)).shows(1, 3)
        val screen = Screen(user(loggedIn = true))
        screen.shows(3)
        assertTrue(screen.state!!.onlyMyList)
        onMain { screen.vm.setOnlyMyList(false) }
        screen.shows(1, 3)
    }

    @Test fun failureShowsAnErrorUntilRetried() {
        aniList.fail = true
        val screen = Screen(user(loggedIn = false))
        waitFor("error") { screen.state?.error != null }
        assertNull(screen.state!!.episodes)
        aniList.fail = false
        onMain { screen.vm.retry() }
        screen.shows(1, 3)
        assertNull(screen.state!!.error)
    }

    @Test fun reloadsTheOpenDayAfterAListEdit() {
        val screen = Screen(user(loggedIn = true))
        screen.shows(1, 3)
        onMain { screen.vm.refreshIfEdited() }
        Thread.sleep(200)
        assertEquals(2, aniList.requests.size)
        ListEdits.changed("ANIME")
        onMain { screen.vm.refreshIfEdited() }
        waitFor("reload") { aniList.requests.size == 4 }
    }
}
