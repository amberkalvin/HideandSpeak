package com.hideandspeak.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val SpotifyColorScheme = darkColorScheme(
    primary = SpotifyPrimary, onPrimary = SpotifyOnPrimary,
    primaryContainer = SpotifySurfaceVariant, onPrimaryContainer = SpotifyOnSurface,
    secondary = SpotifyPrimary, onSecondary = SpotifyOnPrimary,
    secondaryContainer = SpotifySurfaceVariant, onSecondaryContainer = SpotifyOnSurface,
    background = SpotifyBackground, surface = SpotifySurface,
    onBackground = SpotifyOnBackground, onSurface = SpotifyOnSurface,
    surfaceVariant = SpotifySurfaceVariant, onSurfaceVariant = SpotifyOnSurfaceVariant,
    error = SpotifyError
)

private val OceanColorScheme = darkColorScheme(
    primary = OceanPrimary, onPrimary = OceanOnPrimary,
    primaryContainer = OceanSurfaceVariant, onPrimaryContainer = OceanOnSurface,
    secondary = OceanPrimary, onSecondary = OceanOnPrimary,
    secondaryContainer = OceanSurfaceVariant, onSecondaryContainer = OceanOnSurface,
    background = OceanBackground, surface = OceanSurface,
    onBackground = OceanOnBackground, onSurface = OceanOnSurface,
    surfaceVariant = OceanSurfaceVariant, onSurfaceVariant = OceanOnSurfaceVariant,
    error = OceanError
)

private val MidnightColorScheme = darkColorScheme(
    primary = MidnightPrimary, onPrimary = MidnightOnPrimary,
    primaryContainer = MidnightSurfaceVariant, onPrimaryContainer = MidnightOnSurface,
    secondary = MidnightPrimary, onSecondary = MidnightOnPrimary,
    secondaryContainer = MidnightSurfaceVariant, onSecondaryContainer = MidnightOnSurface,
    background = MidnightBackground, surface = MidnightSurface,
    onBackground = MidnightOnBackground, onSurface = MidnightOnSurface,
    surfaceVariant = MidnightSurfaceVariant, onSurfaceVariant = MidnightOnSurfaceVariant,
    error = MidnightError
)

private val SunsetColorScheme = darkColorScheme(
    primary = SunsetPrimary, onPrimary = SunsetOnPrimary,
    primaryContainer = SunsetSurfaceVariant, onPrimaryContainer = SunsetOnSurface,
    secondary = SunsetPrimary, onSecondary = SunsetOnPrimary,
    secondaryContainer = SunsetSurfaceVariant, onSecondaryContainer = SunsetOnSurface,
    background = SunsetBackground, surface = SunsetSurface,
    onBackground = SunsetOnBackground, onSurface = SunsetOnSurface,
    surfaceVariant = SunsetSurfaceVariant, onSurfaceVariant = SunsetOnSurfaceVariant,
    error = SunsetError
)

private val PurpleColorScheme = darkColorScheme(
    primary = PurplePrimary, onPrimary = PurpleOnPrimary,
    primaryContainer = PurpleSurfaceVariant, onPrimaryContainer = PurpleOnSurface,
    secondary = PurplePrimary, onSecondary = PurpleOnPrimary,
    secondaryContainer = PurpleSurfaceVariant, onSecondaryContainer = PurpleOnSurface,
    background = PurpleBackground, surface = PurpleSurface,
    onBackground = PurpleOnBackground, onSurface = PurpleOnSurface,
    surfaceVariant = PurpleSurfaceVariant, onSurfaceVariant = PurpleOnSurfaceVariant,
    error = PurpleError
)

private val MonochromeLightColorScheme = lightColorScheme(
    primary = LightPrimary, onPrimary = LightOnPrimary,
    primaryContainer = LightSurfaceVariant, onPrimaryContainer = LightOnSurface,
    secondary = LightPrimary, onSecondary = LightOnPrimary,
    secondaryContainer = LightSurfaceVariant, onSecondaryContainer = LightOnSurface,
    background = LightBackground, surface = LightSurface,
    onBackground = LightOnBackground, onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant, onSurfaceVariant = LightOnSurfaceVariant,
    error = LightError
)

@Composable
fun HideAndSpeakTheme(
    themeName: String = "Ocean Blue",
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeName) {
        "Midnight Blue" -> MidnightColorScheme
        "Sunset Orange" -> SunsetColorScheme
        "Deep Purple" -> PurpleColorScheme
        "Light Monochrome" -> MonochromeLightColorScheme
        "Spotify Dark" -> SpotifyColorScheme
        else -> OceanColorScheme
    }
    
    val isLight = themeName == "Light Monochrome"
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = isLight
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
