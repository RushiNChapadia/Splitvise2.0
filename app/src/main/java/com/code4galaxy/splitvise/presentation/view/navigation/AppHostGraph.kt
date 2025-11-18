package com.code4galaxy.splitvise.presentation.view.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.code4galaxy.splitvise.presentation.view.feature.profile.ProfileScreen
import com.code4galaxy.splitvise.presentation.view.feature.about.AboutScreen
import com.code4galaxy.splitvise.presentation.view.feature.activity.ActivityScreen
import com.code4galaxy.splitvise.presentation.view.feature.auth.ForgotPasswordScreen
import com.code4galaxy.splitvise.presentation.view.feature.editprofile.EditProfileScreen
import com.code4galaxy.splitvise.presentation.view.feature.expense.AddExpenseScreen
import com.code4galaxy.splitvise.presentation.view.feature.expense.SettleUpScreen
import com.code4galaxy.splitvise.presentation.view.feature.friend.AddFriendScreen
import com.code4galaxy.splitvise.presentation.view.feature.group.CreateGroupScreen
import com.code4galaxy.splitvise.presentation.view.feature.home.HomeScreen
import com.code4galaxy.splitvise.presentation.view.feature.login.LoginScreen
import com.code4galaxy.splitvise.presentation.view.feature.register.SignupScreen
import com.code4galaxy.splitvise.presentation.view.feature.splash.SplashScreen
import com.code4galaxy.splitvise.presentation.view.feature.groupdetailscreen.GroupDetailsScreen
import com.code4galaxy.splitvise.presentation.view.feature.language.LanguageScreen
import com.code4galaxy.splitvise.presentation.view.feature.notifications.NotificationScreen
import com.code4galaxy.splitvise.presentation.view.feature.onboarding.OnboardingPagerScreen
import com.code4galaxy.splitvise.presentation.view.feature.support.HelpSupportScreen
import com.code4galaxy.splitvise.presentation.view.feature.terms.TermsAndConditionsScreen


