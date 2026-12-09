package org.umn.wargahub.Pages

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.umn.wargahub.R
import org.umn.wargahub.data.LaporanItem
import org.umn.wargahub.ui.theme.AppThemeMode
import org.umn.wargahub.util.CustomBottomNavigationBar
import org.umn.wargahub.util.LaporanCard
import org.umn.wargahub.util.ReportsMapPreview
import org.umn.wargahub.util.ReportFlowNotice
import org.umn.wargahub.util.ReportTagFilter
import org.umn.wargahub.util.SettingsSlider
import java.util.Calendar

private fun getGreetingPrefix(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..24 -> "Good Evening"
        else -> "Good Night"
    }
}

private fun getTimeOfDayIcon(): ImageVector {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> Icons.Outlined.WbTwilight
        in 12..16 -> Icons.Outlined.WbSunny
        in 17..24 -> Icons.Outlined.NightsStay
        else -> Icons.Outlined.NightsStay
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    laporanList: List<LaporanItem>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    currentRoute: String = "homepage",
    username: String? = null,
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    likedReportIds: Set<Int> = emptySet(),
    onLikeClick: ((Int) -> Unit)? = null,
    onNavigate: (String) -> Unit,
    onLaporanClick: (Int) -> Unit
) {
    var selectedTag by remember { mutableStateOf("All Alerts") }
    val tags = listOf("All Alerts", "Traffic", "Lost Items", "Accident", "Crime", "Weather", "Event")
    var isSettingsOpen by remember { mutableStateOf(false) }

    val filteredList = remember(selectedTag, laporanList) {
        if (selectedTag == "All Alerts") {
            laporanList
        } else {
            laporanList.filter { item ->
                item.tags.any { tag -> tag.equals(selectedTag, ignoreCase = true) }
            }
        }
    }

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 40
        }
    }

    val displayName = username
        ?.trim()
        ?.split(Regex("\\s+"))
        ?.firstOrNull { it.isNotBlank() && it.length <= 6 }
    val greetingText = if (displayName != null) {
        "${getGreetingPrefix()}, $displayName"
    } else {
        "${getGreetingPrefix()}, Warga!"
    }

    val newestReportId = filteredList.firstOrNull()?.idLaporan
    var lastTopReportId by rememberSaveable(selectedTag) {
        mutableStateOf<Int?>(null)
    }

    LaunchedEffect(selectedTag, newestReportId) {
        if (newestReportId != null && newestReportId != lastTopReportId) {
            listState.requestScrollToItem(0)
            lastTopReportId = newestReportId
        }
    }

    val latestSectionTitle = if (selectedTag == "All Alerts" || selectedTag == "All") {
        "See Latest Reports"
    } else {
        "Latest $selectedTag Reports"
    }

    val topBarContainerColor = if (isScrolled) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        AnimatedContent(
                            targetState = isScrolled,
                            label = "TitleScrollTransition"
                        ) { scrolled ->
                            if (scrolled) {
                                // Scrolled state: 1 icon (Bell) + WargaHub text
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Notifications",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "WargaHub",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            } else {
                                // Greetings state: 1 icon (Sun/Moon) + Greetings text (NO Bell icon)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = getTimeOfDayIcon(),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = greetingText,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { onNavigate("account") }) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Profile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { isSettingsOpen = true }) {
                            Icon(
                                imageVector = Icons.Outlined.GridView,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarContainerColor,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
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
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "reports_map_preview") {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Peta laporan",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            ReportsMapPreview(
                                reports = laporanList,
                                onOpenMap = { onNavigate("reports_map") },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // ── 2. Latest Reports Section Header ───────
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Column {
                            Text(
                                text = latestSectionTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            // Tag Selector Bar right below section title
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                tags.forEach { tag ->
                                    ReportTagFilter(
                                        tag = tag,
                                        selected = selectedTag == tag,
                                        onClick = { selectedTag = tag }
                                    )
                                }
                            }
                        }
                    }

                    // ── 3. Latest Reports Feed ──────────────────
                    if (errorMessage != null && laporanList.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                ReportFlowNotice(
                                    icon = Icons.Outlined.CloudOff,
                                    title = stringResource(R.string.feed_unavailable_title),
                                    description = stringResource(R.string.feed_unavailable_description)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(onClick = onRefresh) { Text("Coba lagi") }
                            }
                        }
                    } else if (filteredList.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!isLoading) {
                                    Text(
                                        text = if (laporanList.isEmpty()) "No reports yet."
                                        else "No reports found for \"$selectedTag\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredList, key = { it.idLaporan }) { laporan ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                LaporanCard(
                                    laporan = laporan,
                                    onClick = { id -> onLaporanClick(id) },
                                    isLiked = likedReportIds.contains(laporan.idLaporan),
                                    onLikeClick = onLikeClick
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Settings Side Drawer Overlay (Refactored to SettingsSlider.kt) ──────
        SettingsSlider(
            isOpen = isSettingsOpen,
            currentThemeMode = currentThemeMode,
            onThemeModeChange = onThemeModeChange,
            onDismiss = { isSettingsOpen = false }
        )
    }
}
