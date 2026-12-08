package com.core2studio.mymanager.ui.screens.auth

import com.core2studio.mymanager.R
import com.core2studio.mymanager.ui.components.AppPrimaryButton
import com.core2studio.mymanager.ui.components.appTextFieldColors

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun BusinessInfoSetupScreen(
    viewModel: AuthViewModel
) {
    val state by viewModel.uiState.collectAsState()

    val textFieldColors = appTextFieldColors()

    BackHandler {
        viewModel.skipBusinessInfoSetup()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Icon(
            imageVector = Icons.Filled.Business,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.bizinfo_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = stringResource(R.string.bizinfo_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = state.pendingBusinessName,
            onValueChange = { viewModel.updatePendingBusinessName(it) },
            label = { Text(stringResource(R.string.bizinfo_name_label)) },
            leadingIcon = { Icon(Icons.Filled.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(stringResource(R.string.bizinfo_name_placeholder)) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.pendingBusinessEmail,
            onValueChange = { viewModel.updatePendingBusinessEmail(it) },
            label = { Text(stringResource(R.string.bizinfo_email_label)) },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(stringResource(R.string.bizinfo_email_placeholder)) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.pendingBusinessPhone,
            onValueChange = { viewModel.updatePendingBusinessPhone(it) },
            label = { Text(stringResource(R.string.bizinfo_phone_label)) },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(stringResource(R.string.bizinfo_phone_placeholder)) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.pendingBusinessAddress,
            onValueChange = { viewModel.updatePendingBusinessAddress(it) },
            label = { Text(stringResource(R.string.bizinfo_address_label)) },
            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(stringResource(R.string.bizinfo_address_placeholder)) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.pendingGstin,
            onValueChange = { viewModel.updatePendingGstin(it) },
            label = { Text(stringResource(R.string.bizinfo_gstin_label)) },
            leadingIcon = { Icon(Icons.Filled.CreditCard, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(stringResource(R.string.bizinfo_gstin_placeholder)) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.pendingWebsite,
            onValueChange = { viewModel.updatePendingWebsite(it) },
            label = { Text(stringResource(R.string.bizinfo_website_label)) },
            leadingIcon = { Icon(Icons.Filled.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(stringResource(R.string.bizinfo_website_placeholder)) }
        )

        state.error?.let { errorText ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        AppPrimaryButton(
            text = stringResource(R.string.bizinfo_continue_button),
            onClick = { viewModel.saveBusinessInfoAndContinue() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading,
            isLoading = state.isLoading
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = { viewModel.skipBusinessInfoSetup() },
            enabled = !state.isLoading
        ) {
            Text(
                text = stringResource(R.string.bizinfo_skip_button),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}
