package com.example.myani.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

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
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    /*
    val colors = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }
    */

    val colors = DarkColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}