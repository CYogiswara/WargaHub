package org.umn.wargahub.util

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.umn.wargahub.data.LaporanItem
import androidx.compose.material3.HorizontalDivider

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaporanCard(
    laporan: LaporanItem,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick(laporan.idLaporan) },
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            ReportAuthorHeader(
                reporter = laporan.reporter,
                avatarSize = 36.dp,
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                )
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            if (laporan.imgUrl.isNotEmpty()) {
                AsyncImage(
                    model = laporan.imgUrl,
                    contentDescription = laporan.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop,
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = laporan.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                ReportLocationText(
                    latitude = laporan.latitude,
                    longitude = laporan.longitude,
                    savedLocation = laporan.location,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(4.dp))

                ReportUploadTimeText(
                    createdAt = laporan.createdAt,
                    fallbackTimestamp = laporan.timestamp
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (laporan.description.isNotEmpty()) {
                    Text(
                        text = laporan.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (laporan.tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        laporan.tags.forEach { tag -> ReportTag(tag, label = "#$tag") }
                    }
                }
            }
        }
    }
}
