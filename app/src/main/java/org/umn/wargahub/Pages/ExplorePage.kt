package org.umn.wargahub.Pages

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.umn.wargahub.data.LaporanItem
import org.umn.wargahub.ui.theme.tagColors
import org.umn.wargahub.util.CustomBottomNavigationBar
import org.umn.wargahub.util.LaporanCard
import org.umn.wargahub.util.ReportTag
import org.umn.wargahub.util.ReportTagFilter

private data class ExploreCategory(val tag: String, val icon: ImageVector)

private val exploreCategories = listOf(
    ExploreCategory("Traffic", Icons.Outlined.DirectionsCar),
    ExploreCategory("Accident", Icons.Outlined.Warning),
    ExploreCategory("Crime", Icons.Outlined.Shield),
    ExploreCategory("Lost Items", Icons.Outlined.Inventory2),
    ExploreCategory("Event", Icons.Outlined.CalendarMonth),
    ExploreCategory("Weather", Icons.Outlined.Thunderstorm)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorePage(
    laporanList: List<LaporanItem>,
    isLoading: Boolean = false,
    onRefresh: () -> Unit = {},
    currentRoute: String = "explore",
    onNavigate: (String) -> Unit,
    onLaporanClick: (Int) -> Unit
) {
    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val query = searchQuery.trim()

    // Read the current list directly so newly submitted reports are included.
    val matchingReports = laporanList.filter { report ->
        (selectedTag == null || report.tags.any { it.equals(selectedTag, true) }) &&
            (query.isBlank() || (listOf(report.title, report.location, report.description) + report.tags)
                .any { it.contains(query, true) })
    }

    val categories = exploreCategories.filter { category ->
        query.isBlank() || category.tag.contains(query, true) ||
            matchingReports.any { report -> report.tags.any { it.equals(category.tag, true) } }
    }

    fun clearCategory() {
        selectedTag = null
        searchQuery = ""
    }

    BackHandler(enabled = selectedTag != null) { clearCategory() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedTag ?: "Explore Neighborhood",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (selectedTag != null) {
                        IconButton(onClick = { clearCategory() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to categories")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = { CustomBottomNavigationBar(currentRoute, onNavigate) }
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
                // Search Input with 16dp horizontal, 8dp vertical padding (8pt grid)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text("Search reports", style = MaterialTheme.typography.bodyMedium) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.secondaryContainer,
                        focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                )

                if (selectedTag != null) {
                    ReportTagFilter(
                        tag = selectedTag.orEmpty(),
                        selected = true,
                        onClick = { clearCategory() },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    Text(
                        text = "Latest News and Alerts",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    if (matchingReports.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No reports found for \"$selectedTag\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(matchingReports, key = { it.idLaporan }) { report ->
                                LaporanCard(laporan = report, onClick = onLaporanClick)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Category Cards 2-Column Grid (Gestalt Similarity & Common Region)
                        items(categories.chunked(2), key = { it.first().tag }) { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                row.forEach { category ->
                                    val categoryColors = tagColors(category.tag)
                                    val count = laporanList.count { report ->
                                        report.tags.any { it.equals(category.tag, true) }
                                    }
                                    OutlinedCard(
                                        onClick = { selectedTag = category.tag },
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.large,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        colors = CardDefaults.outlinedCardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .background(categoryColors.container, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = category.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp),
                                                    tint = categoryColors.content
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                text = category.tag,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "$count reports",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                if (row.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        if (categories.isEmpty()) {
                            item {
                                Text(
                                    text = "No matching categories found.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }

                        // Section: Active Events Near You (Gestalt Proximity & Continuity)
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Active Events Near You",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        val events = matchingReports.filter { report ->
                            report.isActive && report.tags.any { it.equals("Event", true) }
                        }

                        if (events.isEmpty()) {
                            item {
                                Text(
                                    text = "No active events found nearby.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        } else {
                            items(events, key = { "event-${it.idLaporan}" }) { report ->
                                OutlinedCard(
                                    onClick = { onLaporanClick(report.idLaporan) },
                                    shape = MaterialTheme.shapes.large,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    colors = CardDefaults.outlinedCardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = report.imgUrl,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(MaterialTheme.shapes.medium),
                                            contentScale = ContentScale.Crop
                                        )
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(start = 16.dp)
                                        ) {
                                            ReportTag("Event", label = "EVENT")
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = report.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${report.location} • ${report.timestamp}",
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
