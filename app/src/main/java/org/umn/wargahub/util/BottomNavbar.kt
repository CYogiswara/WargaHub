package org.umn.wargahub.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class BottomNavbar(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    Home("homepage", "Home", Icons.Outlined.Home),
    Explore("explore", "Explore", Icons.Outlined.GridView),
    Add("add_laporan", "add laporan", Icons.Default.Add),
    Laporan("laporan", "Laporan", Icons.Outlined.Description),
    Account("account", "Akun", Icons.Outlined.Person)
}

@Composable
fun CustomBottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                ambientColor = MaterialTheme.colorScheme.onSurface,
                spotColor = MaterialTheme.colorScheme.onSurface
            ),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
                .height(72.dp)
                .padding(horizontal = 8.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavbar.entries.forEach { item ->
                val isSelected = currentRoute == item.route

                if (item == BottomNavbar.Add) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics { contentDescription = "Tambah laporan" }
                            .clickable(role = Role.Button) { onNavigate(item.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = CircleShape,
                                    ambientColor = MaterialTheme.colorScheme.onSurface,
                                    spotColor = MaterialTheme.colorScheme.onSurface
                                )
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            ReportUploadMark()
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = { if (!isSelected) onNavigate(item.route) }
                            )
                            .padding(vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (isSelected)
                                MaterialTheme.colorScheme.onSurface
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.title,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected)
                                MaterialTheme.colorScheme.onSurface
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportUploadMark() {
    val foreground = MaterialTheme.colorScheme.onPrimary
    val bracketColor = foreground.copy(alpha = 0.7f)
    Canvas(Modifier.size(width = 31.dp, height = 27.5.dp)) {
        val stroke = 3.6.dp.toPx()
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, bracket: Boolean = true) {
            drawLine(
                color = if (bracket) bracketColor else foreground,
                start = Offset(size.width * x1, size.height * y1),
                end = Offset(size.width * x2, size.height * y2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
        // Rounded brackets framing the report's exclamation mark.
        line(0.08f, 0.13f, 0.19f, 0.13f)
        line(0.08f, 0.13f, 0.08f, 0.87f)
        line(0.08f, 0.87f, 0.19f, 0.87f)
        line(0.81f, 0.13f, 0.92f, 0.13f)
        line(0.92f, 0.13f, 0.92f, 0.87f)
        line(0.81f, 0.87f, 0.92f, 0.87f)
        line(0.5f, 0.13f, 0.5f, 0.55f, bracket = false)
        line(0.5f, 0.78f, 0.5f, 0.87f, bracket = false)
    }
}
