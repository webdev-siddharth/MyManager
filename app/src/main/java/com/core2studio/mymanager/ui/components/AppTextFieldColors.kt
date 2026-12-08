package com.core2studio.mymanager.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable

/**
 * The app's standard OutlinedTextField colors: primary focus ring and cursor,
 * neutral outline at rest, primary label when focused.
 *
 * Use instead of repeating the same `OutlinedTextFieldDefaults.colors(…)` block
 * at every call site. For read-only/disabled fields that need custom disabled
 * colors, keep configuring `OutlinedTextFieldDefaults.colors(…)` directly.
 */
@Composable
fun appTextFieldColors(): TextFieldColors {
    val scheme = MaterialTheme.colorScheme
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = scheme.primary,
        unfocusedBorderColor = scheme.outline,
        cursorColor = scheme.primary,
        focusedLabelColor = scheme.primary
    )
}
