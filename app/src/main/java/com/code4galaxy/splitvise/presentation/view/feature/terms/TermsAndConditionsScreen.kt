package com.code4galaxy.splitvise.presentation.view.feature.terms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
                        text = "Terms & Conditions",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Last Updated Date
            Text(
                text = "Last Updated: November 11, 2025",
                fontSize = 12.sp,
                color = Color.Gray
            )

            // Introduction
            SectionTitle(title = "1. Introduction")
            SectionContent(
                content = "Welcome to Splitvise! These Terms and Conditions govern your use of our expense splitting application. By creating an account and using our services, you agree to be bound by these terms."
            )

            // User Accounts
            SectionTitle(title = "2. User Accounts")
            SectionContent(
                content = "You are responsible for maintaining the confidentiality of your account credentials. You must provide accurate and complete information during registration. You agree to notify us immediately of any unauthorized use of your account."
            )

            // Expense Splitting Services
            SectionTitle(title = "3. Expense Splitting Services")
            SectionContent(
                content = "Splitvise provides a platform for users to track and split expenses with friends and groups. We are not responsible for disputes arising from expense calculations or payment arrangements between users."
            )

            // User Responsibilities
            SectionTitle(title = "4. User Responsibilities")
            SectionContent(
                content = "You agree to use the service only for lawful purposes. You will not misuse the platform to harass, abuse, or harm other users. You are responsible for the accuracy of expense information you enter into the application."
            )

            // Privacy and Data
            SectionTitle(title = "5. Privacy and Data")
            SectionContent(
                content = "Your use of Splitvise is also governed by our Privacy Policy. We collect and process your personal information as described in our Privacy Policy. You consent to such processing and warrant that all data provided by you is accurate."
            )

            // Payment and Settlements
            SectionTitle(title = "6. Payment and Settlements")
            SectionContent(
                content = "Splitvise is a tracking tool only. We do not process payments or settlements between users. All financial transactions between users are conducted outside of the application and are solely the responsibility of the users involved."
            )

            // Intellectual Property
            SectionTitle(title = "7. Intellectual Property")
            SectionContent(
                content = "All content, features, and functionality of Splitvise are owned by us and are protected by copyright, trademark, and other intellectual property laws. You may not copy, modify, or distribute any part of our application without permission."
            )

            // Limitation of Liability
            SectionTitle(title = "8. Limitation of Liability")
            SectionContent(
                content = "Splitvise is provided on an 'as is' and 'as available' basis. We do not guarantee that the service will be uninterrupted or error-free. We are not liable for any damages arising from your use of the application."
            )

            // Termination
            SectionTitle(title = "9. Termination")
            SectionContent(
                content = "We reserve the right to terminate or suspend your account at any time for violation of these terms. You may also delete your account at any time through the application settings."
            )

            // Changes to Terms
            SectionTitle(title = "10. Changes to Terms")
            SectionContent(
                content = "We may modify these Terms and Conditions at any time. We will notify users of significant changes through the application or via email. Continued use of the service after changes constitutes acceptance of the new terms."
            )

            // Contact Information
            SectionTitle(title = "11. Contact Information")
            SectionContent(
                content = "If you have any questions about these Terms and Conditions, please contact us at support@splitvise.com or through the Help section in the application."
            )

            // Accept Button
            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00E676),
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = "I Understand",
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
        color = Color(0xFF00C853),
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun SectionContent(content: String) {
    Text(
        text = content,
        fontSize = 14.sp,
        color = Color(0xFF4B9965),
        lineHeight = 20.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun TermsAndConditionsScreenPreview() {
    TermsAndConditionsScreen()
}