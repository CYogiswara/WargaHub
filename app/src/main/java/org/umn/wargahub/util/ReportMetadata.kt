package org.umn.wargahub.util

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import org.umn.wargahub.data.ReportLocationResolver

/** Formats server creation time in the device time zone, preserving legacy date labels. */
fun formatReportUploadTime(
    createdAt: String?,
    fallbackTimestamp: String = "",
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.forLanguageTag("id-ID")
): String {
    val raw = createdAt?.takeIf(String::isNotBlank) ?: return fallbackTimestamp
    return try {
        OffsetDateTime.parse(raw)
            .atZoneSameInstant(zoneId)
            .format(DateTimeFormatter.ofPattern("d MMM yyyy • HH:mm z", locale))
    } catch (_: DateTimeParseException) {
        fallbackTimestamp.ifBlank { raw }
    }
}

@Composable
fun ReportLocationText(
    latitude: Double?,
    longitude: Double?,
    savedLocation: String = "",
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    maxLines: Int = 2
) {
    val context = LocalContext.current.applicationContext
    val locale = Locale.getDefault()
    val parts = savedLocation.split(',')
    val containsCoordinates = parts.size == 2 &&
        parts.all { it.trim().toDoubleOrNull() != null }
    val fallback = savedLocation.trim().takeIf { it.isNotBlank() && !containsCoordinates }
        ?: "Nama wilayah belum tersedia"

    val areaName by produceState(
        initialValue = fallback,
        key1 = latitude to longitude,
        key2 = savedLocation,
        key3 = locale.toLanguageTag()
    ) {
        value = fallback
        value = ReportLocationResolver.resolve(context, latitude, longitude, locale) ?: fallback
    }

    Text(
        text = areaName,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun ReportUploadTimeText(
    createdAt: String?,
    fallbackTimestamp: String = "",
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val zoneId = ZoneId.systemDefault()
    val label = remember(createdAt, fallbackTimestamp, zoneId) {
        formatReportUploadTime(createdAt, fallbackTimestamp, zoneId)
    }
    if (label.isNotBlank()) {
        Text(text = label, modifier = modifier, style = style, color = color)
    }
}
