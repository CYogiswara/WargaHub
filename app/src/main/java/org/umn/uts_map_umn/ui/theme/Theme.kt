package org.umn.uts_map_umn.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = MaroonPrimaryDark,
    onPrimary = OnMaroonPrimaryDark,
    primaryContainer = MaroonPrimaryContainerDark,
    onPrimaryContainer = OnMaroonPrimaryContainerDark,
    secondary = NeutralSecondary,
    onSecondary = OnNeutralSecondary,
    secondaryContainer = NeutralSecondaryContainer,
    onSecondaryContainer = OnNeutralSecondaryContainer,
    tertiary = AccentTertiary,
    onTertiary = OnAccentTertiary,
    background = BackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    outline = OutlineDark,
    error = ErrorRed,
    onError = OnErrorRed,
)

private val LightColorScheme = lightColorScheme(
    primary = MaroonPrimary,
    onPrimary = OnMaroonPrimary,
    primaryContainer = MaroonPrimaryContainer,
    onPrimaryContainer = OnMaroonPrimaryContainer,
    secondary = NeutralSecondary,
    onSecondary = OnNeutralSecondary,
    secondaryContainer = NeutralSecondaryContainer,
    onSecondaryContainer = OnNeutralSecondaryContainer,
    tertiary = AccentTertiary,
    onTertiary = OnAccentTertiary,
    background = BackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    outline = OutlineLight,
    error = ErrorRed,
    onError = OnErrorRed,
)

@Composable
fun UtsmapumnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamicColor default to false so the app uses the custom Maroon theme defined in Theme.kt
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content,
    )
}
