package org.umn.uts_map_umn.Pages

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch
import org.umn.uts_map_umn.configs.ReportModel
import org.umn.uts_map_umn.configs.supabase
import org.umn.uts_map_umn.ui.theme.UtsmapumnTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostingLaporanScreen(
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // State loading & error
    var isLoading by remember { mutableStateOf(false) }

    // Form States
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf("Traffic")) }

    // Colors from Theme defined in Theme.kt
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainerColor = MaterialTheme.colorScheme.onPrimaryContainer
    val backgroundColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val outlineColor = MaterialTheme.colorScheme.outline

    val availableTags = listOf(
        "Trend", "Lost Items", "Traffic",
        "Accident", "Crime", "Weather", "Event",
    )

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surfaceColor)
                    .statusBarsPadding() // <-- Fix: Pushes content down past the Android status bar
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                // Back Button
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(outlineColor.copy(alpha = 0.2f)),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = onSurfaceColor,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Page Title
                Text(
                    text = "Posting Laporan",
                    style = MaterialTheme.typography.titleLarge,
                    color = onSurfaceColor,
                )
            }
        },
        containerColor = backgroundColor
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // IMAGE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .border(
                        width = 1.dp,
                        color = outlineColor.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .clickable { /* Pick Image/Video */ },
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Upload",
                        tint = outlineColor,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add Photo or Video Evidence",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceColor,
                    )
                    Text(
                        text = "Tap to browse files",
                        style = MaterialTheme.typography.bodySmall,
                        color = outlineColor,
                    )
                }
            }

            // TITLE
            Column {
                Text(
                    text = "Title",
                    style = MaterialTheme.typography.titleMedium,
                    color = onSurfaceColor,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = {
                        Text(
                            text = "What is happening? E.g., 'Flooded street on Maple'",
                            style = MaterialTheme.typography.bodyMedium,
                            color = outlineColor,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = outlineColor.copy(alpha = 0.4f),
                        focusedTextColor = onSurfaceColor,
                        unfocusedTextColor = onSurfaceColor,
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor,
                    ),
                    singleLine = true,
                )
            }

            // FORM LOCATION
            Column {
                Text(
                    text = "Incident Location",
                    style = MaterialTheme.typography.titleMedium,
                    color = onSurfaceColor,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        placeholder = {
                            Text(
                                text = "Detecting location...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = outlineColor,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Location Pin",
                                tint = outlineColor,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = outlineColor.copy(alpha = 0.4f),
                            focusedTextColor = onSurfaceColor,
                            unfocusedTextColor = onSurfaceColor,
                            focusedContainerColor = surfaceColor,
                            unfocusedContainerColor = surfaceColor,
                        ),
                        singleLine = true,
                    )

                    // TOMBOL GPS
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(primaryContainerColor)
                            .clickable { /* Open Map */ },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Pick Location",
                            tint = onPrimaryContainerColor,
                        )
                    }
                }
            }

            // TAGS
            Column {
                Text(
                    text = "Select Tags (Multi-select)",
                    style = MaterialTheme.typography.titleMedium,
                    color = onSurfaceColor,
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    availableTags.forEach { tag ->
                        val isSelected = selectedTags.contains(tag)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) primaryColor else surfaceColor)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primaryColor else outlineColor.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(20.dp),
                                )
                                .clickable {
                                    selectedTags = if (isSelected) {
                                        selectedTags - tag
                                    } else {
                                        selectedTags + tag
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) onPrimaryColor else onSurfaceColor,
                            )
                        }
                    }
                }
            }

            // DESCRIPTION
            Column {
                Text(
                    text = "Detailed Description",
                    style = MaterialTheme.typography.titleMedium,
                    color = onSurfaceColor,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = {
                        Text(
                            text = "Explain the situation. Include scope, alternative routes or safety hazards...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = outlineColor,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = outlineColor.copy(alpha = 0.4f),
                        focusedTextColor = onSurfaceColor,
                        unfocusedTextColor = onSurfaceColor,
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // SUBMIT
            Button(
                onClick = {
                    if (title.isBlank() || description.isBlank()) {
                        Toast.makeText(context, "Judul dan deskripsi wajib diisi!", Toast.LENGTH_SHORT).show()
                    } else {
                        coroutineScope.launch {
                            isLoading = true
                            try {
                                // Data baru disimpan disini sebelum dikirim ke supabase
                                val newReport = ReportModel(
                                    userId = null, // masih null soalnya blom bikin login
                                    title = title,
                                    description = description,
                                    locationName = location.ifBlank { null },
                                    latitude = -6.2572, // Dummy GPS
                                    longitude = 106.6183,
                                    tags = selectedTags.toList(),
                                    mediaUrl = null, //Ntar kyknya harus ganti karna make foto dari upload hp
                                    mediaType = "image",
                                )

                                // Kirim datanya ke supabase
                                supabase.postgrest["reports"].insert(newReport)

                                Toast.makeText(context, "Laporan berhasil dipublikasikan!", Toast.LENGTH_LONG).show()
                                onBackClick() // balik ke home
                            } catch (e: Exception) {
                                Toast.makeText(context, "Gagal mengirim: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryColor,
                    contentColor = onPrimaryColor,
                ),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = onPrimaryColor,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = "Publish Community Alert",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PostingLaporanScreenPreview() {
    UtsmapumnTheme {
        PostingLaporanScreen()
    }
}
