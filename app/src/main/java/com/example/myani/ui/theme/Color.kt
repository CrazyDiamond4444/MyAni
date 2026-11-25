package com.example.myani.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  ALL APP COLORS LIVE IN THIS FILE.
 *
 *  Each theme is one [AppPalette]. The palette has no default values, so if you
 *  add a color to the class you *must* give it a value in both [DarkPalette] and
 *  [LightPalette] or the app won't compile. That way the light theme can't
 *  silently fall back to Material's purple defaults again.
 *
 *  In composables:
 *   - Material roles:  MaterialTheme.colorScheme.primary, .onSurface, ...
 *   - App colors:      MaterialTheme.appColors.favorite, .scoreGood, ...
 *  Avoid Color(0x...) / Color.White in screens unless the color must be the
 *  same in both themes (e.g. text drawn on top of an image; use onImage).
 * ─────────────────────────────────────────────────────────────────────────────
 */

@Immutable
data class AppPalette(
    // ── Material roles (become MaterialTheme.colorScheme) ──────────────────
    val primary: Color,                 // buttons, accents, selected states
    val onPrimary: Color,
    val primaryContainer: Color,        // chips, unread cards, highlighted items
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,                // main text on screens (titles, labels)
    val onTertiary: Color,
    val tertiaryContainer: Color,       // dim/secondary text
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,            // main text / icons on background
    val surface: Color,
    val onSurface: Color,               // accent text (titles in blue)
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,        // muted text
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color, // default Card background
    val surfaceBright: Color,
    val surfaceDim: Color,
    val outline: Color,
    val outlineVariant: Color,          // dividers, card borders
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val inversePrimary: Color,

    // ── App-specific colors (MaterialTheme.appColors) ──────────────────────
    val app: AppColors,
)

@Immutable
data class AppColors(
    val favorite: Color,                // filled heart
    val link: Color,                    // links inside markdown text
    // Where banners (home, media details) start fading into the background, 0 = top, 1 = bottom.
    // Kept low in dark (fades into near-black nicely) and high in light so less of the image is washed white.
    val bannerFadeStart: Float,

    // Content drawn on top of images (behind a dark scrim) – same in both themes.
    val onImage: Color,
    val onImageMuted: Color,
    val onImageAccent: Color,
    val imageScrim: Color,
    val scoreStar: Color,

    // Review / discussion cards
    val cardContainer: Color,
    val cardBorder: Color,
    val cardHighlight: Color,           // ripple, avatar ring
    val textStrong: Color,
    val textNormal: Color,
    val textMuted: Color,
    val positive: Color,                // upvote, "recommended"
    val positiveContainer: Color,
    val negative: Color,                // downvote, "not recommended"
    val negativeContainer: Color,
    val liked: Color,
    val likedContainer: Color,

    // Review score text, best → worst
    val scoreExcellent: Color,
    val scoreGood: Color,
    val scoreAverage: Color,
    val scoreMixed: Color,
    val scorePoor: Color,

    // Media list status button
    val statusCurrent: Color,
    val statusPlanning: Color,
    val statusCompleted: Color,
    val statusDropped: Color,
    val statusPaused: Color,
    val statusRepeating: Color,
    val statusNone: Color,
    val statusOther: Color,

    // Icon segmented control on media details
    val segmentedContainer: Color,
    val segmentedSelected: Color,
    val onSegmented: Color,
    val onSegmentedSelected: Color,

    // Switches in settings
    val switchCheckedThumb: Color,
    val switchCheckedTrack: Color,
    val switchUncheckedThumb: Color,
    val switchUncheckedTrack: Color,
    val switchUncheckedBorder: Color,

    // Profile / staff / character screens
    val accent: Color,
    val bannerFallback: Color,
)

// ─────────────────────────────────────────────────────────────────────────────
//  DARK
// ─────────────────────────────────────────────────────────────────────────────
val DarkPalette = AppPalette(
    primary = Color(0xFFADC6FF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF213B5C),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = Color(0xFFF7D6D6),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color.White,
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color.LightGray,
    onTertiaryContainer = Color.LightGray,
    background = Color(0xFF08090A),
    onBackground = Color.White,
    surface = Color(0xFF141218),
    onSurface = Color(0xFFADC6FF),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color.LightGray,
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1B20),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
    surfaceBright = Color(0xFF3B383E),
    surfaceDim = Color(0xFF141218),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    inverseSurface = Color(0xFFE6E0E9),
    inverseOnSurface = Color(0xFF322F35),
    inversePrimary = Color(0xFF2F5AA6),
    app = AppColors(
        favorite = Color.Red,
        link = Color(0xFF8AB4F8),
        bannerFadeStart = 0.3f,
        onImage = Color.White,
        onImageMuted = Color(0xFFCAC4D0),
        onImageAccent = Color(0xFFADC6FF),
        imageScrim = Color.Black.copy(alpha = 0.7f),
        scoreStar = Color.Yellow,
        cardContainer = Color(0xFF1E1E1E),
        cardBorder = Color(0xFF2A2A2A),
        cardHighlight = Color(0xFF3A3A3A),
        textStrong = Color(0xFFE0E0E0),
        textNormal = Color(0xFFB0B0B0),
        textMuted = Color(0xFF9E9E9E),
        positive = Color(0xFF4CAF50),
        positiveContainer = Color(0xFF1B4332),
        negative = Color(0xFFFF5252),
        negativeContainer = Color(0xFF4A1A1A),
        liked = Color(0xFFFF6B6B),
        likedContainer = Color(0xFF2A1A1A),
        scoreExcellent = Color(0xFF00E5FF),
        scoreGood = Color(0xFF4CAF50),
        scoreAverage = Color(0xFFFFEB3B),
        scoreMixed = Color(0xFF9E9E9E),
        scorePoor = Color(0xFFFF5252),
        statusCurrent = Color(0xFF2F8133),
        statusPlanning = Color(0xFFC59A00),
        statusCompleted = Color.Blue,
        statusDropped = Color.Red,
        statusPaused = Color(0xFFB2C000),
        statusRepeating = Color.Magenta,
        statusNone = Color.White,
        statusOther = Color.LightGray,
        segmentedContainer = Color(0xFF2C2C2E),
        segmentedSelected = Color(0xFF7C7CF5),
        onSegmented = Color.White,
        onSegmentedSelected = Color.White,
        switchCheckedThumb = Color(0xFF302A64),
        switchCheckedTrack = Color(0xFFB4C0FF),
        switchUncheckedThumb = Color(0xFF8F8B93),
        switchUncheckedTrack = Color(0xFFE0DDE4),
        switchUncheckedBorder = Color(0xFF848087),
        accent = Color(0xFF5B8DEE),
        bannerFallback = Color(0xFF1A1A2E),
    ),
)

