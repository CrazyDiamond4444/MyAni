package com.example.myani.ui

import android.widget.TextView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.withSubstring
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.SearchStudioQuery
import com.example.myani.data.converter.AiringSchedule
import com.example.myani.data.converter.Media
import com.example.myani.data.converter.Title
import com.example.myani.ui.items.AiringAnimeCard
import com.example.myani.ui.items.Biography
import com.example.myani.ui.items.Credit
import com.example.myani.ui.items.CreditShelf
import com.example.myani.ui.items.ProfileIdentity
import com.example.myani.ui.studio.StudioResults
import com.example.myani.ui.theme.DarkColorScheme
import com.example.myani.ui.theme.LightColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogInteractionTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun tappingBiographyKeepsTheOpeningParagraphVisibleAcrossToggles() {
        val opening = "Opening paragraph."
        val next = "Todou is a third-year student."
        val ending = "Final paragraph."
        compose.setContent {
            MaterialTheme(colorScheme = LightColorScheme) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Biography("**Aoi Todou**\n\n$opening\n\n$next\n\nMore details.\n\n$ending")
                }
            }
        }

        // Tap the native Markdown TextView itself so the event goes through dispatchTouchEvent.
        val body = onView(withSubstring(next))
        repeat(3) {
            body.perform(click())
            compose.waitForIdle()
            body.check { view, _ ->
                val preview = view as TextView
                assertEquals(5, preview.maxLines)
                assertEquals(0, preview.scrollY)
                assertTrue(preview.text.contains(opening))
                assertTrue(preview.layout.getLineForOffset(preview.text.indexOf(opening)) < preview.maxLines)
            }
            compose.onNodeWithText("Read more").performScrollTo().performClick()
            compose.waitForIdle()
            body.check { view, _ ->
                val full = view as TextView
                assertEquals(0, full.scrollY)
                assertTrue(full.text.contains(opening))
                assertTrue(full.text.contains(ending))
                assertTrue(full.lineCount <= full.maxLines)
            }
            compose.onNodeWithText("Show less").performScrollTo().performClick()
            compose.waitForIdle()
        }
    }

    @Test
    fun studioRowsOpenTheRightStudioAndCanRequestAnotherPage() {
        var opened = 0
        var requested = false
        compose.setContent {
            MaterialTheme(colorScheme = LightColorScheme) {
                StudioResults(
                    studios = listOf(
                        SearchStudioQuery.Studio(7, "Skyline", true, 17),
                        SearchStudioQuery.Studio(9, "Lake Films", false, 3)
                    ),
                    popular = true, loadingMore = false, hasMore = true, failed = false,
                    onLoad = { requested = true }, onOpen = { opened = it }
                )
            }
        }
        compose.onNodeWithText("Popular studios").assertIsDisplayed()
        compose.onNodeWithText("Lake Films").performClick()
        compose.onNodeWithText("Load more").performClick()
        compose.runOnIdle {
            assertEquals(9, opened)
            assertTrue(requested)
        }
    }

    @Test
    fun profileHidesMissingFactsAndShowsClickableCreditsWithoutASheet() {
        var opened = 0
        compose.setContent {
            MaterialTheme(colorScheme = DarkColorScheme) {
                Column {
                    ProfileIdentity(
                        name = "Haru Aoki", nativeName = "青木 春", image = null,
                        facts = listOf("Age" to "32", "Died" to null), occupation = "Voice actor"
                    )
                    CreditShelf(
                        "Voice roles", listOf(Credit(15, "Nao", null, "Morning")),
                        loading = false, failed = false, hasMore = false,
                        onMore = {}, onOpen = { opened = it }
                    )
                }
            }
        }
        compose.onNodeWithText("Age").assertIsDisplayed()
        compose.onNodeWithText("Died").assertDoesNotExist()
        compose.onNodeWithText("Nao").performClick()
        compose.runOnIdle { assertEquals(15, opened) }
    }

    @Test
    fun airingCardOpensEvenWithoutABannerOrScore() {
        val media = Media(
            bannerImage = null, genres = null, episodes = 12, averageScore = null,
            coverImage = null, title = Title(null, null, "Morning", null), id = 4,
            isAdult = false, nextAiringEpisode = null, isFavourite = false,
            mediaListEntry = null, isFavouriteBlocked = false, status = null, meanScore = 0
        )
        var opened = false
        var edited = false
        compose.setContent {
            MaterialTheme(colorScheme = LightColorScheme) {
                AiringAnimeCard(AiringSchedule(media, 2, null, 1800000000), onLongClick = { edited = true }) { opened = true }
            }
        }
        compose.onNodeWithText("Episode: 2").assertIsDisplayed()
        compose.onNodeWithText("0%").assertDoesNotExist()
        compose.onNodeWithText("Morning").performTouchInput { longClick() }
        compose.runOnIdle { assertTrue(edited && !opened) }
        compose.onNodeWithText("Morning").performClick()
        compose.runOnIdle { assertTrue(opened) }
    }
}
