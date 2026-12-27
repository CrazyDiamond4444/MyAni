package com.example.myani.data.user.datastore

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ViewerInformationQuery
import com.example.myani.data.user.LoginManager
import com.example.myani.data.user.tokenmanage.TokenViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@HiltViewModel
class UserViewModel @Inject constructor(private val repository: UserPreferencesRepository) : ViewModel() {

    /** Survives Activity recreation (rotation, theme change), so those don't refetch the viewer. */
    var viewerRefreshed = false

    private var hasSeenToken = false
    private var lastToken: String? = null

    /** True when [token] differs from the one passed last time; false on the first call. */
    fun accountChanged(token: String?): Boolean {
        val changed = hasSeenToken && token != lastToken
        hasSeenToken = true
        lastToken = token
        return changed
    }

    fun saveViewerData(
        jsonString: ViewerInformationQuery.Data?,
        accessToken: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            viewModelScope.launch {

                repository.setLoggedIn()
                repository.saveToken(accessToken)
                repository.setLoginDate()

                repository.saveViewer(jsonString)




//                val loginManager = LoginManager(context)

//                loginManager.setLoggedIn(true)
//                tokenViewModel.updateToken(accessToken)
//                tokenViewModel.saveToken()
            }
        }
    }

    fun saveViewerData(
        jsonString: ViewerInformationQuery.Data?,
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            viewModelScope.launch {
                // The user may have logged out while this was loading.
                if (repository.isLoggedIn()) repository.saveViewer(jsonString)
            }
        }
    }

    fun clearViewerData() {
        viewModelScope.launch {
            repository.clearViewer()
        }
    }
}
class UserViewModelFactory(private val userRepository: UserPreferencesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}