// ─────────────────────────────────────────────────────────────────────────────
//  LIGHT – mirrors the dark theme: near-white surfaces, the same blue accent
//  (darkened for contrast) and calm grey text.
// ─────────────────────────────────────────────────────────────────────────────
val LightPalette = AppPalette(
    primary = Color(0xFF2F5AA6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE5FF),
    onPrimaryContainer = Color(0xFF12336B),
    secondary = Color(0xFF9A5A68),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE5FF),
    onSecondaryContainer = Color(0xFF12336B),
    tertiary = Color(0xFF1A1C1E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF5B6470),
    onTertiaryContainer = Color(0xFF5B6470),
    background = Color(0xFFFBFCFE),
    onBackground = Color(0xFF1A1C1E),
    surface = Color.White,
    onSurface = Color(0xFF2F5AA6),
    surfaceVariant = Color(0xFFE3E7EF),
    onSurfaceVariant = Color(0xFF5B6470),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF5F7FB),
    surfaceContainer = Color(0xFFEFF2F8),
    surfaceContainerHigh = Color(0xFFE8ECF4),
    surfaceContainerHighest = Color(0xFFE1E6EF),
    surfaceBright = Color(0xFFFBFCFE),
    surfaceDim = Color(0xFFD9DCE2),
    outline = Color(0xFF767A83),
    outlineVariant = Color(0xFFC6CAD3),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    inverseSurface = Color(0xFF2E3135),
    inverseOnSurface = Color(0xFFEFF1F5),
    inversePrimary = Color(0xFFADC6FF),
    app = AppColors(
        favorite = Color(0xFFE53935),
        link = Color(0xFF1A56C4),
        bannerFadeStart = 0.65f,
        onImage = Color.White,
        onImageMuted = Color(0xFFCAC4D0),
        onImageAccent = Color(0xFFADC6FF),
        imageScrim = Color.Black.copy(alpha = 0.7f),
        scoreStar = Color.Yellow,
        cardContainer = Color.White,
        cardBorder = Color(0xFFE3E7EF),
        cardHighlight = Color(0xFFD5DAE3),
        textStrong = Color(0xFF1A1C1E),
        textNormal = Color(0xFF3F4650),
        textMuted = Color(0xFF6B7280),
        positive = Color(0xFF2E7D32),
        positiveContainer = Color(0xFFDDF3E1),
        negative = Color(0xFFD32F2F),
        negativeContainer = Color(0xFFFBE3E3),
        liked = Color(0xFFE53935),
        likedContainer = Color(0xFFFDE7E7),
        scoreExcellent = Color(0xFF00838F),
        scoreGood = Color(0xFF2E7D32),
        scoreAverage = Color(0xFFB28704),
        scoreMixed = Color(0xFF757575),
        scorePoor = Color(0xFFD32F2F),
        statusCurrent = Color(0xFF43A047),
        statusPlanning = Color(0xFFF2B705),
        statusCompleted = Color(0xFF3D6FD8),
        statusDropped = Color(0xFFE53935),
        statusPaused = Color(0xFFC0CA33),
        statusRepeating = Color(0xFFD63AD6),
        statusNone = Color(0xFFDCE5FF),
        statusOther = Color(0xFFE1E6EF),
        segmentedContainer = Color(0xFFE3E7EF),
        segmentedSelected = Color(0xFF6B6BE8),
        onSegmented = Color(0xFF3F4650),
        onSegmentedSelected = Color.White,
        switchCheckedThumb = Color.White,
        switchCheckedTrack = Color(0xFF2F5AA6),
        switchUncheckedThumb = Color(0xFF767A83),
        switchUncheckedTrack = Color(0xFFE3E7EF),
        switchUncheckedBorder = Color(0xFF767A83),
        accent = Color(0xFF3D6FD8),
        bannerFallback = Color(0xFF2F3A5C),
    ),
)
