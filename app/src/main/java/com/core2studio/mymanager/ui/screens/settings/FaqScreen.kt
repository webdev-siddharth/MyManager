package com.core2studio.mymanager.ui.screens.settings

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.core2studio.mymanager.R
import com.core2studio.mymanager.theme.MyManagerTheme
import com.core2studio.mymanager.ui.components.MyManagerCard

private data class FaqEntry(val question: String, val answer: String)

private data class FaqSection(val title: String, val items: List<FaqEntry>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaqScreen(
    onBack: () -> Unit = {}
) {
    val sections = faqSections()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.faq_title)) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.faq_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            sections.forEach { section ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    section.items.forEach { entry ->
                        FaqEntryCard(question = entry.question, answer = entry.answer)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FaqEntryCard(
    question: String,
    answer: String
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    MyManagerCard(onClick = { expanded = !expanded }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = question,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer {
                    rotationZ = if (expanded) 90f else 0f
                }
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun faqSections(): List<FaqSection> = listOf(
    FaqSection(
        title = stringResource(R.string.faq_section_account),
        items = listOf(
            FaqEntry(stringResource(R.string.faq_q1), stringResource(R.string.faq_a1)),
            FaqEntry(stringResource(R.string.faq_q2), stringResource(R.string.faq_a2)),
            FaqEntry(stringResource(R.string.faq_q3), stringResource(R.string.faq_a3)),
            FaqEntry(stringResource(R.string.faq_q4), stringResource(R.string.faq_a4)),
            FaqEntry(stringResource(R.string.faq_q5), stringResource(R.string.faq_a5))
        )
    ),
    FaqSection(
        title = stringResource(R.string.faq_section_catalog),
        items = listOf(
            FaqEntry(stringResource(R.string.faq_q6), stringResource(R.string.faq_a6)),
            FaqEntry(stringResource(R.string.faq_q7), stringResource(R.string.faq_a7)),
            FaqEntry(stringResource(R.string.faq_q8), stringResource(R.string.faq_a8)),
            FaqEntry(stringResource(R.string.faq_q9), stringResource(R.string.faq_a9)),
            FaqEntry(stringResource(R.string.faq_q10), stringResource(R.string.faq_a10))
        )
    ),
    FaqSection(
        title = stringResource(R.string.faq_section_orders),
        items = listOf(
            FaqEntry(stringResource(R.string.faq_q11), stringResource(R.string.faq_a11)),
            FaqEntry(stringResource(R.string.faq_q12), stringResource(R.string.faq_a12)),
            FaqEntry(stringResource(R.string.faq_q13), stringResource(R.string.faq_a13)),
            FaqEntry(stringResource(R.string.faq_q14), stringResource(R.string.faq_a14)),
            FaqEntry(stringResource(R.string.faq_q15), stringResource(R.string.faq_a15))
        )
    ),
    FaqSection(
        title = stringResource(R.string.faq_section_invoices),
        items = listOf(
            FaqEntry(stringResource(R.string.faq_q16), stringResource(R.string.faq_a16)),
            FaqEntry(stringResource(R.string.faq_q17), stringResource(R.string.faq_a17))
        )
    ),
    FaqSection(
        title = stringResource(R.string.faq_section_clients),
        items = listOf(
            FaqEntry(stringResource(R.string.faq_q18), stringResource(R.string.faq_a18)),
            FaqEntry(stringResource(R.string.faq_q19), stringResource(R.string.faq_a19))
        )
    ),
    FaqSection(
        title = stringResource(R.string.faq_section_business),
        items = listOf(
            FaqEntry(stringResource(R.string.faq_q20), stringResource(R.string.faq_a20)),
            FaqEntry(stringResource(R.string.faq_q21), stringResource(R.string.faq_a21)),
            FaqEntry(stringResource(R.string.faq_q22), stringResource(R.string.faq_a22)),
            FaqEntry(stringResource(R.string.faq_q23), stringResource(R.string.faq_a23))
        )
    )
)

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FaqEntryCardPreview() {
    MyManagerTheme {
        FaqEntryCard(
            question = "How do I create an account?",
            answer = "Sign up with your email and password, or continue with Google."
        )
    }
}
