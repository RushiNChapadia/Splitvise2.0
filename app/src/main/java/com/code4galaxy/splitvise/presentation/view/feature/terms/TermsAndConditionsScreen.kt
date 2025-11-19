package com.code4galaxy.splitvise.presentation.view.feature.terms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsAndConditionsScreen(
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.terms_and_conditions),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Left
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Last Updated Date
            Text(
                text = stringResource(R.string.terms_last_updated),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Introduction
            SectionTitle(title = stringResource(R.string.terms_title_introduction))
            SectionContent(
                content = stringResource(R.string.terms_content_introduction)
            )

            // User Accounts
            SectionTitle(title = stringResource(R.string.terms_title_accounts))
            SectionContent(
                content = stringResource(R.string.terms_content_accounts)
            )

            // Expense Splitting Services
            SectionTitle(title = stringResource(R.string.terms_title_services))
            SectionContent(
                content = stringResource(R.string.terms_content_services)
            )

            // User Responsibilities
            SectionTitle(title = stringResource(R.string.terms_title_responsibilities))
            SectionContent(
                content = stringResource(R.string.terms_content_responsibilities)
            )

            // Privacy and Data
            SectionTitle(title = stringResource(R.string.terms_title_privacy))
            SectionContent(
                content = stringResource(R.string.terms_content_privacy)
            )

            // Payment and Settlements
            SectionTitle(title = stringResource(R.string.terms_title_payment))
            SectionContent(
                content = stringResource(R.string.terms_content_payment)
            )

            // Intellectual Property
            SectionTitle(title = stringResource(R.string.terms_title_ip))
            SectionContent(
                content = stringResource(R.string.terms_content_ip)
            )

            // Limitation of Liability
            SectionTitle(title = stringResource(R.string.terms_title_liability))
            SectionContent(
                content = stringResource(R.string.terms_content_liability)
            )

            // Termination
            SectionTitle(title = stringResource(R.string.terms_title_termination))
            SectionContent(
                content = stringResource(R.string.terms_content_termination)
            )

            // Changes to Terms
            SectionTitle(title = stringResource(R.string.terms_title_changes))
            SectionContent(
                content = stringResource(R.string.terms_content_changes)
            )

            // Contact Information
            SectionTitle(title = stringResource(R.string.terms_title_contact))
            SectionContent(
                content = stringResource(R.string.terms_content_contact)
            )

            // Accept Button
            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = stringResource(R.string.i_understand),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun SectionContent(content: String) {
    Text(
        text = content,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 20.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun TermsAndConditionsScreenPreview() {
    TermsAndConditionsScreen()
}