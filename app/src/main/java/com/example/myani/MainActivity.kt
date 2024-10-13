package com.example.myani

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.user.datastore.UserViewModel
import com.example.myani.data.user.query.updateViewer
import com.example.myani.ui.app.AppContent
import com.example.myani.ui.theme.MyAniTheme
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)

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

        setContent {
            Modifier.fillMaxSize()

            MyAniTheme {
                AppContent(windowInsetsController)
            }
        }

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
        println(data)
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
