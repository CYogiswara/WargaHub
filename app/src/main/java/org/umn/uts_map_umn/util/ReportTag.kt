package org.umn.uts_map_umn.util

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.umn.uts_map_umn.ui.theme.tagColors

/** Read-only category label, shared by feed cards, detail and event previews. */
@Composable
fun ReportTag(tag: String, modifier: Modifier = Modifier, label: String = tag) {
    val colors = tagColors(tag)
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.container,
        contentColor = colors.content
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
    }
}

/** Same category identity for single-select filters and multi-select form fields. */
@Composable
fun ReportTagFilter(
    tag: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val normal = tagColors(tag)
    val active = tagColors(tag, selected = true)
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        label = { Text(tag, style = MaterialTheme.typography.labelMedium) },
        leadingIcon = if (selected) ({ Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }) else null,
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, if (selected) active.container else normal.content.copy(alpha = 0.35f)),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = normal.container,
            labelColor = normal.content,
            selectedContainerColor = active.container,
            selectedLabelColor = active.content,
            selectedLeadingIconColor = active.content
        )
    )
}
