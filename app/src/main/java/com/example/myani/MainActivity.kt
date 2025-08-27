package com.example.myani

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.user.datastore.UserSettingsRepository
import com.example.myani.data.user.datastore.UserSettingsRepositoryImpl
import com.example.myani.data.user.datastore.UserViewModel
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.data.user.query.updateViewer
import com.example.myani.ui.app.AppContent
import com.example.myani.ui.settings.SettingsViewModel
import com.example.myani.ui.theme.MyAniTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var settingsViewModel: SettingsViewModel
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createNotificationChannel()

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

        setContent {
            Modifier.fillMaxSize()

            MyAniTheme(settingsViewModel) {
                AppContent(windowInsetsController, settingsViewModel)
            }
        }

    }

    private fun createNotificationChannel() {
        val name = "Default Channel"
        val descriptionText = "Channel for app notifications"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel("default_channel", name, importance).apply {
            description = descriptionText
        }

        val notificationManager: NotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        viewModel.onIntentDataReceived(intent.data)
    }

}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userViewModel: UserViewModel,
    private val apolloClient: ApolloClient
) : ViewModel() {
    fun onIntentDataReceived(data: Uri?) = viewModelScope.launch {
        data?.let { uri ->
            if (uri.toString().startsWith("myani://callback")) {
                val fragment = uri.fragment
                if (fragment != null && fragment.contains("access_token")) {
                    // Extract access token from fragment
                    val accessToken = fragment.substringAfter("access_token=").substringBefore("&")



                    // Store access token in SharedPreferences or use it
                    updateViewer(accessToken, userViewModel, apolloClient)
                }
            }
        }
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
