package com.example.myani.ui.lists

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.Entry
import com.example.myani.data.response.Lists
import com.example.myani.data.response.Media
import com.example.myani.data.response.MediaList
import com.example.myani.data.response.Title
import com.example.myani.data.user.datastore.User
import com.example.myani.ui.lists.animelist.AnimeList
import com.example.myani.ui.lists.animelist.AnimeListViewModel
import com.example.myani.ui.lists.mangalist.MangaList
import com.example.myani.ui.lists.mangalist.MangaListViewModel
import com.example.myani.ui.userlist.UserAnimeListViewModel
import com.example.myani.ui.userlist.UserMangaListViewModel
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import com.example.myani.ui.lists.animelist.AnimeListContent as OwnAnime
import com.example.myani.ui.lists.mangalist.MangaListContent as OwnManga
import com.example.myani.ui.userlist.AnimeListContent as UserAnime
import com.example.myani.ui.userlist.MangaListContent as UserManga

class ListScreenTest {
    @get:Rule val compose = createComposeRule()

    private val client = ApolloClient.Builder().serverUrl("https://example.invalid").build()
    private val user = User(
        id = "9", name = "Me", avatar = null, bannerImage = null, scoreFormat = null,
        displayAdultContent = null, titleLanguage = null, profileColor = null, updatedAt = null,
        animeEpisodesWatched = null, mangaChaptersRead = null, isLoggedIn = true, token = null,
        lastSaved = null, animeCustomLists = null, mangaCustomLists = null
    )
    private val empty = MediaList(emptyList())

    private fun section(name: String, title: String, id: Int = 7) = Lists(
        entries = listOf(Entry(0.0, "CURRENT", Media(id = id, title = Title("", "", "", title)), progress = 1, repeat = 0)),
        name = name, status = "CURRENT"
    )

    @Test fun ownAnimeListWithNothingInIt() {
        val vm = AnimeListViewModel(client, flowOf(user))
        compose.setContent { OwnAnime(AnimeList(empty), rememberNavController(), user, vm) }
        compose.onNodeWithText("Nothing here yet").assertIsDisplayed()
        compose.onNodeWithText("Anime list").performClick()
        compose.onNodeWithText("Nothing here yet").assertIsDisplayed()
    }

    @Test fun ownMangaListWithNothingInIt() {
        val vm = MangaListViewModel(client, flowOf(user))
        compose.setContent { OwnManga(MangaList(empty), rememberNavController(), user, vm) }
        compose.onNodeWithText("Nothing here yet").assertIsDisplayed()
    }

    @Test fun otherUsersAnimeListWithNothingInIt() {
        val vm = UserAnimeListViewModel(client, 9)
        compose.setContent { UserAnime(AnimeList(empty), rememberNavController(), 9, vm, "blue") }
        compose.onNodeWithText("Nothing here yet").assertIsDisplayed()
    }

    @Test fun otherUsersMangaListWithNothingInIt() {
        val vm = UserMangaListViewModel(client, 9)
        compose.setContent { UserManga(MangaList(empty), rememberNavController(), 9, vm, "blue") }
        compose.onNodeWithText("Nothing here yet").assertIsDisplayed()
    }

    @Test fun selectedListDisappearsInARefresh() {
        val vm = AnimeListViewModel(client, flowOf(user))
        val watching = section("Watching", "Bebop")
        var state by mutableStateOf(AnimeList(MediaList(listOf(watching, section("Paused", "Trigun")))))
        compose.setContent { OwnAnime(state, rememberNavController(), user, vm) }
        compose.onNodeWithText("Watching").performClick()
        compose.onNodeWithText("Paused").performClick()
        compose.onNodeWithText("Trigun").assertIsDisplayed()

        state = AnimeList(MediaList(listOf(watching)))
        compose.onNodeWithText("Bebop").assertIsDisplayed()
    }

    @Test fun cardOpensItsOwnTitleAfterSwitchingLists() {
        val vm = AnimeListViewModel(client, flowOf(user))
        val lists = MediaList(listOf(section("Watching", "Bebop", id = 7), section("Paused", "Trigun", id = 8)))
        compose.setContent {
            val nav = rememberNavController()
            NavHost(nav, startDestination = "anime") {
                composable("anime") { OwnAnime(AnimeList(lists), nav, user, vm) }
                composable("animeDetails/{id}") { Text("details ${it.arguments?.getString("id")}") }
            }
        }
        compose.onNodeWithText("Watching").performClick()
        compose.onNodeWithText("Paused").performClick()
        compose.onNodeWithText("Trigun").performClick()
        compose.onNodeWithText("details 8").assertIsDisplayed()
    }
}
