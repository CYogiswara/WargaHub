package org.umn.uts_map_umn.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.util.Locale

/** Shared category tones. Keep label/background pairs together for consistent contrast. */
@Immutable
data class TagColors(val container: Color, val content: Color)

@Immutable
private data class TagTone(
    val lightContent: Color,
    val lightContainer: Color,
    val darkContent: Color,
    val darkContainer: Color
)

private val categoryTones = mapOf(
    "traffic" to TagTone(Color(0xFF245DA8), Color(0xFFE8F0FC), Color(0xFFA8C9FF), Color(0xFF192F4C)),
    "accident" to TagTone(Color(0xFFAC2834), Color(0xFFFBECEE), Color(0xFFFFB2B9), Color(0xFF462027)),
    "crime" to TagTone(Color(0xFF7040A0), Color(0xFFF1EBFA), Color(0xFFD6B5F7), Color(0xFF342342)),
    "lost items" to TagTone(Color(0xFF875600), Color(0xFFFFF2D7), Color(0xFFF0CF85), Color(0xFF3C3019)),
    "event" to TagTone(Color(0xFF176B52), Color(0xFFE5F4EC), Color(0xFF99DBC2), Color(0xFF19392F)),
    "weather" to TagTone(Color(0xFF08667D), Color(0xFFE4F3F8), Color(0xFF94D5E8), Color(0xFF173540)),
    "trend" to TagTone(Color(0xFFA34519), Color(0xFFFFEDE2), Color(0xFFFFBC99), Color(0xFF462B1E))
)

/** Unknown tags and All Alerts deliberately retain the app's neutral styling. */
@Composable
fun tagColors(tag: String, selected: Boolean = false): TagColors {
    val scheme = MaterialTheme.colorScheme
    val key = tag.trim().removePrefix("#").trim().lowercase(Locale.ROOT)
    val tone = categoryTones[key]
    if (tone == null) return if (selected) {
        TagColors(scheme.primaryContainer, scheme.onPrimaryContainer)
    } else {
        TagColors(scheme.secondaryContainer, scheme.onSecondaryContainer)
    }
    val dark = scheme.background.luminance() < 0.5f
    val background = if (dark) tone.darkContainer else tone.lightContainer
    val foreground = if (dark) tone.darkContent else tone.lightContent
    return if (selected) TagColors(foreground, background) else TagColors(background, foreground)
}
