package com.core2studio.mymanager.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core2studio.mymanager.data.local.entity.Client
import com.core2studio.mymanager.theme.MyManagerTheme
import com.core2studio.mymanager.R
import androidx.compose.ui.res.stringResource

@Composable
fun ClientPickerField(
    clients: List<Client>,
    selectedClient: Client?,
    onSelect: (Client) -> Unit,
    onClear: () -> Unit,
    onCreateNew: () -> Unit,
    modifier: Modifier = Modifier,
    recentClientIds: List<String> = emptyList()
) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val recentClients = remember(clients, recentClientIds) {
        clients.filter { it.id in recentClientIds }
    }

    val otherClients = remember(clients, recentClientIds) {
        clients.filter { it.id !in recentClientIds }
    }

    val filteredClients = remember(otherClients, query) {
        derivedStateOf {
            if (query.isBlank()) otherClients else otherClients.filter { it.name.lowercase().contains(query.lowercase()) }
        }
    }.value

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedClient?.name ?: query,
            onValueChange = { query = it; expanded = true },
            label = { Text(stringResource(R.string.client_picker_label)) },
            placeholder = { if (selectedClient == null) Text(stringResource(R.string.client_picker_placeholder)) },
            modifier = Modifier.fillMaxWidth().clickable {
                if (selectedClient != null) {
                    onClear()
                    query = ""
                }
                expanded = true
            },
            readOnly = selectedClient != null,
            enabled = false,
            trailingIcon = {
                if (selectedClient != null) {
                    IconButton(
                        onClick = {
                            onClear()
                            query = ""
                            expanded = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.client_picker_clear_desc),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    IconButton(onClick = { expanded = true }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            },
            isError = selectedClient == null && query.isNotBlank() && filteredClients.isEmpty(),
            supportingText = if (selectedClient == null && query.isNotBlank() && filteredClients.isEmpty()) {
                { Text(stringResource(R.string.client_picker_no_match_hint)) }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            // Create New Client at TOP
            DropdownMenuItem(
                text = { Text(stringResource(R.string.client_picker_create_new), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium) },
                onClick = { onCreateNew(); expanded = false }
            )
            HorizontalDivider()

            if (recentClients.isNotEmpty() && query.isBlank()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.client_picker_recent), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    onClick = {}
                )
                recentClients.forEach { client ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text(client.name, style = MaterialTheme.typography.bodyMedium)
                            }
                        },
                        onClick = { onSelect(client); expanded = false; query = client.name }
                    )
                }
                HorizontalDivider()
            }

            filteredClients.forEach { client ->
                DropdownMenuItem(
                    text = { Text(client.name, style = MaterialTheme.typography.bodyMedium) },
                    onClick = { onSelect(client); expanded = false; query = client.name }
                )
            }

            if (filteredClients.isEmpty() && query.isNotBlank()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.client_picker_no_matches), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    onClick = {}
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClientPickerFieldPreview() {
    MyManagerTheme {
        ClientPickerField(
            clients = listOf(
                Client(id = "1", name = "Aarav Sharma"),
                Client(id = "2", name = "Priya Patel")
            ),
            selectedClient = null,
            onSelect = {},
            onClear = {},
            onCreateNew = {},
            modifier = Modifier.width(320.dp)
        )
    }
}