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
import com.code4galaxy.splitvise.presentation.view.navigation.RootRoute
import com.code4galaxy.splitvise.presentation.viewmodel.OnboardingViewModel
import kotlinx.coroutines.launch

@Composable
fun OnboardingPagerScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = hiltViewModel(),
    onFinish: () -> Unit
) {
    val pages = listOf(
        "expense",
        "split",
        "settle",
        "get_started"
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
                "expense" -> OnboardingContent(
                    onSkip = {
                        viewModel.completeOnboarding()
                        navController.navigate(RootRoute.Auth.route) {
                            popUpTo(RootRoute.Onboarding.route) { inclusive = true }
                        }
                    },
                    onContinue = {
                        if (page < pages.lastIndex) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page + 1)
                            }
                        }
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
                        navController.navigate(RootRoute.Auth.route) {
                            popUpTo(RootRoute.Onboarding.route) { inclusive = true }
                        }
                    }
                )


                "settle" -> OnBoardingSettleUpScreen (
                    onSkip = {
                        viewModel.completeOnboarding()
                        navController.navigate(RootRoute.Auth.route) {
                            popUpTo(RootRoute.Onboarding.route) { inclusive = true }
                        }
                    },
                    onContinue = {
                        if (page < pages.lastIndex) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page + 1)
                            }
                        }
                    }
                )

                "get_started" -> GetStartedScreen(
                     onGetStartedClick = {
                        viewModel.completeOnboarding()
                         navController.navigate(RootRoute.Auth.route) {
                             popUpTo(RootRoute.Onboarding.route) { inclusive = true }
                         }
                    },

                )

            }
        }
    }
}

