package com.example.myani.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.myani.ui.settings.SettingsViewModel

// Colors are defined in Color.kt; this file only wires them into MaterialTheme.

val DarkColorScheme: ColorScheme = DarkPalette.toColorScheme(dark = true)
val LightColorScheme: ColorScheme = LightPalette.toColorScheme(dark = false)

private val LocalAppColors = staticCompositionLocalOf { DarkPalette.app }

/** App-specific colors for the current theme, e.g. `MaterialTheme.appColors.favorite`. */
val MaterialTheme.appColors: AppColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColors.current

@Composable
fun MyAniTheme(
    viewModel: SettingsViewModel,
    content: @Composable () -> Unit
) {
    val darkTheme = viewModel.isDarkTheme.collectAsState().value
    val palette = if (darkTheme) DarkPalette else LightPalette

    // Status/navigation bar icons follow the app theme, not the system one.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalAppColors provides palette.app) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}

/** Shared colors for every Switch in the app. */
@Composable
fun appSwitchColors(): SwitchColors {
    val colors = MaterialTheme.appColors
    return SwitchDefaults.colors(
        checkedThumbColor = colors.switchCheckedThumb,
        checkedTrackColor = colors.switchCheckedTrack,
        checkedBorderColor = colors.switchCheckedTrack,
        checkedIconColor = Color.Transparent,
        uncheckedThumbColor = colors.switchUncheckedThumb,
        uncheckedTrackColor = colors.switchUncheckedTrack,
        uncheckedBorderColor = colors.switchUncheckedBorder,
        uncheckedIconColor = Color.Transparent,
    )
}

private fun AppPalette.toColorScheme(dark: Boolean): ColorScheme =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = primary,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = Color.Black,
        surfaceBright = surfaceBright,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceDim = surfaceDim,
    )
