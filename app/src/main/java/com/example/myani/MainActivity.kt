package com.example.myani

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.notification.NotificationChannels
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.UserSettingsRepository
import com.example.myani.data.user.datastore.UserSettingsRepositoryImpl
import com.example.myani.data.user.datastore.UserViewModel
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.data.user.query.updateViewer
import com.example.myani.navigation.AniListUrlRouter
import com.example.myani.ui.app.AppContent
import com.example.myani.ui.settings.SettingsViewModel
import com.example.myani.ui.theme.MyAniTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var settingsViewModel: SettingsViewModel
    private val viewModel: MainViewModel by viewModels()

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission is granted. Continue the action or workflow in your
                // app.
                createNotificationChannelIfLoggedIn()
            } else {
                // Explain to the user that the feature is unavailable because the
                // feature requires a permission that the user has denied. At the
                // same time, respect the user's decision. Don't link to system
                // settings in an effort to convince the user to change their
                // decision.
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleNotificationPermission()

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)

        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
        } else {
            @Suppress("DEPRECATION")
            window.setFlags(
                WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS,
                WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
            )
        }

        val userSettingsRepository = UserSettingsRepositoryImpl(dataStore)
        settingsViewModel = SettingsViewModel(userSettingsRepository)

        // Initialize theme from saved settings
        settingsViewModel.initializeTheme()

        // Handle links that launched the app from a stopped state.
        viewModel.onIntentDataReceived(intent.data) { openInBrowser(it) }

        setContent {
            Modifier.fillMaxSize()

            MyAniTheme(settingsViewModel) {
                val pendingDeepLinkRoute by viewModel.pendingDeepLinkRoute.collectAsState()
                AppContent(
                    windowInsetsController = windowInsetsController,
                    settingsViewModel = settingsViewModel,
                    pendingDeepLinkRoute = pendingDeepLinkRoute,
                    onDeepLinkHandled = viewModel::onDeepLinkHandled
                )
            }
        }

    }

    private fun handleNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // You can use the API that requires the permission.
                    createNotificationChannelIfLoggedIn()
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // In an educational UI, explain to the user why your app requires this
                    // permission for a specific feature to behave as expected, and what
                    // features are disabled if it's declined. In this UI, include a
                    // "cancel" or "no thanks" button that lets the user continue
                    // using your app without granting the permission.
//                    showInContextUI(...)
                }
                else -> {
                    // Directly ask for the permission.
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // Pre-TIRAMISU, no runtime permission needed, just create channel if logged in
            createNotificationChannelIfLoggedIn()
        }
    }

    private fun createNotificationChannelIfLoggedIn() {
        lifecycleScope.launch {
            val isLoggedIn = userPreferencesRepository.isLoggedIn()
            val token = userPreferencesRepository.getToken()
            if (isLoggedIn && !token.isNullOrBlank()) {
                createNotificationChannel()
            }
        }
    }

    private fun createNotificationChannel() {
        NotificationChannels.ensureDefaultChannel(this)
    }

    private fun openInBrowser(uri: Uri) {
        try {
            // Query browsers via a generic https URL so we resolve to a browser, not to
            // this app's own anilist.co intent filters.
            val browserPackage = packageManager
                .resolveActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")),
                    android.content.pm.PackageManager.MATCH_DEFAULT_ONLY
                )?.activityInfo?.packageName
            startActivity(
                Intent(Intent.ACTION_VIEW, uri).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    browserPackage?.let { setPackage(it) }
                }
            )
        } catch (e: Exception) {
            // No browser available; nothing else to do.
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        viewModel.onIntentDataReceived(intent.data) { openInBrowser(it) }
    }

}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userViewModel: UserViewModel,
    private val apolloClient: ApolloClient
) : ViewModel() {
    private val _pendingDeepLinkRoute = MutableStateFlow<String?>(null)
    val pendingDeepLinkRoute = _pendingDeepLinkRoute.asStateFlow()

    fun onIntentDataReceived(data: Uri?, openExternally: (Uri) -> Unit = {}) = viewModelScope.launch {
        data?.let { uri ->
            if (uri.toString().startsWith("myani://callback")) {
                val fragment = uri.fragment
                if (fragment != null && fragment.contains("access_token")) {
                    // Extract access token from fragment
                    val accessToken = fragment.substringAfter("access_token=").substringBefore("&")



                    // Store access token in SharedPreferences or use it
                    updateViewer(accessToken, userViewModel, apolloClient)
                }
            } else {
                val route = AniListUrlRouter.routeFor(uri)
                if (route != null) {
                    _pendingDeepLinkRoute.value = route
                } else {
                    // No in-app screen for this link; don't silently do nothing.
                    openExternally(uri)
                }
            }
        }
    }

    fun onDeepLinkHandled() {
        _pendingDeepLinkRoute.value = null
    }
}

//@Singleton
//class LoginRepository @Inject constructor(
//    private val userViewModel: UserViewModel
//){
//    fun parseRedirectUri(uri: Uri) {
//        val dummyUrl = Uri.parse("http://dummyurl.com?${uri.fragment}")
//        dummyUrl.getQueryParameter("access_token")?.let { token ->
//            updateViewer(token, userViewModel, apolloClient)
//        }
//    }
//}
