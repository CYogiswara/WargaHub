package org.umn.uts_map_umn.Pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PrimaryDarkRed = Color(0xFFA32A2A)
private val LightBgColor = Color(0xFFF9FAFB)
private val BorderColor = Color(0xFFE5E7EB)
private val LocationIconBg = Color(0xFFFDF2E9)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddLaporanScreen(
    onBackClicked: () -> Unit,
    onOpenCamera: () -> Unit,
    onAddLaporan: (title: String, location: String, tags: List<String>, imgUrl: String, description: String) -> Unit
) {
    //State Field
    var title by rememberSaveable() { mutableStateOf("") }
    var location by rememberSaveable() { mutableStateOf("") }
    var description by rememberSaveable() { mutableStateOf("") }
    var selectedImgUrl by rememberSaveable() { mutableStateOf("") } // Dapat diisi URL / Path hasil pick gambar
    var selectedTags by rememberSaveable() { mutableStateOf(setOf("Traffic")) } // Default terpilih sesuai gambar

    //Daftar Tag Pilihan
    val availableTags = listOf("Trend", "Lost Items", "Traffic", "Accident", "Crime", "Weather", "Event")

    Scaffold(
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {

            //Back
            IconButton(
                onClick = onBackClicked,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF808080), shape = CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            //Title
            Text(
                text = "Posting Laporan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(20.dp))

            //Upload Media Box (Dotted Border)
            val stroke = Stroke(
                width = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .drawWithContent {
                        drawContent()
                        drawRoundRect(
                            color = Color(0xFFD1D5DB),
                            style = stroke,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                        )
                    }
                    .clickable {
                        onOpenCamera()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add Photo or Video Evidence",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color(0xFF4B5563)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap to browse files",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            //Title Input
            Text(
                text = "Title",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = {
                    Text(
                        "What is happening? E.g., 'Flooded street on Maple'",
                        fontSize = 13.sp,
                        color = Color.LightGray
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = LightBgColor,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = BorderColor,
                    focusedBorderColor = PrimaryDarkRed
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            //Incident Location Input
            Text(
                text = "Incident Location",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    placeholder = {
                        Text(
                            "Detecting location...",
                            fontSize = 13.sp,
                            color = Color.LightGray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = LightBgColor,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = BorderColor,
                        focusedBorderColor = PrimaryDarkRed
                    ),
                    singleLine = true
                )

                //GPS / Map Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(LocationIconBg, RoundedCornerShape(10.dp))
                        .clickable { /* INI NANTI BUAT GPS */ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Detect Location",
                        tint = PrimaryDarkRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            //Select Tags (Multi-select)
            Text(
                text = "Select Tags (Multi-select)",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableTags.forEach { tag ->
                    val isSelected = selectedTags.contains(tag)
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) PrimaryDarkRed else Color.White,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) PrimaryDarkRed else BorderColor,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selectedTags = if (isSelected) {
                                    selectedTags - tag
                                } else {
                                    selectedTags + tag
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tag,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) Color.White else Color(0xFF374151)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            //Detailed Description
            Text(
                text = "Detailed Description",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = {
                    Text(
                        "Explain the situation. Include scope, alternative routes or safety hazards...",
                        fontSize = 13.sp,
                        color = Color.LightGray
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = LightBgColor,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = BorderColor,
                    focusedBorderColor = PrimaryDarkRed
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            //Submit Button
            Button(
                onClick = {
                    if (title.isNotEmpty()) {
                        onAddLaporan(
                            title,
                            location,
                            selectedTags.toList(),
                            selectedImgUrl,
                            description
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryDarkRed),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(
                    text = "Publish Community Alert",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}