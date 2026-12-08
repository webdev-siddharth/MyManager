package com.core2studio.mymanager.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.core2studio.mymanager.ui.components.MyManagerTopBar
import androidx.compose.ui.res.stringResource
import com.core2studio.mymanager.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GstSettingsScreen(
    gstPricingMode: String,
    gstRate: Int,
    gstType: String,
    hasGstin: Boolean,
    gstEnabled: Boolean = false,
    onSave: (gstEnabled: Boolean, pricingMode: String, rate: Int, type: String) -> Unit,
    message: String? = null,
    onClearMessage: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(gstEnabled) }
    var pricingMode by remember { mutableStateOf(gstPricingMode) }
    var rate by remember { mutableIntStateOf(gstRate) }
    var type by remember { mutableStateOf(gstType) }
    var rateExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MyManagerTopBar(
                title = stringResource(R.string.gst_settings_title),
                onBackClick = onBack
            )
        },
        snackbarHost = {
            com.core2studio.mymanager.ui.components.ErrorSnackbarHost(
                errorMessage = message,
                onDismissError = onClearMessage
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Master toggle
            SettingsCard(title = stringResource(R.string.gst_enable_title)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.gst_enable_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    androidx.compose.material3.Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it }
                    )
                }
            }

            if (!hasGstin) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.gst_gstin_required_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.gst_gstin_required_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (enabled) {
            // Section 1: GST Pricing Mode
            SettingsCard(title = stringResource(R.string.gst_pricing_mode_title)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.gst_pricing_mode_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = pricingMode == "INCLUSIVE",
                            onClick = { pricingMode = "INCLUSIVE" },
                            label = { Text(stringResource(R.string.gst_tax_inclusive)) },
                            leadingIcon = { if (pricingMode == "INCLUSIVE") Icon(androidx.compose.material.icons.Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.onPrimary) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        FilterChip(
                            selected = pricingMode == "EXCLUSIVE",
                            onClick = { pricingMode = "EXCLUSIVE" },
                            label = { Text(stringResource(R.string.gst_tax_exclusive)) },
                            leadingIcon = { if (pricingMode == "EXCLUSIVE") Icon(androidx.compose.material.icons.Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.onPrimary) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // Section 2: GST Rate
            SettingsCard(title = stringResource(R.string.gst_rate_title)) {
                ExposedDropdownMenuBox(
                    expanded = rateExpanded,
                    onExpandedChange = { rateExpanded = !rateExpanded }
                ) {
                    OutlinedTextField(
                        value = stringResource(R.string.gst_rate_percent, rate),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.gst_rate_label)) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = rateExpanded) }
                    )
                    DropdownMenu(
                        expanded = rateExpanded,
                        onDismissRequest = { rateExpanded = false }
                    ) {
                        val gstRateOptions = listOf(
                            Triple(0, stringResource(R.string.gst_rate_desc_essential), ""),
                            Triple(3, stringResource(R.string.gst_rate_desc_gold), ""),
                            Triple(5, stringResource(R.string.gst_rate_desc_daily), ""),
                            Triple(18, stringResource(R.string.gst_rate_desc_general), ""),
                            Triple(40, stringResource(R.string.gst_rate_desc_luxury), "")
                        )
                        gstRateOptions.forEach { (r, desc, _) ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(stringResource(R.string.gst_rate_percent, r))
                                        Text(
                                            desc,
                                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = { rate = r; rateExpanded = false }
                            )
                        }
                    }
                }
            }

            // Section 3: GST Type
            SettingsCard(title = stringResource(R.string.gst_type_title)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.gst_type_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = type == "CGST_SGST",
                            onClick = { type = "CGST_SGST" },
                            label = { Text(stringResource(R.string.gst_type_intra)) },
                            leadingIcon = { if (type == "CGST_SGST") Icon(androidx.compose.material.icons.Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.onPrimary) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        FilterChip(
                            selected = type == "IGST",
                            onClick = { type = "IGST" },
                            label = { Text(stringResource(R.string.gst_type_inter)) },
                            leadingIcon = { if (type == "IGST") Icon(androidx.compose.material.icons.Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.onPrimary) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Save Button
            Button(
                onClick = { onSave(enabled, pricingMode, rate, type) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.gst_save), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            HorizontalDivider()
            content()
        }
    }
}

@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit
) {
    androidx.compose.material3.DropdownMenuItem(
        onClick = onClick,
        text = text
    )
}