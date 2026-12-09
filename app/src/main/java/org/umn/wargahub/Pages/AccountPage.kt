package org.umn.wargahub.Pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.umn.wargahub.util.CustomBottomNavigationBar
import org.umn.wargahub.util.ReportTag
import org.umn.wargahub.data.UserProfile
import org.umn.wargahub.viewmodels.AccountUiState
import org.umn.wargahub.data.AccountReportsSummary
import org.umn.wargahub.data.LaporanItem
import org.umn.wargahub.util.ReportLocationText
import org.umn.wargahub.util.ReportUploadTimeText
import java.util.Locale
import org.umn.wargahub.util.ProfileAvatar

import androidx.compose.material3.pulltorefresh.PullToRefreshBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountPage(
    currentRoute: String = "account",
    onNavigate: (String) -> Unit,
    uiState: AccountUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit = onRetry,
    onEditProfile: () -> Unit
) {
    val profile = uiState.profile
    val username = profile?.username?.takeIf { it.isNotBlank() }

    val summary = uiState.reportsSummary
        ?.takeIf { it.userId == uiState.userId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = username?.let { "@$it" } ?: "Akun",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    TextButton(
                        onClick = {
                            onNavigate(
                                if (uiState.userId != null) {
                                    "manage_account"
                                } else {
                                    "auth_introduction"
                                }
                            )
                        },
                        enabled = !uiState.isInitializing
                    ) {
                        Text(
                            if (uiState.userId != null) "Kelola akun"
                            else "Masuk"
                        )
                    }

                    if (profile != null && summary != null) {
                        Column(
                            modifier = Modifier.padding(end = 16.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Text(
                                    text = "${summary.reportsLastSevenDays} BARU",
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 4.dp
                                    ),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }

                            Text(
                                text = "7 hari terakhir",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            CustomBottomNavigationBar(currentRoute, onNavigate)
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading || uiState.isReportsLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            when {
                uiState.isInitializing -> {
                    item {
                        AccountStatusCard(
                            title = "Memuat sesi akun",
                            message = "Mohon tunggu sebentar.",
                            isLoading = true
                        )
                    }
                }

                uiState.userId == null &&
                        uiState.errorMessage == null -> {
                    item {
                        AccountStatusCard(
                            title = "Selamat datang di WargaHub",
                            message =
                                "Masuk untuk melihat profil dan kontribusimu.",
                            actionLabel = "Masuk atau daftar",
                            onAction = { onNavigate("auth") }
                        )
                    }
                }

                profile != null -> {
                    if (uiState.isLoading) {
                        item {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    uiState.errorMessage?.let { message ->
                        item {
                            AccountStatusCard(
                                title = "Profil belum diperbarui",
                                message = message,
                                actionLabel = "Coba lagi",
                                onAction = onRetry
                            )
                        }
                    }

                    item(key = "identity") {
                        AccountIdentity(profile)
                    }

                    if (uiState.isProfileFromCache) {
                        item(key = "profile-cache-label") {
                            Text(
                                text = "Profil tersimpan di perangkat",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    item(key = "edit-profile") {
                        OutlinedButton(
                            onClick = onEditProfile,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.extraLarge
                        ) {
                            Text("Edit profil")
                        }
                    }

                    item(key = "location") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = profile.location
                                        ?.takeIf { it.isNotBlank() }
                                        ?: "Lokasi belum diatur",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    if (uiState.isReportsLoading) {
                        item(key = "reports-loading") {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    uiState.reportsErrorMessage?.let { message ->
                        item(key = "reports-error") {
                            AccountStatusCard(
                                title = "Laporan belum diperbarui",
                                message = message,
                                actionLabel = "Coba lagi",
                                onAction = onRetry
                            )
                        }
                    }

                    if (summary != null) {
                        item(key = "contributions") {
                            AccountContributions(summary)
                        }

                        item(key = "latest-heading") {
                            Text(
                                text = "Laporan terbaru",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        if (summary.latestReports.isEmpty()) {
                            item(key = "latest-empty") {
                                Text(
                                    text = "Belum ada laporan yang dipublikasikan.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(
                            items = summary.latestReports,
                            key = { "account-report-${it.idLaporan}" }
                        ) { report ->
                            AccountLatestReport(report)
                        }
                    }
                }

                uiState.isLoading -> {
                    item {
                        AccountStatusCard(
                            title = "Memuat profil",
                            message = "Mengambil informasi akunmu.",
                            isLoading = true
                        )
                    }
                }

                else -> {
                    item {
                        AccountStatusCard(
                            title = "Profil belum tersedia",
                            message = uiState.errorMessage
                                ?: "Informasi profil belum dapat ditampilkan.",
                            actionLabel = "Coba lagi",
                            onAction = onRetry
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
private fun AccountIdentity(profile: UserProfile) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileAvatar(
            model = profile.avatarUrl?.takeIf { it.isNotBlank() },
            contentDescription = "Foto profil ${profile.displayName}",
            modifier = Modifier.size(72.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = profile.username
                    ?.takeIf { it.isNotBlank() }
                    ?.let { "@$it" }
                    ?: "Username belum diatur",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AccountContributions(summary: AccountReportsSummary) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Kontribusi kamu",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Informasi yang kamu bagikan untuk lingkungan sekitar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AccountStat(
                    value = String.format(
                        Locale.forLanguageTag("id-ID"),
                        "%,d",
                        summary.totalReports
                    ),
                    label = "Laporan dipublikasikan",
                    icon = Icons.Outlined.Description,
                    modifier = Modifier.weight(1f)
                )

                AccountStat(
                    value = String.format(
                        Locale.forLanguageTag("id-ID"),
                        "%,d",
                        summary.totalLikes
                    ),
                    label = "Vote diterima",
                    icon = Icons.Outlined.ThumbUp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AccountStat(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountLatestReport(report: LaporanItem) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (report.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    report.tags.forEach { tag ->
                        ReportTag(tag)
                    }
                }
            }

            Text(
                text = report.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            ReportLocationText(
                latitude = report.latitude,
                longitude = report.longitude,
                savedLocation = report.location
            )

            ReportUploadTimeText(
                createdAt = report.createdAt,
                fallbackTimestamp = report.timestamp
            )
        }
    }
}

@Composable
private fun AccountStatusCard(
    title: String,
    message: String,
    isLoading: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}
