package org.umn.uts_map_umn.Pages

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.uts_map_umn.data.PendingLaporan
import org.umn.uts_map_umn.util.CustomBottomNavigationBar
import org.umn.uts_map_umn.viewmodels.LaporanViewModel
import java.util.concurrent.TimeUnit

// ─── Palet Warna Adaptif (Dark / Light) ─────────────────────
private val LightPrimaryRed = Color(0xFFA62B2B)
private val DarkPrimaryRed = Color(0xFFFF6B6B) // Warna merah lebih terang di Dark Mode agar kontras

@Composable
private fun getAdaptiveColors(isDark: Boolean = isSystemInDarkTheme()) = object {
    val primaryRed = if (isDark) DarkPrimaryRed else LightPrimaryRed
    val offlineBannerBg = if (isDark) Color(0xFF2A2B2E) else Color(0xFFEFEFF0)
    val cardBg = if (isDark) Color(0xFF1E1E22) else Color.White
    val cardBorder = if (isDark) Color(0xFF2E3036) else Color(0xFFE5E7EB)
    val dividerColor = if (isDark) Color(0xFF2E3036) else Color(0xFFE5E7EB)
    val iconBg = if (isDark) Color(0xFF382618) else Color(0xFFFFF5ED)
    val warningIcon = if (isDark) Color(0xFFFF9800) else Color(0xFFC85A17)
    val badgeBg = if (isDark) Color(0xFFE53935) else Color.Red
    val textPrimary = if (isDark) Color(0xFFF3F4F6) else Color(0xFF111827)
    val textSecondary = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val textTimestamp = if (isDark) Color(0xFF6B7280) else Color(0xFF9CA3AF)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanPage(
    currentRoute: String = "laporan",
    onNavigate: (String) -> Unit,
    onEditReport: ((PendingLaporan) -> Unit)? = null,
    viewModel: LaporanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val colors = getAdaptiveColors()

    val tabs = listOf("Laporan Pending", "Laporan Kamu")
    val pendingCount = uiState.pendingList.size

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
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary
                        )

                        // Badge Bulat Angka Laporan
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(colors.badgeBg, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pendingCount.toString(),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Tab Row ──────────────────────────────────────
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = colors.primaryRed,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        height = 2.dp,
                        color = colors.primaryRed
                    )
                },
                divider = {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.dividerColor)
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
                                fontSize = 13.sp,
                                fontWeight = if (selectedTabIndex == index) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selectedTabIndex == index) colors.textPrimary else colors.textSecondary
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Content Tab ──────────────────────────────────
            when (selectedTabIndex) {
                0 -> LaporanPendingTab(
                    pendingList = uiState.pendingList,
                    isOffline = uiState.isOffline
                )
                1 -> LaporanKamuTab(
                    laporanList = uiState.pendingList,
                    onEditClick = { laporan -> onEditReport?.invoke(laporan) }
                )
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
    isOffline: Boolean
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isOffline,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut()
        ) {
            OfflineBanner()
        }

        if (pendingList.isEmpty()) {
            PendingEmptyState()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pendingList, key = { it.localId }) { laporan ->
                    LaporanCardItem(
                        laporan = laporan,
                        showEditAction = false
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
    laporanList: List<PendingLaporan>,
    onEditClick: (PendingLaporan) -> Unit
) {
    if (laporanList.isEmpty()) {
        PendingEmptyState()
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(laporanList, key = { it.localId }) { laporan ->
                LaporanCardItem(
                    laporan = laporan,
                    showEditAction = true,
                    onEditClick = { onEditClick(laporan) }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Offline Banner
// ─────────────────────────────────────────────────────────────
@Composable
fun OfflineBanner() {
    val colors = getAdaptiveColors()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.offlineBannerBg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Menunggu koneksi...",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Laporan anda akan otomatis dikirim saat terhubung internet.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = colors.textSecondary
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Reusable Card Component
// ─────────────────────────────────────────────────────────────
@Composable
fun LaporanCardItem(
    laporan: PendingLaporan,
    showEditAction: Boolean = false,
    onEditClick: (() -> Unit)? = null
) {
    val colors = getAdaptiveColors()

    // Penentuan Ikon berdasarkan nama/judul sederhana
    val isWarning = laporan.title.contains("macet", ignoreCase = true) ||
            laporan.title.contains("perbaikan", ignoreCase = true) ||
            laporan.title.contains("kecelakaan", ignoreCase = true)

    val icon: ImageVector = if (isWarning) Icons.Outlined.Warning else Icons.Outlined.TrendingUp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Icon Lingkaran Warning/Trending
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(colors.iconBg, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.warningIcon,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Konten Teks Laporan
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = laporan.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = laporan.createdAt.toRelativeTimeString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = colors.textTimestamp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = laporan.description.ifEmpty { "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua." },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                // Tombol "Edit this report" jika di Tab Laporan Kamu
                if (showEditAction) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Edit this report",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.primaryRed,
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
fun PendingEmptyState() {
    val colors = getAdaptiveColors()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Text(
                text = "Tidak Ada Laporan",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textSecondary
            )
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