package com.example.myani.ui.theme

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myani.data.user.datastore.UserSettingsRepository
import com.example.myani.ui.settings.SettingsViewModel

private var containerColor = Color(0xFFFFFBFE)

val DarkColorScheme = darkColorScheme(
    primary = darkButtonColor,
    secondary = PurpleGrey80,
    tertiary = darkThemeText,
    tertiaryContainer = darkThemeTagContainer,
    onTertiaryContainer = darkThemeTagContainer,
    onBackground = Color.White,
    onSurface = darkThemeSecondaryText,
    background = backgroundColor,

)

val LightColorScheme = lightColorScheme(
    primary = containerColor,
    secondary = Color.White,
    tertiary = lightThemeText,
    tertiaryContainer = Color.DarkGray,
    onTertiaryContainer = lightThemeTagContainer,

    background = containerColor,
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    scrim = Color.White,
    onBackground = Color.Black,
    onSurface = Color.DarkGray,

)

@Composable
fun MyAniTheme(
    viewModel: SettingsViewModel,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    // Observe theme changes from our ThemeManager
    val darkTheme by viewModel.isDarkTheme.collectAsState()

    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}