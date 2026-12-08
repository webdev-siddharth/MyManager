package com.core2studio.mymanager.ui.screens.settings

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.core2studio.mymanager.theme.HeartwoodAlpha

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.core2studio.mymanager.R
import com.core2studio.mymanager.data.utils.CurrencyUtils
import com.core2studio.mymanager.ui.components.MyManagerCard
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSettingsScreen(
    themeMode: Int = 0,
    onThemeModeSelected: (Int) -> Unit = {},
    currencyCode: String = CurrencyUtils.DEFAULT_CURRENCY,
    onCurrencySelected: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onFaqClick: () -> Unit = {},
    settingsViewModel: SettingsViewModel,
    onAccountDeleted: () -> Unit = {}
) {
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var deleteConfirmationText by remember { mutableStateOf("") }
    var deletePassword by remember { mutableStateOf("") }
    var isDeleting by remember { mutableStateOf(false) }
    var deleteResultMessage by remember { mutableStateOf<String?>(null) }
    var deleteResultSuccess by remember { mutableStateOf(false) }
    var showResultDialog by remember { mutableStateOf(false) }
    var deleteGoogleError by remember { mutableStateOf<String?>(null) }

    // Leave the signed-in tree only after the user has seen the result, otherwise
    // the dialog unmounts with the screen and the outcome is never shown.
    val dismissResultDialog = {
        showResultDialog = false
        deleteResultMessage = null
        val wasSuccess = deleteResultSuccess
        deleteResultSuccess = false
        if (wasSuccess) onAccountDeleted()
    }

    val context = LocalContext.current
    val googleWebClientId = stringResource(R.string.google_web_client_id)
    val requiresGoogleVerification = settingsViewModel.requiresGoogleVerification()

    val googleSignInClient = remember(googleWebClientId) {
        GoogleSignIn.getClient(
            context,
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(googleWebClientId)
                .requestEmail()
                .build()
        )
    }

    val googleDeleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            try {
                val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    .getResult(ApiException::class.java)
                val idToken = account.idToken
                if (idToken == null) {
                    isDeleting = false
                    deleteGoogleError = context.getString(R.string.account_google_signin_token_error)
                } else {
                    settingsViewModel.deleteAccountWithGoogle(idToken) { success, message ->
                        isDeleting = false
                        deletePassword = ""
                        deleteResultMessage = message
                        deleteResultSuccess = success
                        showDeleteAccountDialog = false
                        showResultDialog = true
                    }
                }
            } catch (e: ApiException) {
                Log.e("AppSettingsScreen", "Google reauthentication failed: ${e.statusCode}", e)
                isDeleting = false
                deleteGoogleError = context.getString(
                    if (e.statusCode == 12501) {
                        R.string.app_settings_delete_google_cancelled
                    } else {
                        R.string.app_settings_delete_google_failed
                    }
                )
            } catch (e: Exception) {
                Log.e("AppSettingsScreen", "Google reauthentication failed", e)
                isDeleting = false
                deleteGoogleError = context.getString(R.string.app_settings_delete_google_failed)
            }
        } else {
            isDeleting = false
            // Plain back-out has no data; only show an error when Play Services returned one.
            if (result.resultCode != Activity.RESULT_CANCELED || result.data != null) {
                deleteGoogleError = context.getString(R.string.app_settings_delete_google_failed)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.settings_back_desc)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val versionName = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        } catch (_: Exception) { "" }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Appearance Section
            MyManagerCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.app_settings_appearance),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = themeMode == 0,
                        onClick = { onThemeModeSelected(0) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                    ) { Text(stringResource(R.string.app_settings_theme_system)) }
                    SegmentedButton(
                        selected = themeMode == 1,
                        onClick = { onThemeModeSelected(1) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                    ) { Text(stringResource(R.string.app_settings_theme_light)) }
                    SegmentedButton(
                        selected = themeMode == 2,
                        onClick = { onThemeModeSelected(2) },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                    ) { Text(stringResource(R.string.app_settings_theme_dark)) }
                }
            }

            // Currency Section
            val currentCurrency = CurrencyUtils.getCurrencyByCode(currencyCode)
            MyManagerCard(
                onClick = { showCurrencyDialog = true }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachMoney,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_settings_currency),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = CurrencyUtils.getDisplayLabel(currentCurrency),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // About Section
            MyManagerCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.app_settings_about),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.app_settings_app_name),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.app_settings_about_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.app_settings_version, versionName ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Help & Support Section
            HelpSupportCard(onFaqClick = onFaqClick)

            // Dangerous Zone Section
            MyManagerCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = stringResource(R.string.app_settings_dangerous_zone),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Text(
                        text = stringResource(R.string.app_settings_dangerous_zone_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    MyManagerCard(
                        onClick = {
                            deleteGoogleError = null
                            showDeleteAccountDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteForever,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_settings_delete_account),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = stringResource(R.string.app_settings_delete_account_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text(stringResource(R.string.app_settings_select_currency)) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    CurrencyUtils.currencies.forEach { currency ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCurrencySelected(currency.code)
                                    showCurrencyDialog = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currency.code == currencyCode,
                                onClick = {
                                    onCurrencySelected(currency.code)
                                    showCurrencyDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = CurrencyUtils.getDisplayLabel(currency),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (currency.code == currencyCode) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = stringResource(R.string.app_settings_selected_desc),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isDeleting) {
                    showDeleteAccountDialog = false
                    deleteConfirmationText = ""
                    deletePassword = ""
                    deleteGoogleError = null
                }
            },
            title = { Text(stringResource(R.string.app_settings_delete_account)) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.Center)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = stringResource(R.string.app_settings_warning_desc),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.app_settings_delete_irreversible_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            stringResource(R.string.app_settings_delete_item_account),
                            stringResource(R.string.app_settings_delete_item_products),
                            stringResource(R.string.app_settings_delete_item_clients),
                            stringResource(R.string.app_settings_delete_item_orders),
                            stringResource(R.string.app_settings_delete_item_business)
                        ).forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.app_settings_delete_type_confirm),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = deleteConfirmationText,
                        onValueChange = { deleteConfirmationText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.app_settings_delete_placeholder)) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Characters
                        ),
                        visualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
                        singleLine = true
                    )
                    if (requiresGoogleVerification) {
                        Text(
                            text = stringResource(R.string.app_settings_delete_google_verify_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.app_settings_delete_google_verify_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        deleteGoogleError?.let { message ->
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.app_settings_password_verify_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = deletePassword,
                            onValueChange = { deletePassword = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(stringResource(R.string.app_settings_password_placeholder)) },
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            ),
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val confirmed = deleteConfirmationText.uppercase() == "DELETE"
                        if (confirmed && requiresGoogleVerification) {
                            isDeleting = true
                            deleteGoogleError = null
                            googleSignInClient.signOut().addOnCompleteListener {
                                googleDeleteLauncher.launch(googleSignInClient.signInIntent)
                            }
                        } else if (confirmed && deletePassword.isNotEmpty()) {
                            isDeleting = true
                            settingsViewModel.deleteAccount(deletePassword) { success, message ->
                                isDeleting = false
                                deletePassword = ""
                                deleteResultMessage = message
                                deleteResultSuccess = success
                                showDeleteAccountDialog = false
                                showResultDialog = true
                            }
                        }
                    },
                    enabled = deleteConfirmationText.uppercase() == "DELETE" &&
                        (requiresGoogleVerification || deletePassword.isNotEmpty()) &&
                        !isDeleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = HeartwoodAlpha.Disabled),
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    if (isDeleting) {
                        com.core2studio.mymanager.ui.components.ButtonLoadingIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.app_settings_deleting), color = MaterialTheme.colorScheme.onSurface)
                    } else {
                        Text(
                            stringResource(
                                if (requiresGoogleVerification) {
                                    R.string.app_settings_delete_google_verify_button
                                } else {
                                    R.string.app_settings_delete_account
                                }
                            )
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        showDeleteAccountDialog = false
                        deleteConfirmationText = ""
                        deletePassword = ""
                        deleteGoogleError = null
                    }
                ) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        )
    }

    if (showResultDialog) {
        AlertDialog(
            onDismissRequest = dismissResultDialog,
            title = { Text(stringResource(R.string.app_settings_account_deletion_title)) },
            text = {
                Text(
                    text = deleteResultMessage ?: stringResource(R.string.app_settings_unknown_result),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                TextButton(onClick = dismissResultDialog) {
                    Text(stringResource(R.string.app_settings_ok))
                }
            }
        )
    }
}