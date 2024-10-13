package com.example.myani.data.user.tokenmanage

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.Provides
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject


@SuppressLint("StaticFieldLeak")
class TokenViewModel (private val context: Context) : ViewModel() {

    private var currentToken: String? = null

    init {
        currentToken = TokenManager.getToken(context)
    }

    fun updateToken(newToken: String) {
        currentToken = newToken
    }

    fun saveToken() {
        currentToken?.let {
            TokenManager.saveToken(context, it)
        }
    }

    fun logout() {
        TokenManager.deleteToken(context)
        currentToken = null
    }

    fun getCurrentToken(): String? {
        return currentToken
    }
}
