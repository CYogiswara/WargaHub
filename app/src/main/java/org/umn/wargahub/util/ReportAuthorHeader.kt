package org.umn.wargahub.util

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.umn.wargahub.data.Reporter

@Composable
fun ReportAuthorHeader(
    reporter: Reporter,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 32.dp
) {
    val username = reporter.username.trim().removePrefix("@")

    val label = if (username.isNotBlank()) {
        "@$username"
    } else {
        reporter.displayName.ifBlank { "Warga" }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ProfileAvatar(
            model = reporter.pfpUrl.takeIf { it.isNotBlank() },
            contentDescription = "Foto profil ${reporter.displayName}",
            modifier = Modifier.size(avatarSize)
        )

        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}