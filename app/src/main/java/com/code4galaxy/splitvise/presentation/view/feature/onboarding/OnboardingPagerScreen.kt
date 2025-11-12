package com.code4galaxy.splitvise.presentation.view.feature.onboarding

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.code4galaxy.splitvise.presentation.view.feature.onboard_getstarted.GetStartedScreen
import com.code4galaxy.splitvise.presentation.view.feature.onboardingsplitexpenses.SplitEquallyOnboardingScreen
import com.code4galaxy.splitvise.presentation.view.navigation.OnboardingScreen
import com.code4galaxy.splitvise.presentation.viewmodel.OnboardingViewModel
import kotlinx.coroutines.launch

@Composable
fun OnboardingPagerScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = hiltViewModel(),
    onFinish: () -> Unit
) {
    val pages = listOf(
        "LogExpenses",
        "SplitBills",
        "SettleUp",
        "GetStarted"
    )
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { page ->

            when (pages[page]) {
                "get_started" -> GetStartedScreen(
                    // "Get Started" now acts as a "Continue" button to the next page.
                    onGetStartedClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(page + 1)
                        }
                    },
                    // "Log In" will complete onboarding and call the onFinish lambda.
                    onLoginClick = {
                        viewModel.completeOnboarding()
                        onFinish()
                    }
                )

                "split" -> SplitEquallyOnboardingScreen(
                    onContinueClick = {
                        if (page < pages.lastIndex) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page + 1)
                            }
                        }
                    },
                    onSkipClick = {
                        viewModel.completeOnboarding()
                        onFinish()
                    }
                )

                "expense" -> OnboardingContent(
                    // On the final page, the "Continue" action finishes the flow.
                    onContinue = {
                        viewModel.completeOnboarding()
                        onFinish()
                    }
                )
            }
        }
    }
}

