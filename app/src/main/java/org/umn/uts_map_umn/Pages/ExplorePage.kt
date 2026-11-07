package org.umn.uts_map_umn.Pages

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.umn.uts_map_umn.data.LaporanItem
import org.umn.uts_map_umn.util.LaporanCard
import org.umn.uts_map_umn.util.CustomBottomNavigationBar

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
                    Column {
                        Text(selectedTag ?: "Explore Neighborhood", style = MaterialTheme.typography.titleLarge)
                    }
                },
                navigationIcon = {
                    if (selectedTag != null) IconButton(onClick = { clearCategory() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to categories")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = { CustomBottomNavigationBar(currentRoute, onNavigate) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                placeholder = { Text("Search reports", style = MaterialTheme.typography.bodyMedium) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Outlined.Close, "Clear search")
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
                SuggestionChip(
                    onClick = { },
                    label = { Text(selectedTag.orEmpty()) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                Text("Latest News and Alerts", style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                if (matchingReports.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No reports found for \"$selectedTag\".", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(matchingReports, key = { it.idLaporan }) { LaporanCard(it, onLaporanClick) }
                }
            } else LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categories.chunked(2), key = { it.first().tag }) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { category ->
                            val count = laporanList.count { report -> report.tags.any { it.equals(category.tag, true) } }
                            OutlinedCard(
                                onClick = { selectedTag = category.tag },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.large,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                                        contentAlignment = Alignment.Center) {
                                        Icon(category.icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text(category.tag, style = MaterialTheme.typography.titleMedium)
                                    Text("$count reports", style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                if (categories.isEmpty()) item {
                    Text("No matching categories or reports.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item { Text("Active Event Near You", style = MaterialTheme.typography.titleMedium) }
                val events = matchingReports.filter { report -> report.isActive && report.tags.any { it.equals("Event", true) } }
                if (events.isEmpty()) item {
                    Text("No active events found.", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(events, key = { "event-${it.idLaporan}" }) { report ->
                    OutlinedCard(
                        onClick = { onLaporanClick(report.idLaporan) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(model = report.imgUrl, contentDescription = null,
                                modifier = Modifier.size(56.dp).clip(MaterialTheme.shapes.small), contentScale = ContentScale.Crop)
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text("EVENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(report.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${report.location} • ${report.timestamp}", style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
