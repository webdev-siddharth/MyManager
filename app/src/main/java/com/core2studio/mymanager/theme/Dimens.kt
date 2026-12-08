package com.core2studio.mymanager.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing scale. Prefer these over raw dp literals so rhythm stays consistent:
 *
 * - screen gutter: [Spacing.screen] (16)
 * - gap between stacked cards/rows: [Spacing.stack] (12)
 * - gap between form fields: [Spacing.field] (12)
 * - small inline gap: [Spacing.xs] (8)
 * - micro gap (label → value): [Spacing.xxs] (4)
 */
object Spacing {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val sm: Dp = 12.dp
    val screen: Dp = 16.dp
    val md: Dp = 20.dp
    val lg: Dp = 24.dp
    val xl: Dp = 32.dp

    /** Alias for the standard gap between stacked cards/list rows. */
    val stack: Dp = sm

    /** Alias for the standard gap between form fields. */
    val field: Dp = sm
}
