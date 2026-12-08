package com.core2studio.mymanager.ui.components

import android.content.res.Configuration
import com.core2studio.mymanager.theme.AppTextStyles
import com.core2studio.mymanager.theme.MyManagerTheme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core2studio.mymanager.theme.HeartwoodAlpha
import com.core2studio.mymanager.theme.statusColor
import com.core2studio.mymanager.theme.statusContentColor
import com.core2studio.mymanager.R
import androidx.compose.ui.res.stringResource
import java.util.Locale

@Composable
fun PaymentSection(
    status: String,
    onStatusChange: (String) -> Unit,
    paidAmount: Double,
    onPaidAmountChange: (Double) -> Unit,
    paymentMethod: String,
    onPaymentMethodChange: (String) -> Unit,
    referenceNumber: String,
    onReferenceChange: (String) -> Unit,
    grandTotal: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val isPaidEditable = status == "PARTIAL"

    var rawPaidText by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Payment Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(stringResource(R.string.payment_status_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.payment_status_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statusOptions = listOf("PENDING", "PARTIAL", "COMPLETED").map { it to statusColor(it) }
                    statusOptions.forEach { (key, color) ->
                        StatusCard(
                            label = key,
                            isSelected = status == key,
                            selectedColor = color,
                            onClick = { onStatusChange(key) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Paid Amount
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(stringResource(R.string.payment_paid_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.payment_paid_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                // Custom boxed field with currency prefix cell
                val borderColor = if (isPaidEditable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            currencySymbol,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                        BasicTextField(
                        value = rawPaidText,
                        onValueChange = { newText ->
                            if (isPaidEditable) {
                                val parsed = newText.toDoubleOrNull()
                                when {
                                    newText.isEmpty() || newText == "." -> {
                                        rawPaidText = newText
                                        onPaidAmountChange(0.0)
                                    }
                                    parsed != null && (grandTotal <= 0.0 || parsed < grandTotal) -> {
                                        rawPaidText = newText
                                        onPaidAmountChange(parsed)
                                    }
                                    // Reject input that would reach or exceed the payable amount
                                }
                            }
                        },
                        enabled = isPaidEditable,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 12.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = if (isPaidEditable) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxHeight(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (rawPaidText.isEmpty()) {
                                    Text(
                                        "0.00",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    if (!isPaidEditable) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = stringResource(R.string.payment_amount_locked_desc),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
        }

        // Payment Method
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(stringResource(R.string.payment_method_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.payment_method_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val methods = listOf(
                        Triple("Cash", Icons.Filled.AttachMoney, stringResource(R.string.payment_method_cash)),
                        Triple("UPI", Icons.Filled.AccountBalance, stringResource(R.string.payment_method_upi)),
                        Triple("Card", Icons.Filled.CreditCard, stringResource(R.string.payment_method_card)),
                        Triple("Bank Transfer", Icons.Filled.Business, stringResource(R.string.payment_method_bank)),
                        Triple("Other", Icons.Filled.MoreHoriz, stringResource(R.string.payment_method_other))
                    )
                    methods.forEach { (key, icon, shortLabel) ->
                        MethodCard(
                            label = shortLabel,
                            icon = icon,
                            isSelected = paymentMethod == key,
                            onClick = { onPaymentMethodChange(key) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Transaction Reference (conditional for non-Cash)
        AnimatedVisibility(visible = paymentMethod != "Cash") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(stringResource(R.string.payment_txn_title), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.payment_txn_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = referenceNumber,
                        onValueChange = onReferenceChange,
                        placeholder = { Text(stringResource(R.string.payment_txn_placeholder)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        colors = appTextFieldColors()
                    )
                }
            }
        }
    }

    // Status-driven paid-amount display + validation
    DisposableEffect(status, grandTotal) {
        when (status) {
            "PENDING" -> {
                rawPaidText = "0.00"
                if (paidAmount != 0.0) onPaidAmountChange(0.0)
            }
            "COMPLETED" -> {
                rawPaidText = if (grandTotal > 0) String.format(Locale.US, "%.2f", grandTotal) else "0.00"
                if (paidAmount != grandTotal) onPaidAmountChange(grandTotal)
            }
            "PARTIAL" -> {
                if (grandTotal > 0.0 && paidAmount >= grandTotal) {
                    val clamped = (grandTotal - 0.01).coerceAtLeast(0.0)
                    rawPaidText = String.format(Locale.US, "%.2f", clamped)
                    onPaidAmountChange(clamped)
                } else {
                    rawPaidText = if (paidAmount > 0.0) String.format(Locale.US, "%.2f", paidAmount) else ""
                }
            }
        }
        onDispose {}
    }
}

@Composable
private fun StatusCard(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) selectedColor else MaterialTheme.colorScheme.outline
    val containerColor = if (isSelected) selectedColor else MaterialTheme.colorScheme.surface

    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label.lowercase().replaceFirstChar { it.titlecase() },
                style = AppTextStyles.labelEmphasis,
                color = if (isSelected) statusContentColor(selectedColor) else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MethodCard(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = HeartwoodAlpha.Selected) else MaterialTheme.colorScheme.surface
    val iconTint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(24.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PaymentSectionPreview() {
    MyManagerTheme {
        PaymentSection(
            status = "PARTIAL",
            onStatusChange = {},
            paidAmount = 500.0,
            onPaidAmountChange = {},
            paymentMethod = "UPI",
            onPaymentMethodChange = {},
            referenceNumber = "UTR123456789",
            onReferenceChange = {},
            grandTotal = 1999.0,
            currencySymbol = "₹",
            modifier = Modifier.width(360.dp)
        )
    }
}
