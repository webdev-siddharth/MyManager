package com.core2studio.mymanager.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.core2studio.mymanager.R
import com.core2studio.mymanager.ui.components.AccountMenuItemCard
import com.core2studio.mymanager.ui.components.AccountMenuItemVariant
import com.core2studio.mymanager.ui.components.MyManagerCard

@Composable
fun SettingsScreen(
    onBusinessInfoClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    accountEmail: String? = null,
    message: String? = null,
    onSignOutApp: () -> Unit = {}
) {
    var showSignOutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Large header
            Column {
                Text(
                    text = stringResource(R.string.settings_account_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.settings_account_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Google Account (highlighted)
            AccountMenuItemCard(
                icon = Icons.Filled.Person,
                title = stringResource(R.string.settings_account_title),
                subtitle = accountEmail ?: stringResource(R.string.settings_not_signed_in),
                showVerifiedBadge = accountEmail != null,
                variant = AccountMenuItemVariant.Highlighted,
                onClick = null
            )

            // Profile
            AccountMenuItemCard(
                icon = Icons.Filled.Person,
                title = stringResource(R.string.settings_profile_title),
                subtitle = stringResource(R.string.settings_profile_subtitle),
                variant = AccountMenuItemVariant.Default,
                onClick = onProfileClick
            )

            // Business Info
            AccountMenuItemCard(
                icon = Icons.Filled.Store,
                title = stringResource(R.string.settings_business_info_title),
                subtitle = stringResource(R.string.settings_business_info_subtitle),
                variant = AccountMenuItemVariant.Default,
                onClick = onBusinessInfoClick
            )

            // Settings
            AccountMenuItemCard(
                icon = Icons.Filled.Settings,
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.settings_app_settings_subtitle),
                variant = AccountMenuItemVariant.Default,
                onClick = onSettingsClick
            )

            // Message display
            AnimatedVisibility(visible = message != null) {
                MyManagerCard {
                    Text(
                        text = message ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (message?.contains(
                                "failed",
                                ignoreCase = true
                            ) == true
                        ) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider()

            // Sign Out (danger)
            AccountMenuItemCard(
                icon = Icons.AutoMirrored.Filled.Logout,
                title = stringResource(R.string.settings_sign_out_title),
                subtitle = stringResource(R.string.settings_sign_out_subtitle),
                variant = AccountMenuItemVariant.Danger,
                compact = true,
                onClick = { showSignOutDialog = true }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(stringResource(R.string.settings_sign_out_title)) },
            text = { Text(stringResource(R.string.settings_sign_out_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOutApp()
                    }
                ) {
                    Text(stringResource(R.string.settings_sign_out_title), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        )
    }
}
