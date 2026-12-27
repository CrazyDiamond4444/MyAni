package com.example.myani.ui.app

import android.Manifest
import android.os.Build
import androidx.activity.compose.setContent
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.cache.normalized.api.MemoryCacheFactory
import com.apollographql.apollo.cache.normalized.normalizedCache
import com.apollographql.apollo.network.http.HttpEngine
import com.example.myani.MainActivity
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.UserSettingsRepositoryImpl
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.ui.settings.SettingsViewModel
import com.example.myani.ui.theme.MyAniTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Uses the installed app's own storage, and puts back what was there. */
class LogOutTest {
    @get:Rule val compose = createEmptyComposeRule()

    private object Offline : HttpEngine {
        override suspend fun execute(request: HttpRequest) = HttpResponse.Builder(500).build()
        override fun close() = Unit
    }

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val store = instrumentation.targetContext.dataStore
    private val account = UserPreferencesRepository(store)
    private val settings = UserSettingsRepositoryImpl(store)
    private lateinit var before: Preferences

    @Before fun logIn() = runBlocking {
        if (Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.grantRuntimePermission(
            instrumentation.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS
        )
        before = store.data.first()
        store.edit { it.clear() }
        settings.setAiringShowAdult(true)
        logInAs("9", "Tester")
    }

    @After fun restore(): Unit = runBlocking { store.updateData { before } }

    private suspend fun logInAs(id: String, name: String) {
        account.setLoggedIn()
        account.saveToken("not-a-real-token")
        account.setLoginDate()
        store.edit {
            it[stringPreferencesKey("user_name")] = name
            it[stringPreferencesKey("user_id")] = id
        }
    }

    private fun waitForText(text: String) =
        compose.waitUntil(10_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    /** Opens the app on [route] with AniList unreachable. */
    private fun openApp(route: String, test: () -> Unit) {
        val client = ApolloClient.Builder().serverUrl("https://example.test").httpEngine(Offline)
            .normalizedCache(MemoryCacheFactory(1_000_000)).build()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val settingsViewModel = SettingsViewModel(settings)
                activity.setContent {
                    MyAniTheme(settingsViewModel) {
                        AppContent(
                            WindowCompat.getInsetsController(activity.window, activity.window.decorView),
                            client, settingsViewModel, pendingDeepLinkRoute = route, onDeepLinkHandled = {}
                        )
                    }
                }
            }
            test()
        }
    }

    private fun scrollToLogOut() {
        waitForText("Settings")
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Log out"))
    }

    @Test fun loggingOutKeepsSettingsAndReturnsToHome() = openApp("settings") {
        scrollToLogOut()
        compose.onNodeWithText("Logged in as Tester").assertExists()
        compose.onNodeWithText("Log out").performClick()
        compose.onNodeWithText("Cancel").performClick()
        assertTrue(runBlocking { account.isLoggedIn() })

        compose.onNodeWithText("Log out").performClick()
        compose.onAllNodesWithText("Log out").let { it[it.fetchSemanticsNodes().lastIndex] }.performClick()
        waitForText("Sign in")
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Settings").fetchSemanticsNodes().isEmpty() }
        runBlocking {
            assertFalse(account.isLoggedIn())
            assertNull(account.getToken())
            assertEquals("only settings are left", setOf("airing_show_adult"), store.data.first().asMap().keys.map { it.name }.toSet())
            logInAs("10", "Someone else")
        }
        waitForText("Someone else")
    }

    @Test fun settingsCanBeReachedWhenTheProfileDoesNotLoad() = openApp("profile") {
        compose.waitUntil(10_000) {
            compose.onAllNodesWithContentDescription("Settings").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Settings").performClick()
        scrollToLogOut()
        compose.onNodeWithText("Log out").assertExists()
    }
}
