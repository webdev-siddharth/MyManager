package com.core2studio.mymanager.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.core2studio.mymanager.R
import com.core2studio.mymanager.ui.components.MyManagerCard

const val PRIVACY_POLICY_URL = "https://webdev-siddharth.github.io/MyManager/privacy-policy.html"

private const val SUPPORT_EMAIL = "studios.2core@gmail.com"

@Composable
fun HelpSupportCard(
    modifier: Modifier = Modifier,
    onFaqClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val reportSubject = stringResource(R.string.app_settings_help_report_subject)
    var showReportDialog by remember { mutableStateOf(false) }

    MyManagerCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SupportAgent,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.app_settings_help_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HelpRow(
                icon = Icons.Filled.Quiz,
                title = stringResource(R.string.app_settings_help_faq),
                subtitle = stringResource(R.string.app_settings_help_faq_subtitle),
                onClick = onFaqClick
            )
            HelpRow(
                icon = Icons.Filled.Email,
                title = stringResource(R.string.app_settings_help_email),
                subtitle = SUPPORT_EMAIL,
                onClick = { openEmail(context, "", "") }
            )
            HelpRow(
                icon = Icons.Filled.BugReport,
                title = stringResource(R.string.app_settings_help_report),
                subtitle = stringResource(R.string.app_settings_help_report_subtitle),
                onClick = { showReportDialog = true }
            )
            HelpRow(
                icon = Icons.Filled.PrivacyTip,
                title = stringResource(R.string.app_settings_help_privacy),
                subtitle = stringResource(R.string.app_settings_help_privacy_subtitle),
                onClick = { openPrivacyPolicy(context) }
            )
        }
    }

    if (showReportDialog) {
        ReportProblemDialog(
            onDismiss = { showReportDialog = false },
            onSend = { message ->
                showReportDialog = false
                openEmail(
                    context = context,
                    subject = reportSubject,
                    body = message
                )
            }
        )
    }
}

@Composable
private fun HelpRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    MyManagerCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReportProblemDialog(
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.app_settings_help_report_title)) },
        text = {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                label = { Text(stringResource(R.string.app_settings_help_report_label)) },
                placeholder = { Text(stringResource(R.string.app_settings_help_report_hint)) },
                singleLine = false
            )
        },
        confirmButton = {
            TextButton(
                enabled = message.isNotBlank(),
                onClick = { onSend(message.trim()) }
            ) {
                Text(stringResource(R.string.app_settings_help_report_send))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_cancel))
            }
        }
    )
}

private fun openEmail(context: Context, subject: String, body: String) {
    val uri = if (subject.isEmpty() && body.isEmpty()) {
        "mailto:$SUPPORT_EMAIL"
    } else {
        "mailto:$SUPPORT_EMAIL?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
    }
    try {
        context.startActivity(Intent(Intent.ACTION_SENDTO, uri.toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.app_settings_help_no_email_app, Toast.LENGTH_SHORT).show()
    }
}

private fun openPrivacyPolicy(context: Context) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, PRIVACY_POLICY_URL.toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.app_settings_help_no_browser, Toast.LENGTH_SHORT).show()
    }
}
