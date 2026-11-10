package org.umn.wargahub.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

internal enum class ReportStatusTone { Neutral, Progress, Success, Error }

internal data class ReportStatusColors(val container: Color, val content: Color)

private val ProgressLight = ReportStatusColors(Color(0xFFFFEBD3), Color(0xFF854109))
private val ProgressDark = ReportStatusColors(Color(0xFF472915), Color(0xFFFFB76D))
private val SuccessLight = ReportStatusColors(Color(0xFFE4F5EA), Color(0xFF176744))
private val SuccessDark = ReportStatusColors(Color(0xFF16372B), Color(0xFF8EE0B1))

@Composable
internal fun reportStatusColors(tone: ReportStatusTone): ReportStatusColors {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f

    return when (tone) {
        ReportStatusTone.Neutral -> ReportStatusColors(scheme.secondaryContainer, scheme.onSecondaryContainer)
        ReportStatusTone.Progress -> if (dark) ProgressDark else ProgressLight
        ReportStatusTone.Success -> if (dark) SuccessDark else SuccessLight
        ReportStatusTone.Error -> ReportStatusColors(scheme.errorContainer, scheme.onErrorContainer)
    }
}
