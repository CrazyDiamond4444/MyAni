package com.example.myani.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import com.example.myani.ui.settings.SettingsViewModel

val DarkColorScheme = darkColorScheme(
    primary = darkButtonColor,
    primaryContainer = darkBlueContainer,
    onPrimaryContainer = darkOnBlueContainer,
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
    primary = lightBlueAccent,
    onPrimary = Color.White,
    primaryContainer = lightBlueContainer,
    onPrimaryContainer = lightOnBlueContainer,

    secondary = lightRose,
    onSecondary = Color.White,

    tertiary = lightMainText,
    onTertiary = Color.White,
    tertiaryContainer = lightMutedText,
    onTertiaryContainer = lightMutedText,

    background = lightBackground,
    onBackground = lightMainText,

    surface = lightSurface,
    onSurface = lightBlueAccent,
    surfaceVariant = lightSurfaceVariant,
    onSurfaceVariant = lightMutedText,
    surfaceContainerLow = lightSurfaceContainerLow,
    surfaceContainer = lightSurfaceContainer,
    surfaceContainerHigh = lightSurfaceContainerHigh,

    outline = lightOutline,
    outlineVariant = lightOutlineVariant,

    scrim = Color.Black,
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