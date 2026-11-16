package org.umn.wargahub.Pages

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import kotlinx.coroutines.delay
import org.umn.wargahub.R
import org.umn.wargahub.data.LaporanItem
import org.umn.wargahub.data.Reporter
import org.umn.wargahub.ui.theme.AppThemeMode
import org.umn.wargahub.util.CustomBottomNavigationBar
import org.umn.wargahub.util.LaporanCard
import org.umn.wargahub.util.ReportFlowNotice
import org.umn.wargahub.util.ReportTagFilter
import org.umn.wargahub.util.SettingsSlider
import org.umn.wargahub.util.TrendingCard
import java.util.Calendar
import kotlin.math.abs

private fun getGreetingPrefix(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..20 -> "Good Evening"
        else -> "Good Night"
    }
}

private fun getTimeOfDayIcon(): ImageVector {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> Icons.Outlined.WbTwilight
        in 12..16 -> Icons.Outlined.WbSunny
        in 17..20 -> Icons.Outlined.WbTwilight
        else -> Icons.Outlined.NightsStay
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    laporanList: List<LaporanItem>,
    reporterList: List<Reporter>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    currentRoute: String = "homepage",
    username: String? = "User",
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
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

    val trendingList = remember(laporanList) { laporanList.take(4) }

    val listState = rememberLazyListState()
    val trendingListState = rememberLazyListState()

    // Custom SnapLayoutInfoProvider that snaps items strictly to the left edge / start padding
    val snapLayoutInfoProvider = remember(trendingListState) {
        object : SnapLayoutInfoProvider {
            override fun calculateSnapOffset(velocity: Float): Float {
                val layoutInfo = trendingListState.layoutInfo
                val visibleItems = layoutInfo.visibleItemsInfo
                if (visibleItems.isEmpty()) return 0f
                val startPadding = layoutInfo.beforeContentPadding
                val closestItem = visibleItems.minByOrNull {
                    abs(it.offset - startPadding)
                } ?: visibleItems.first()
                return (closestItem.offset - startPadding).toFloat()
            }
        }
    }
    val snapFlingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider)

    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 40
        }
    }

    val displayUsername = username?.takeIf { it.isNotBlank() } ?: "User"
    val greetingText = "${getGreetingPrefix()}, $displayUsername"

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

    // Auto-scroll for Trending Carousel every 8 seconds, resumes after user drags and snaps left
    LaunchedEffect(trendingList) {
        if (trendingList.size > 1) {
            while (true) {
                delay(8000L)
                if (!trendingListState.isScrollInProgress) {
                    val nextIndex = (trendingListState.firstVisibleItemIndex + 1) % trendingList.size
                    trendingListState.animateScrollToItem(nextIndex)
                }
            }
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
                    // ── 1. Trending Section ─────────────────────
                    if (trendingList.isNotEmpty()) {
                        item {
                            Column {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Trending Near You",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                LazyRow(
                                    state = trendingListState,
                                    flingBehavior = snapFlingBehavior,
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(trendingList, key = { it.idLaporan }) { item ->
                                        TrendingCard(
                                            laporan = item,
                                            onClick = { id -> onLaporanClick(id) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }

                    // ── 2. Latest Reports Section Header ───────
                    item {
                        Spacer(modifier = Modifier.height(20.dp))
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
                                    onClick = { id -> onLaporanClick(id) }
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
