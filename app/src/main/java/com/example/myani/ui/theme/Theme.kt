package com.example.myani.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import com.example.myani.ui.settings.SettingsViewModel

private var containerColor = Color(0xFFFFFBFE)

val DarkColorScheme = darkColorScheme(
    primary = darkButtonColor,
    secondary = PurpleGrey80,
    tertiary = darkThemeText,
    tertiaryContainer = darkThemeTagContainer,
    onTertiaryContainer = darkThemeTagContainer,
    onBackground = Color.White,
    onSurface = LightBlue,
    onSurfaceVariant = Color.LightGray,
    background = backgroundColor
)

val LightColorScheme = lightColorScheme(
    primary = containerColor,
    secondary = Color.White,
    tertiary = lightThemeText,
    tertiaryContainer = lightThemeTagContainer,
    onTertiaryContainer = lightThemeTagContainer,

    background = containerColor,
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    scrim = Color.White,
    onBackground = Color.Black,
    onSurface = DarkBlue,

)

@Composable
fun MyAniTheme(
    viewModel: SettingsViewModel,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {

    val darkTheme = viewModel.isDarkTheme.collectAsState()

    val colorScheme = when (darkTheme.value) {
        true -> DarkColorScheme
        false -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}