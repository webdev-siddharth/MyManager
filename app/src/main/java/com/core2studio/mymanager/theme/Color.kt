package com.core2studio.mymanager.theme

import androidx.compose.ui.graphics.Color

// Heartwood — light mode
val HeartwoodBackground = Color(0xFFE9DCC0)
val HeartwoodSurface = Color(0xFFFBF7EE)
val HeartwoodPrimary = Color(0xFFA85D18)
val HeartwoodSecondary = Color(0xFF4F7A5C)
val HeartwoodTextPrimary = Color(0xFF241A0F)
val HeartwoodTextMuted = Color(0xFF6B5A3E)
val HeartwoodBorder = Color(0xFFDDCDA8)

val White = Color(0xFFFFFFFF)
val ErrorRed = Color(0xFFE74C3C)

// Heartwood — light mode containers
val HeartwoodPrimaryContainer = Color(0xFFF2E0C4)
val HeartwoodSecondaryContainer = Color(0xFFDCE7DE)
val HeartwoodOnSecondaryContainer = Color(0xFF1F3427)
val HeartwoodTertiary = Color(0xFFC97A2E)
val HeartwoodSurfaceContainerLowest = Color(0xFFFFFDF8)
val HeartwoodSurfaceContainerLow = Color(0xFFF5EFE1)
val HeartwoodSurfaceContainerHigh = Color(0xFFF1EADB)
val HeartwoodSurfaceContainerHighest = Color(0xFFEDE4D2)
val HeartwoodInversePrimary = Color(0xFFF0D4A8)

// Heartwood — dark mode
val HeartwoodDarkBackground = Color(0xFF170F0A)
val HeartwoodDarkSurface = Color(0xFF211611)
val HeartwoodDarkPrimary = Color(0xFFD98A33)
val HeartwoodDarkSecondary = Color(0xFF7FA383)
val HeartwoodDarkTextPrimary = Color(0xFFEDE6DC)
val HeartwoodDarkTextMuted = Color(0xFF9C8B7A)
val HeartwoodDarkBorder = Color(0xFF34241C)
val DarkError = Color(0xFFFF6B5B)

// Heartwood — dark mode containers
val HeartwoodDarkPrimaryContainer = Color(0xFF4A3018)
val HeartwoodDarkOnPrimaryContainer = Color(0xFFF0D4A8)
val HeartwoodDarkSecondaryContainer = Color(0xFF37473D)
val HeartwoodDarkOnSecondaryContainer = Color(0xFFC8DCCB)
val HeartwoodDarkSurfaceContainerLowest = Color(0xFF1B120C)
val HeartwoodDarkSurfaceContainerLow = Color(0xFF1D140E)
val HeartwoodDarkSurfaceContainerHigh = Color(0xFF271C15)
val HeartwoodDarkSurfaceContainerHighest = Color(0xFF2E211A)

// Semantic payment-status tokens (same in both modes — meaning must stay clear)
val StatusPending = Color(0xFFD32F2F)
val StatusPartial = Color(0xFFF57C00)
val StatusCompleted = Color(0xFF2E7D32)

/**
 * Shared alpha values for tinted surfaces. Use these instead of scattering
 * `copy(alpha = 0.xf)` literals through screens and components.
 */
object HeartwoodAlpha {
    /** Icon chip / badge background tint on primary (SectionCard, AccountMenuItemCard). */
    const val IconChip = 0.15f

    /** Selected method / row tint. */
    const val Selected = 0.1f

    /** Danger zone card container. */
    const val DangerContainer = 0.08f

    /** Emphasised-but-quiet border (tax breakdown card). */
    const val SubtleBorder = 0.3f

    /** Disabled button / icon container. */
    const val Disabled = 0.12f

    /** Hairline divider / separator tint on `outlineVariant`. */
    const val Hairline = 0.5f
}
