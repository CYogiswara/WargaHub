package org.umn.wargahub.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import org.umn.wargahub.R
import org.umn.wargahub.data.network.observeInternetConnection
import org.umn.wargahub.ui.theme.ReportStatusTone
import org.umn.wargahub.ui.theme.reportStatusColors

@Composable
internal fun rememberInternetConnectionState(): State<Boolean?> {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        observeInternetConnection(context)
    }.collectAsState(initial = null)
}

@Composable
internal fun ReportConnectionBanner(isOnline: Boolean?, modifier: Modifier = Modifier) {
    val (icon, title, description) = when (isOnline) {
        true -> Triple(
            Icons.Outlined.Wifi,
            R.string.pending_connection_online,
            R.string.pending_connection_online_description
        )
        false -> Triple(
            Icons.Outlined.WifiOff,
            R.string.pending_connection_offline,
            R.string.pending_connection_offline_description
        )
        null -> Triple(
            Icons.Outlined.HourglassEmpty,
            R.string.pending_connection_checking,
            R.string.pending_connection_checking_description
        )
    }

    ReportFlowNotice(
        icon = icon,
        title = stringResource(title),
        description = stringResource(description),
        iconTint = when (isOnline) {
            true -> reportStatusColors(ReportStatusTone.Success).content
            false -> MaterialTheme.colorScheme.error
            null -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = modifier.semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        }
    )
}