@Composable
fun SplitBuddyNavHost(
    modifier: Modifier = Modifier,
    startDestination: String = RootRoute.Splash.route
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Splash
        composable(RootRoute.Splash.route) {
            SplashScreen(
                onNavigateToMain = {
                    navController.navigate(RootRoute.Main.route) {
                        popUpTo(RootRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToAuth = {
                    navController.navigate(RootRoute.Auth.route) {
                        popUpTo(RootRoute.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(RootRoute.Onboarding.route) {
                        popUpTo(RootRoute.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Terms & Conditions
        composable(RootRoute.Terms.route) {
            TermsAndConditionsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(RootRoute.Onboarding.route) {
            OnboardingPagerScreen(
                navController = navController,
                onFinish = {
                    navController.navigate(RootRoute.Main.route) {
                        popUpTo(RootRoute.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Auth Nested Graph
        navigation(
            route = RootRoute.Auth.route,
            startDestination = AuthScreen.Login.route
        ) {
            composable(AuthScreen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        // After successful login → navigate to Main graph
                        navController.navigate(RootRoute.Main.route) {
                            popUpTo(RootRoute.Auth.route) { inclusive = true }
                        }
                    },
                    onSignupClick = {
                        // Navigate to Signup screen
                        navController.navigate(AuthScreen.Signup.route)
                    },
                    onForgotPassword = {
                        navController.navigate(AuthScreen.ForgotPassword.route)
                    }
                )
            }

            composable(AuthScreen.Signup.route) {
                SignupScreen(
                    onSignupComplete = {
                        navController.navigate(RootRoute.Main.route) {
                            popUpTo(RootRoute.Auth.route) { inclusive = true }
                        }
                    },
                    //onLoginClick = { navController.navigate(AuthScreen.Login.route) }
                    onLoginClick = { navController.popBackStack() },
                    onTermsClick = { navController.navigate(RootRoute.Terms.route) }
                )
            }

            composable(AuthScreen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onBackClick = { navController.popBackStack() },
                    onResetSuccess = {
                        navController.navigate(AuthScreen.Login.route) {
                            popUpTo(AuthScreen.ForgotPassword.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Main Nested Graph (bottom tabs / side flows)
        navigation(route = RootRoute.Main.route, startDestination = MainScreen.Home.route) {

            // Home / Groups list
            composable(MainScreen.Home.route) {
                HomeScreen(
                    onOpenGroup = { groupId ->
                        navController.navigate(
                            MainScreen.GroupDetails.createRoute(
                                groupId
                            )
                        )
                    },
                    onOpenAddGroup = { navController.navigate(MainScreen.CreateGroup.route) },
                    onOpenFriends = { },
                    onOpenAddFriend = { navController.navigate(MainScreen.AddFriend.route) },
                    onOpenSettleUp = { friendId ->
                        navController.navigate(
                            MainScreen.SettleUp.createRoute(
                                friendId
                            )
                        )
                    },
                    onOpenActivity = { navController.navigate(MainScreen.Activity.route) },
                    onOpenProfile = { navController.navigate(MainScreen.Profile.route) }
                )
            }

            // Activity
            composable(MainScreen.Activity.route) {
                ActivityScreen(onOpenGroup = { groupId ->
                    navController.navigate(MainScreen.GroupDetails.createRoute(groupId))
                })
            }

            // Friends list and add friend
            composable(MainScreen.Friends.route) {
                FriendsScreen(
                    onAddFriend = { navController.navigate(MainScreen.AddFriend.route) },
                    onSettleUp = { friendId ->
                        navController.navigate(
                            MainScreen.SettleUp.createRoute(
                                friendId
                            )
                        )
                    }
                )
            }

            composable(MainScreen.AddFriend.route) {
                AddFriendScreen(
                    onFriendAdded = {
                        navController.popBackStack()
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(MainScreen.EditProfile.route) {
                EditProfileScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MainScreen.Language.route) {
                LanguageScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            // Profile / Settings
//            composable(MainScreen.Profile.route) {
//                ProfileScreen(
//                    onEdit = { /* navigate to edit if implemented */ },
//                    onLogout = {
//                        // Navigate back to auth and clear backstack
//                        navController.navigate(RootRoute.Auth.route) {
//                            popUpTo(RootRoute.Main.route) { inclusive = true }
//                        }
//                    },
//                    onBack = {
//                        val popped = navController.popBackStack()
//                        if (!popped) {
//                            // Fallback: land on Home even if Profile was opened directly
//                            navController.navigate(MainScreen.Home.route) {
//                                // Clear anything above Main graph start if needed
//                                popUpTo(RootRoute.Main.route) {
//                                    inclusive = false
//                                    saveState = true
//                                }
//                                // Make Home singleTop and restore state if it was in the back stack
//                                launchSingleTop = true
//                                restoreState = true
//                            }
//                        }
//                    },
//                    onOpenHelpSupport = {   // navigation callback
//                        navController.navigate(MainScreen.HelpSupport.route)
//                    }
//
//                )
//            }

            // About / Help
            composable(MainScreen.About.route) {
                AboutScreen()
            }

            composable(MainScreen.HelpSupport.route) {
                HelpSupportScreen(onBackClick = { navController.popBackStack() })
            }

            composable (route = MainScreen.Notifications.route){
                NotificationScreen(onBackClick = {navController.popBackStack()})
            }
            // Group details and inner group flows
            composable(
                route = MainScreen.GroupDetails.route,
                arguments = listOf(navArgument("groupId") { type = NavType.StringType })
            ) { backStackEntry ->
                val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
                GroupDetailsScreen(
                    groupId = groupId,
                    onAddExpense = {
                        navController.navigate(
                            MainScreen.AddExpense.createRoute(
                                groupId
                            )
                        )
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // Add Expense (accepts groupId)
            composable(
                route = MainScreen.AddExpense.route,
                arguments = listOf(navArgument("groupId") { type = NavType.StringType })
            ) { backStackEntry ->
                val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
                AddExpenseScreen(groupId = groupId, onSaved = { navController.popBackStack() })
            }

            // Settle Up
            composable(
                route = MainScreen.SettleUp.route,
                arguments = listOf(navArgument("friendId") { type = NavType.StringType })
            ) { backStackEntry ->
                SettleUpScreen(onSettled = { navController.popBackStack() })
            }

            composable(MainScreen.CreateGroup.route) {
                CreateGroupScreen(
                    onBackClick = { navController.popBackStack() },
                    onGroupCreated = { navController.popBackStack() }
                )
            }

            composable(MainScreen.Profile.route) {
                ProfileScreen(
                    onEdit = {
                        navController.navigate(MainScreen.EditProfile.route)
                    },
                    onLogout = {
                        navController.navigate(RootRoute.Auth.route) {
                            popUpTo(RootRoute.Main.route) { inclusive = true }
                        }
                    },
                    onBack = {
                        val popped = navController.popBackStack()
                        if (!popped) {
                            navController.navigate(MainScreen.Home.route) {
                                popUpTo(RootRoute.Main.route) {
                                    inclusive = false
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onOpenHelpSupport = {
                        navController.navigate(MainScreen.HelpSupport.route)
                    },
                    onNotifications = {
                        navController.navigate(MainScreen.Notifications.route)
                    },
                    onNavigateToLanguage = { navController.navigate(MainScreen.Language.route) }

                )
            }
        }
    }
}