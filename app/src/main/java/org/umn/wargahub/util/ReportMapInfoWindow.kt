package org.umn.wargahub.util

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import org.umn.wargahub.data.Reporter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportMapInfoWindow(
    reporter: Reporter,
    title: String,
    latitude: Double,
    longitude: Double,
    locationName: String,
    tags: List<String>,
    timestamp: String,
    onOpenGoogleMaps: () -> Unit,
    onOpenReport: (() -> Unit)? = null,
    showVotePlaceholder: Boolean = false
) {

    val panelColor = MaterialTheme.colorScheme.surfaceContainer

    Column(
        modifier = Modifier.width(280.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = panelColor,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                ReportAuthorHeader(
                    reporter = reporter,
                    avatarSize = 28.dp
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                ReportLocationText(
                    latitude = latitude,
                    longitude = longitude,
                    savedLocation = locationName,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3
                )

                if (tags.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tags.forEach { tag ->
                            ReportTag(
                                tag = tag,
                                label = tag.uppercase()
                            )
                        }
                    }
                }

                ReportUploadTimeText(
                    createdAt = timestamp,
                    fallbackTimestamp = timestamp
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                if (showVotePlaceholder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vote laporan", style = MaterialTheme.typography.labelLarge)
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            shape = MaterialTheme.shapes.extraLarge
                        ) {
                            Icon(Icons.Outlined.ThumbUp, contentDescription = null,
                                modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Segera hadir", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (onOpenReport != null) {
                    OutlinedButton(
                        onClick = onOpenReport,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Text(
                            text = "Buka laporan",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Button(
                    onClick = onOpenGoogleMaps,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Text(
                        text = "Buka di Google Maps",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Canvas(
            modifier = Modifier
                .width(18.dp)
                .height(9.dp)
        ) {
            val pointer = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2f, size.height)
                close()
            }

            drawPath(
                path = pointer,
                color = panelColor
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}
