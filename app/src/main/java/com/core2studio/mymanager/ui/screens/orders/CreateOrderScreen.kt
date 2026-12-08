package com.core2studio.mymanager.ui.screens.orders

import androidx.compose.foundation.layout.imePadding

import com.core2studio.mymanager.theme.AppTextStyles

import com.core2studio.mymanager.ui.components.dashedBorder
import com.core2studio.mymanager.ui.components.appTextFieldColors

import android.app.AlertDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.core2studio.mymanager.R
import com.core2studio.mymanager.data.local.entity.Client
import com.core2studio.mymanager.data.local.entity.Product
import com.core2studio.mymanager.data.utils.CurrencyUtils
import com.core2studio.mymanager.ui.components.ClientPickerField
import com.core2studio.mymanager.ui.components.ButtonLoadingIndicator
import com.core2studio.mymanager.ui.components.MyManagerTopBar
import com.core2studio.mymanager.ui.components.OrderItemsSection
import com.core2studio.mymanager.ui.components.PaymentSection
import com.core2studio.mymanager.ui.components.PricingSummaryCard
import com.core2studio.mymanager.ui.components.SectionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOrderScreen(
    onBack: () -> Unit,
    draftId: String? = null,
    preSelectedClientId: String? = null,
    clients: List<Client> = emptyList(),
    products: List<Product> = emptyList(),
    viewModel: CreateOrderViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencySymbol = CurrencyUtils.getCurrencySymbol(CurrencyUtils.loadCurrencyCode(LocalContext.current))
    val context = LocalContext.current

    var showDiscardDialog by remember { mutableStateOf(false) }
    var showAddClientDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSuccess()
            onBack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    // Load draft if draftId provided
    LaunchedEffect(draftId) {
        draftId?.let { viewModel.loadDraft(it) }
    }

    // Pre-select client if provided
    LaunchedEffect(preSelectedClientId) {
        preSelectedClientId?.let { id ->
            clients.find { it.id == id }?.let { viewModel.setClient(it) }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MyManagerTopBar(
                title = if (draftId != null) stringResource(R.string.create_order_edit_title) else stringResource(R.string.create_order_new_title),
                onBackClick = {
                    if (uiState.isDraftDirty) {
                        showDiscardDialog = true
                    } else {
                        onBack()
                    }
                }
            )
        },
        bottomBar = {
            BottomActionBar(
                viewModel = viewModel,
                uiState = uiState,
                onBack = onBack,
                currencySymbol = currencySymbol
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Client
            SectionCard(
                title = stringResource(R.string.create_order_client_section),
                icon = Icons.Filled.People,
                subtitle = stringResource(R.string.create_order_client_subtitle)
            ) {
                ClientPickerField(
                    clients = clients,
                    selectedClient = clients.find { it.id == uiState.clientId },
                    onSelect = viewModel::setClient,
                    onClear = { viewModel.clearClient() },
                    onCreateNew = { showAddClientDialog = true }
                )
            }

            // Section 2: Order Items
            SectionCard(
                title = stringResource(R.string.create_order_items_section),
                icon = Icons.Filled.ShoppingBag,
                subtitle = stringResource(R.string.create_order_items_subtitle)
            ) {
                OrderItemsSection(
                    items = uiState.items,
                    onItemChange = viewModel::updateItem,
                    onRemoveItem = viewModel::removeItem,
                    onAddItem = { viewModel.addItem(null) },
                    productCatalog = products,
                    currencySymbol = currencySymbol
                )
            }

            // Section 3: Pricing Summary
            SectionCard(
                title = stringResource(R.string.create_order_pricing_section),
                icon = Icons.Filled.Calculate,
                subtitle = stringResource(R.string.create_order_pricing_subtitle)
            ) {
                PricingSummaryCard(
                    subtotal = uiState.subtotal,
                    discountAmount = uiState.discountAmount,
                    taxableAmount = uiState.taxableAmount,
                    totalCgst = uiState.totalCgst,
                    totalSgst = uiState.totalSgst,
                    totalIgst = uiState.totalIgst,
                    totalTax = uiState.totalTax,
                    grandTotal = uiState.grandTotal,
                    roundedGrandTotal = uiState.roundedGrandTotal,
                    roundOffAmount = uiState.roundOffAmount,
                    hasGstin = uiState.hasGstin,
                    gstType = uiState.gstType,
                    gstRate = uiState.gstRate,
                    currencySymbol = currencySymbol,
                    discountType = uiState.discountType,
                    discountValue = uiState.discountValue,
                    onDiscountChange = viewModel::setDiscount
                )
            }

            // Section 4: Payment
            SectionCard(
                title = stringResource(R.string.create_order_payment_section),
                icon = Icons.Filled.Wallet,
                subtitle = stringResource(R.string.create_order_payment_subtitle)
            ) {
                PaymentSection(
                    status = uiState.status,
                    onStatusChange = viewModel::setStatus,
                    paidAmount = uiState.paidAmount,
                    onPaidAmountChange = viewModel::setPaidAmount,
                    paymentMethod = uiState.paymentMethod,
                    onPaymentMethodChange = viewModel::setPaymentMethod,
                    referenceNumber = uiState.referenceNumber,
                    onReferenceChange = viewModel::setReferenceNumber,
                    grandTotal = uiState.grandTotal,
                    currencySymbol = currencySymbol
                )
            }

            // Section 5: Additional (collapsible)
            var additionalExpanded by remember { mutableStateOf(false) }
            SectionCard(
                title = stringResource(R.string.create_order_additional_section),
                subtitle = stringResource(R.string.create_order_additional_subtitle),
                isCollapsible = true,
                isExpanded = additionalExpanded,
                onToggle = { additionalExpanded = !additionalExpanded }
            ) {
                // Notes
                Text(stringResource(R.string.create_order_notes_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.create_order_notes_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.notes,
                    onValueChange = viewModel::setNotes,
                    placeholder = { Text(stringResource(R.string.create_order_notes_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 6,
                    supportingText = { Text(stringResource(R.string.create_order_notes_counter, uiState.notes.length)) },
                    colors = appTextFieldColors()
                )

                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))

                // Custom Fields
                Text(stringResource(R.string.create_order_custom_fields_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.create_order_custom_fields_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))

                val entriesList = uiState.customFields.entries.toList()
                entriesList.forEachIndexed { index, entry ->
                    key(index) {
                        val k = entry.key
                        val v = entry.value
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = k,
                                    onValueChange = { newKey ->
                                        val newMap = linkedMapOf<String, String>()
                                        uiState.customFields.entries.forEachIndexed { i, (key, value) ->
                                            if (i == index) newMap[newKey] = value
                                            else newMap[key] = value
                                        }
                                        viewModel.setCustomFields(newMap)
                                    },
                                    placeholder = { Text(stringResource(R.string.create_order_field_label)) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    colors = appTextFieldColors()
                                )
                                OutlinedTextField(
                                    value = v,
                                    onValueChange = { newValue ->
                                        viewModel.setCustomFields(uiState.customFields + (k to newValue))
                                    },
                                    placeholder = { Text(stringResource(R.string.create_order_field_value)) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    colors = appTextFieldColors()
                                )
                                IconButton(onClick = {
                                    viewModel.setCustomFields(uiState.customFields - k)
                                }) {
                                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.create_order_remove_field_desc), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Add Custom Field button - green dashed border
                OutlinedButton(
                    onClick = {
                        viewModel.setCustomFields(uiState.customFields + ("" to ""))
                    },
                    modifier = Modifier.fillMaxWidth().dashedBorder(
                        color = MaterialTheme.colorScheme.primary,
                        cornerRadius = 12.dp
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.dp, Color.Transparent)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.create_order_add_custom_field), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    // Add Client Dialog
    if (showAddClientDialog) {
        AddClientDialog(
            onDismiss = { showAddClientDialog = false },
            onConfirm = { name, phone, email, address ->
                viewModel.addClientFromScreen(name, phone, email, address)
                showAddClientDialog = false
            }
        )
    }

    // Discard Changes Dialog
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.create_order_discard_title)) },
            text = { Text(stringResource(R.string.create_order_discard_message)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.discardDraft()
                    showDiscardDialog = false
                    onBack()
                }) {
                    Text(stringResource(R.string.create_order_discard), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.create_order_cancel))
                }
            }
        )
    }
}

@Composable
fun BottomActionBar(
    viewModel: CreateOrderViewModel,
    uiState: CreateOrderUiState,
    onBack: () -> Unit,
    currencySymbol: String
) {
    androidx.compose.material3.BottomAppBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.padding(bottom = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Payable amount
            Column {
                Text(stringResource(R.string.create_order_payable), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$currencySymbol${uiState.roundedGrandTotal}", style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold))
            }

            // Actions
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (uiState.isValid) {
                            viewModel.submitOrder()
                        }
                    },
                    enabled = uiState.isValid && !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (uiState.isLoading) {
                        ButtonLoadingIndicator(modifier = Modifier.size(20.dp))
                    } else {
                        Text(stringResource(R.string.create_order_place_order), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun AddClientDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_order_add_client_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text(stringResource(R.string.create_order_name_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) { { Text(stringResource(R.string.create_order_name_required)) } } else null
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(stringResource(R.string.create_order_phone_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(stringResource(R.string.create_order_email_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(stringResource(R.string.create_order_address_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    onConfirm(name.trim(), phone.trim(), email.trim(), address.trim())
                } else {
                    nameError = true
                }
            }) {
                Text(stringResource(R.string.create_order_add_client))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.create_order_cancel))
            }
        }
    )
}

