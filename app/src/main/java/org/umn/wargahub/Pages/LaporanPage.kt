package org.umn.wargahub.Pages

import org.umn.wargahub.util.ReportTag
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.umn.wargahub.R
import org.umn.wargahub.ui.theme.ReportStatusTone
import org.umn.wargahub.ui.theme.reportStatusColors
import org.umn.wargahub.data.LaporanItem
import org.umn.wargahub.data.PendingLaporan
import org.umn.wargahub.data.SyncStatus
import org.umn.wargahub.util.CustomBottomNavigationBar
import org.umn.wargahub.util.LaporanCard
import org.umn.wargahub.util.ReportConnectionBanner
import androidx.compose.ui.platform.LocalContext
import androidx.work.WorkInfo
import org.umn.wargahub.sync.PendingReportSyncScheduler
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import org.umn.wargahub.util.rememberInternetConnectionState
import org.umn.wargahub.viewmodels.LaporanViewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanPage(
    currentRoute: String = "laporan",
    onNavigate: (String) -> Unit,
    onEditReport: ((PendingLaporan) -> Unit)? = null,
    onLaporanClick: (Int) -> Unit = {},
    userLaporanList: List<LaporanItem> = emptyList(),
    currentUserId: String? = null,
    isLoading: Boolean = false,
    onRefresh: () -> Unit = {},
    viewModel: LaporanViewModel,
    onSyncRequested: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOnline by rememberInternetConnectionState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val tabs = listOf("Laporan Pending", "Laporan Kamu")
    val myPendingReports = if (currentUserId.isNullOrBlank()) {
        emptyList()
    } else {
        uiState.pendingList.filter { report ->
            report.userId == currentUserId
        }
    }

    val pendingCount = myPendingReports.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tabs[selectedTabIndex],
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (selectedTabIndex == 0 && pendingCount > 0) {
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) {
                                Text(
                                    text = pendingCount.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            CustomBottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = onNavigate
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // ── Tab Row ──────────────────────────────────────
                 TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            height = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    divider = {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selectedTabIndex == index)
                                        MaterialTheme.colorScheme.onSurface
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ── Content Tab ──────────────────────────────────
                when (selectedTabIndex) {
                    0 -> {
                        ReportConnectionBanner(
                            isOnline = isOnline,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        )
                        val error = uiState.errorMessage
                        if (error != null) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        } else {
                            LaporanPendingTab(
                                pendingList = myPendingReports,
                                isOffline = isOnline == false,
                                onSync = { laporan -> onSyncRequested(laporan.submissionId) }
                            )
                        }
                    }
                    1 -> LaporanKamuTab(
                        userLaporanList = userLaporanList,
                        currentUserId = currentUserId,
                        onLaporanClick = onLaporanClick
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Tab 1: Laporan Pending
// ─────────────────────────────────────────────────────────────
@Composable
fun LaporanPendingTab(
    pendingList: List<PendingLaporan>,
    isOffline: Boolean,
    onSync: (PendingLaporan) -> Unit
) {
    val context = LocalContext.current.applicationContext
    Column(modifier = Modifier.fillMaxSize()) {
        if (pendingList.isEmpty()) {
            PendingEmptyState(
                title = stringResource(R.string.pending_empty_title),
                description = stringResource(R.string.pending_empty_description)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pendingList, key = { it.localId }) { laporan ->

                    val workInfos by remember(context, laporan.submissionId) {
                        PendingReportSyncScheduler.observeWork(context, laporan.submissionId)
                    }.collectAsState(initial = null)

                    val activeWork = workInfos?.firstOrNull { !it.state.isFinished }

                    val hasSucceeded = workInfos?.any {
                        it.state == WorkInfo.State.SUCCEEDED
                    } == true

                    val waitingForAccount = laporan.syncStatus == SyncStatus.WAITING_AUTH

                    val canRetry = workInfos != null &&
                            activeWork == null &&
                            !hasSucceeded &&
                            !waitingForAccount

                    val showStatusLabel = waitingForAccount ||
                            !isOffline ||
                            activeWork == null ||
                            activeWork.state == WorkInfo.State.RUNNING

                    val statusLabel = when {
                        waitingForAccount && laporan.userId.isNullOrBlank() ->
                            R.string.pending_status_missing_owner
                        waitingForAccount ->
                            R.string.pending_status_waiting_account
                        workInfos == null -> R.string.pending_status_checking
                        activeWork?.state == WorkInfo.State.RUNNING -> R.string.pending_status_sending
                        activeWork != null && activeWork.runAttemptCount > 0 ->
                            R.string.pending_status_retry_scheduled
                        activeWork != null -> R.string.pending_status_scheduled
                        hasSucceeded -> R.string.pending_status_sent
                        laporan.syncStatus == SyncStatus.FAILED ||
                            workInfos?.any { it.state == WorkInfo.State.FAILED } == true ->
                            R.string.pending_status_failed
                        else -> R.string.pending_status_not_scheduled
                    }

                    LaporanCardItem(
                        laporan = laporan,
                        footer = if (showStatusLabel) {
                            {
                                PendingDeliveryFooter(
                                    statusLabel = statusLabel,
                                    errorMessage = laporan.lastError.takeIf {
                                        canRetry || waitingForAccount
                                    },
                                    onRetry = if (canRetry) ({ onSync(laporan) }) else null
                                )
                            }
                        } else null
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Tab 2: Laporan Kamu
// ─────────────────────────────────────────────────────────────
@Composable
fun LaporanKamuTab(
    userLaporanList: List<LaporanItem>,
    currentUserId: String? = null,
    onLaporanClick: (Int) -> Unit = {}
) {
    val myReports = if (currentUserId.isNullOrBlank()) {
        emptyList()
    } else {
        userLaporanList.filter { report ->
            report.userId == currentUserId
        }
    }

    if (myReports.isEmpty()) {
        PendingEmptyState(
            title = "Belum Ada Laporan",
            description = "Laporan yang Anda publikasikan akan muncul di sini."
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(myReports, key = { it.idLaporan }) { laporan ->
                LaporanCard(
                    laporan = laporan,
                    onClick = { onLaporanClick(laporan.idLaporan) }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Report delivery status
// ─────────────────────────────────────────────────────────────
@Composable
private fun PendingDeliveryFooter(
    statusLabel: Int,
    errorMessage: String?,
    onRetry: (() -> Unit)?
) {
    val tone = when (statusLabel) {
        R.string.pending_status_sending,
        R.string.pending_status_retry_scheduled,
        R.string.pending_status_scheduled -> ReportStatusTone.Progress
        R.string.pending_status_sent -> ReportStatusTone.Success
        R.string.pending_status_failed,
        R.string.pending_status_not_scheduled -> ReportStatusTone.Error
        else -> ReportStatusTone.Neutral
    }
    val colors = reportStatusColors(tone)
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.container,
        contentColor = colors.content
    ) {
        Text(
            text = stringResource(statusLabel),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
    if (onRetry != null) {
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.pending_retry_action))
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Reusable Card Component
// ─────────────────────────────────────────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaporanCardItem(
    laporan: PendingLaporan,
    showEditAction: Boolean = false,
    onEditClick: (() -> Unit)? = null,
    footer: @Composable (() -> Unit)? = null
) {
    val isWarning = laporan.title.contains("macet", ignoreCase = true) ||
            laporan.title.contains("perbaikan", ignoreCase = true) ||
            laporan.title.contains("kecelakaan", ignoreCase = true)

    val icon: ImageVector = if (isWarning) Icons.Outlined.Warning else Icons.Outlined.TrendingUp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                MaterialTheme.shapes.large
            ),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Ikon lingkaran kategori laporan
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Konten teks laporan
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = laporan.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = laporan.createdAt.toRelativeTimeString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = laporan.description.ifEmpty { "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua." },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                if (laporan.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        laporan.tags.forEach { tag -> ReportTag(tag) }
                    }
                }

                if (footer != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    footer()
                }

                // Tombol edit laporan (hanya di tab Laporan Kamu)
                if (showEditAction) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Edit this report",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onEditClick?.invoke() }
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Empty State Component
// ─────────────────────────────────────────────────────────────
@Composable
fun PendingEmptyState(title: String = "Tidak Ada Laporan", description: String? = null) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Helper Relative Time
// ─────────────────────────────────────────────────────────────
private fun Long.toRelativeTimeString(): String {
    val diffMs = System.currentTimeMillis() - this
    return when {
        diffMs < TimeUnit.MINUTES.toMillis(1) -> "baru saja"
        diffMs < TimeUnit.HOURS.toMillis(1) -> {
            val mins = TimeUnit.MILLISECONDS.toMinutes(diffMs)
            "${mins}m ago"
        }
        diffMs < TimeUnit.DAYS.toMillis(1) -> {
            val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
            "${hours}h ago"
        }
        else -> {
            val days = TimeUnit.MILLISECONDS.toDays(diffMs)
            "${days}d ago"
        }
    }
}
