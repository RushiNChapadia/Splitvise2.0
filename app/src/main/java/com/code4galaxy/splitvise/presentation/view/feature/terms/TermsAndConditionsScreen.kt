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
import androidx.compose.ui.res.stringResource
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
                        text = stringResource(R.string.terms_conditions),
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
                text = stringResource(R.string.last_updated_november_11_2025),
                fontSize = 12.sp,
                color = Color.Gray
            )

            // Introduction
            SectionTitle(title = "1. Introduction")
            SectionContent(
                content = stringResource(R.string.welcome_to_splitvise_these_terms_and_conditions_govern_your_use_of_our_expense_splitting_application_by_creating_an_account_and_using_our_services_you_agree_to_be_bound_by_these_terms)
            )

            // User Accounts
            SectionTitle(title = "2. User Accounts")
            SectionContent(
                content = stringResource(R.string.you_are_responsible_for_maintaining_the_confidentiality_of_your_account_credentials_you_must_provide_accurate_and_complete_information_during_registration_you_agree_to_notify_us_immediately_of_any_unauthorized_use_of_your_account)
            )

            // Expense Splitting Services
            SectionTitle(title = "3. Expense Splitting Services")
            SectionContent(
                content = stringResource(R.string.splitvise_provides_a_platform_for_users_to_track_and_split_expenses_with_friends_and_groups_we_are_not_responsible_for_disputes_arising_from_expense_calculations_or_payment_arrangements_between_users)
            )

            // User Responsibilities
            SectionTitle(title = "4. User Responsibilities")
            SectionContent(
                content = stringResource(R.string.you_agree_to_use_the_service_only_for_lawful_purposes_you_will_not_misuse_the_platform_to_harass_abuse_or_harm_other_users_you_are_responsible_for_the_accuracy_of_expense_information_you_enter_into_the_application)
            )

            // Privacy and Data
            SectionTitle(title = "5. Privacy and Data")
            SectionContent(
                content = stringResource(R.string.your_use_of_splitvise_is_also_governed_by_our_privacy_policy_we_collect_and_process_your_personal_information_as_described_in_our_privacy_policy_you_consent_to_such_processing_and_warrant_that_all_data_provided_by_you_is_accurate)
            )

            // Payment and Settlements
            SectionTitle(title = "6. Payment and Settlements")
            SectionContent(
                content = stringResource(R.string.splitvise_is_a_tracking_tool_only_we_do_not_process_payments_or_settlements_between_users_all_financial_transactions_between_users_are_conducted_outside_of_the_application_and_are_solely_the_responsibility_of_the_users_involved)
            )

            // Intellectual Property
            SectionTitle(title = "7. Intellectual Property")
            SectionContent(
                content = stringResource(R.string.all_content_features_and_functionality_of_splitvise_are_owned_by_us_and_are_protected_by_copyright_trademark_and_other_intellectual_property_laws_you_may_not_copy_modify_or_distribute_any_part_of_our_application_without_permission)
            )

            // Limitation of Liability
            SectionTitle(title = "8. Limitation of Liability")
            SectionContent(
                content = stringResource(R.string.splitvise_is_provided_on_an_as_is_and_as_available_basis_we_do_not_guarantee_that_the_service_will_be_uninterrupted_or_error_free_we_are_not_liable_for_any_damages_arising_from_your_use_of_the_application)
            )

            // Termination
            SectionTitle(title = "9. Termination")
            SectionContent(
                content = stringResource(R.string.we_reserve_the_right_to_terminate_or_suspend_your_account_at_any_time_for_violation_of_these_terms_you_may_also_delete_your_account_at_any_time_through_the_application_settings)
            )

            // Changes to Terms
            SectionTitle(title = "10. Changes to Terms")
            SectionContent(
                content = stringResource(R.string.we_may_modify_these_terms_and_conditions_at_any_time_we_will_notify_users_of_significant_changes_through_the_application_or_via_email_continued_use_of_the_service_after_changes_constitutes_acceptance_of_the_new_terms)
            )

            // Contact Information
            SectionTitle(title = "11. Contact Information")
            SectionContent(
                content = stringResource(R.string.if_you_have_any_questions_about_these_terms_and_conditions_please_contact_us_at_support_splitvise_com_or_through_the_help_section_in_the_application)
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