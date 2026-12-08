package com.core2studio.mymanager.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Single source of truth for payment-status colors.
 * Replace scattered `when (status) { … }` blocks with this.
 */
fun statusColor(status: String): Color = when (status.uppercase()) {
    "COMPLETED" -> StatusCompleted
    "PARTIAL" -> StatusPartial
    else -> StatusPending
}

/**
 * Readable foreground for a status background. Picks ink or white by luminance
 * so every status label clears WCAG AA (4.5:1) in both themes.
 */
fun statusContentColor(background: Color): Color =
    if (background.luminance() > 0.18f) HeartwoodDarkBackground else White
