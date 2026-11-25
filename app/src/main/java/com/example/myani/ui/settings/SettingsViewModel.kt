package com.example.myani.ui.settings

import com.example.myani.data.user.datastore.BannerTextColor
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myani.data.user.datastore.UserSettingsRepository
import com.example.myani.ui.theme.ThemeManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// 2. Updated SettingsViewModel that properly handles persistence
class SettingsViewModel(
    private val userSettingsRepository: UserSettingsRepository
) : ViewModel() {

    // Observe theme from repository
    val isDarkTheme: StateFlow<Boolean> = userSettingsRepository.getThemeFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true // Default value while loading
        )

    // Home "Airing Soon" section preferences
    val airingOnlyMyList: StateFlow<Boolean> = userSettingsRepository.getAiringOnlyMyListFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val airingShowAdult: StateFlow<Boolean> = userSettingsRepository.getAiringShowAdultFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val bannerTextColor: StateFlow<BannerTextColor> = userSettingsRepository.getBannerTextColorFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BannerTextColor.AUTO)

    fun setBannerTextColor(color: BannerTextColor) {
        viewModelScope.launch { userSettingsRepository.setBannerTextColor(color) }
    }

    fun setAiringOnlyMyList(enabled: Boolean) {
        viewModelScope.launch { userSettingsRepository.setAiringOnlyMyList(enabled) }
    }

    fun setAiringShowAdult(enabled: Boolean) {
        viewModelScope.launch { userSettingsRepository.setAiringShowAdult(enabled) }
    }

    fun changeTheme(isDark: Boolean) {
        viewModelScope.launch {
            // Save to repository first
            userSettingsRepository.changeTheme(isDark)

            // Then update AppCompatDelegate
            AppCompatDelegate.setDefaultNightMode(
                if (isDark) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    // Call this when the app starts to initialize the theme
    fun initializeTheme() {
        viewModelScope.launch {
            val savedTheme = userSettingsRepository.getTheme()

            println("saved theme: $savedTheme")
            if (savedTheme != null) {
                // Apply the saved theme
                if (savedTheme)
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                else
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            // If savedTheme is null, keep the current system default
            else
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

}