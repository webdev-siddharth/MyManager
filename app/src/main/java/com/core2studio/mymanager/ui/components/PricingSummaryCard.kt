package com.core2studio.mymanager.ui.components
import android.content.res.Configuration
import com.core2studio.mymanager.theme.AppTextStyles
import com.core2studio.mymanager.theme.HeartwoodAlpha
import com.core2studio.mymanager.theme.MyManagerTheme


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core2studio.mymanager.R
import androidx.compose.ui.res.stringResource
import java.util.Locale

@Composable
fun PricingSummaryCard(
    subtotal: Double,
    discountAmount: Double,
    taxableAmount: Double,
    totalCgst: Double,
    totalSgst: Double,
    totalIgst: Double,
    totalTax: Double,
    grandTotal: Double,
    roundedGrandTotal: Long,
    roundOffAmount: Double,
    hasGstin: Boolean,
    gstType: String,
    gstRate: Int,
    currencySymbol: String,
    discountType: String,
    discountValue: Double,
    onDiscountChange: (String, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var taxExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Subtotal
        PricingDetailRow(
            label = stringResource(R.string.pricing_subtotal_label),
            subtitle = stringResource(R.string.pricing_subtotal_subtitle),
            value = "$currencySymbol${String.format(Locale.getDefault(), "%.2f", subtotal)}"
        )

        // Discount
        DiscountRow(
            currencySymbol = currencySymbol,
            discountValue = discountValue,
            discountAmount = discountAmount,
            onDiscountChange = onDiscountChange
        )

        // Taxable Amount (GST only)
        if (hasGstin) {
            PricingDetailRow(
                label = stringResource(R.string.pricing_taxable_label),
                subtitle = if (totalTax > 0) stringResource(R.string.pricing_taxable_before_tax) else stringResource(R.string.pricing_taxable_after_discount),
                value = "$currencySymbol${String.format(Locale.getDefault(), "%.2f", taxableAmount)}"
            )
        }

        // Tax (collapsible)
        if (hasGstin && totalTax > 0) {
            TaxBreakdownCard(
                gstType = gstType,
                gstRate = gstRate,
                totalCgst = totalCgst,
                totalSgst = totalSgst,
                totalIgst = totalIgst,
                totalTax = totalTax,
                currencySymbol = currencySymbol,
                isExpanded = taxExpanded,
                onToggle = { taxExpanded = !taxExpanded }
            )
        }

        // Grand Total
        HighlightCard(
            label = stringResource(R.string.pricing_grand_total_label),
            subtitle = "",
            value = "$currencySymbol${String.format(Locale.getDefault(), "%.2f", grandTotal)}"
        )

        // Round Off
        if (roundOffAmount != 0.0) {
            RoundOffRow(
                currencySymbol = currencySymbol,
                roundOffAmount = roundOffAmount
            )
        }

        // Payable Amount
        HighlightCard(
            label = stringResource(R.string.pricing_payable_label),
            subtitle = stringResource(R.string.pricing_payable_subtitle),
            value = "$currencySymbol$roundedGrandTotal"
        )
    }
}

@Composable
private fun PricingDetailRow(
    label: String,
    subtitle: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(value, style = AppTextStyles.amountEmphasis)
        }
    }
}

@Composable
private fun DiscountRow(
    currencySymbol: String,
    discountValue: Double,
    discountAmount: Double,
    onDiscountChange: (String, Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.pricing_discount_title), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.pricing_discount_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // Stepper pill
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onDiscountChange("PERCENT", (discountValue - 1.0).coerceAtLeast(0.0)) },
                        enabled = discountValue > 0,
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.pricing_decrease_desc), modifier = Modifier.size(16.dp))
                    }
                    Text(
                        "${discountValue.toInt()}%",
                        style = AppTextStyles.valueEmphasis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(
                        onClick = { onDiscountChange("PERCENT", (discountValue + 1.0).coerceAtMost(100.0)) },
                        enabled = discountValue < 100,
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.pricing_increase_desc), modifier = Modifier.size(16.dp))
                    }
                }
            }
            if (discountAmount > 0) {
                Text(
                    "- $currencySymbol${String.format(Locale.getDefault(), "%.2f", discountAmount)}",
                    style = AppTextStyles.valueEmphasis,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun TaxBreakdownCard(
    gstType: String,
    gstRate: Int,
    totalCgst: Double,
    totalSgst: Double,
    totalIgst: Double,
    totalTax: Double,
    currencySymbol: String,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = HeartwoodAlpha.SubtleBorder))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp).clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column {
                        Text(stringResource(R.string.pricing_tax_title, gstRate), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.pricing_tax_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) stringResource(R.string.pricing_collapse_desc) else stringResource(R.string.pricing_expand_desc),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp).padding(4.dp)
                )
            }

            // Tax rows
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    HorizontalDivider()
                    if (gstType == "CGST_SGST") {
                        val halfRate = String.format(Locale.getDefault(), "%.1f", gstRate / 2.0).removeSuffix(".0")
                        TaxRow(stringResource(R.string.pricing_cgst_label, halfRate), "$currencySymbol${String.format(Locale.getDefault(), "%.2f", totalCgst)}")
                        TaxRow(stringResource(R.string.pricing_sgst_label, halfRate), "$currencySymbol${String.format(Locale.getDefault(), "%.2f", totalSgst)}")
                    } else {
                        TaxRow(stringResource(R.string.pricing_igst_label, gstRate), "$currencySymbol${String.format(Locale.getDefault(), "%.2f", totalIgst)}")
                    }
                    HorizontalDivider()
                    TaxRow(stringResource(R.string.pricing_total_tax_label), "$currencySymbol${String.format(Locale.getDefault(), "%.2f", totalTax)}", isBold = true)
                }
            }
        }
    }
}

@Composable
private fun TaxRow(label: String, value: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = if (isBold) MaterialTheme.typography.bodyMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            value,
            style = if (isBold) MaterialTheme.typography.bodyMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun HighlightCard(
    label: String,
    subtitle: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                value,
                style = AppTextStyles.amountLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun RoundOffRow(
    currencySymbol: String,
    roundOffAmount: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(stringResource(R.string.pricing_round_off_title), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.pricing_round_off_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            "${if (roundOffAmount > 0) "+" else ""}$currencySymbol${String.format(Locale.getDefault(), "%.2f", roundOffAmount)}",
            style = AppTextStyles.valueEmphasis
        )
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PricingSummaryCardPreview() {
    MyManagerTheme {
        PricingSummaryCard(
            subtotal = 10000.0,
            discountAmount = 500.0,
            taxableAmount = 9500.0,
            totalCgst = 855.0,
            totalSgst = 855.0,
            totalIgst = 0.0,
            totalTax = 1710.0,
            grandTotal = 11210.0,
            roundedGrandTotal = 11210L,
            roundOffAmount = 0.0,
            hasGstin = true,
            gstType = "CGST_SGST",
            gstRate = 18,
            currencySymbol = "₹",
            discountType = "PERCENT",
            discountValue = 5.0,
            onDiscountChange = { _, _ -> },
            modifier = Modifier.width(360.dp)
        )
    }
}
