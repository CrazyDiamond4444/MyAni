    package com.example.myani.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

@Stable
@Composable
fun isDark(): ColorScheme {
    return if (isSystemInDarkTheme()) {
        DarkColorScheme
    } else {
        LightColorScheme
    }
}