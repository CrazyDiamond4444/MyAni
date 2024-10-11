package com.example.myani.data.user.tokenmanage

import android.content.Context
import android.content.SharedPreferences

object TokenManager {
    private const val PREF_NAME = "token_prefs"
    private const val ACCESS_TOKEN = "access_token"

    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveToken(context: Context, token: String) {
        val sharedPreferences = getSharedPreferences(context)
        sharedPreferences.edit().putString(ACCESS_TOKEN, token).apply()
    }

    fun getToken(context: Context): String? {
        val sharedPreferences = getSharedPreferences(context)
        return sharedPreferences.getString(ACCESS_TOKEN, null)
    }

    fun deleteToken(context: Context) {
        val sharedPreferences = getSharedPreferences(context)
        sharedPreferences.edit().remove(ACCESS_TOKEN).apply()
    }
}