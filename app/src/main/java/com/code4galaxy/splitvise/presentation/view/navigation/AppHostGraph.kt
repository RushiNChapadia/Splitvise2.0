package com.code4galaxy.splitvise.presentation.view.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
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
import com.code4galaxy.splitvise.presentation.view.feature.expense.PaymentScreen
import com.code4galaxy.splitvise.presentation.view.feature.expense.SettleUpScreen
import com.code4galaxy.splitvise.presentation.view.feature.expense.SelectParticipantsScreen
import com.code4galaxy.splitvise.presentation.view.feature.expense.ExpenseDetailScreen
import com.code4galaxy.splitvise.presentation.view.feature.friend.AddFriendScreen
import com.code4galaxy.splitvise.presentation.view.feature.group.CreateGroupScreen
import com.code4galaxy.splitvise.presentation.view.feature.groupchat.GroupChatScreen
import com.code4galaxy.splitvise.presentation.view.feature.home.HomeScreen
import com.code4galaxy.splitvise.presentation.view.feature.login.LoginScreen
import com.code4galaxy.splitvise.presentation.view.feature.register.SignupScreen
import com.code4galaxy.splitvise.presentation.view.feature.splash.SplashScreen
import com.code4galaxy.splitvise.presentation.view.feature.groupdetailscreen.GroupDetailsScreen
import com.code4galaxy.splitvise.presentation.view.feature.language.LanguageScreen
import com.code4galaxy.splitvise.presentation.view.feature.notifications.NotificationScreen
import com.code4galaxy.splitvise.presentation.view.feature.onboarding.OnboardingPagerScreen
import com.code4galaxy.splitvise.presentation.view.feature.profile.PrivacyPolicyScreen
import com.code4galaxy.splitvise.presentation.view.feature.scan.ScanReceiptScreen
import com.code4galaxy.splitvise.presentation.view.feature.support.HelpSupportScreen
import com.code4galaxy.splitvise.presentation.view.feature.terms.TermsAndConditionsScreen
import com.code4galaxy.splitvise.presentation.viewmodel.SettlementViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun SplitBuddyNavHost(
    activity: FragmentActivity,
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
                activity = activity,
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
            composable(MainScreen.Home.route) { backStackEntry ->
                // Scope ViewModel to Home route so it persists across Payment screen
                val settlementViewModel: SettlementViewModel = hiltViewModel(backStackEntry)

                HomeScreen(
                    onOpenGroup = { groupId ->
                        navController.navigate(
                            MainScreen.GroupDetails.createRoute(groupId)
                        )
                    },
                    onOpenAddGroup = { navController.navigate(MainScreen.CreateGroup.route) },
                    onOpenAddFriend = { navController.navigate(MainScreen.AddFriend.route) },
                    onOpenSettleUp = { friendId ->
                        navController.navigate(
                            MainScreen.SettleUp.createRoute(friendId)
                        )
                    },
                    onNavigateToPayment = { userId, balance, userName ->
                        navController.navigate(
                            MainScreen.Payment.createRoute(userId, userName, balance.toString())
                        )
                    },
                    onOpenProfile = { navController.navigate(MainScreen.Profile.route) },
                    settlementViewModel = settlementViewModel // Pass to HomeScreen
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

            composable(MainScreen.About.route) {
                AboutScreen()
            }

            composable(MainScreen.HelpSupport.route) {
                HelpSupportScreen(onBackClick = { navController.popBackStack() })
            }

            composable(route = MainScreen.Notifications.route) {
                NotificationScreen(onBackClick = { navController.popBackStack() })
            }

            composable(MainScreen.PrivacyPolicy.route) {
                PrivacyPolicyScreen(onBackClick = { navController.popBackStack() })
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
                    // ACCEPTED THEIRS: Navigate to Expense Detail
                    onOpenExpense = { expenseId ->
                        navController.navigate(MainScreen.ExpenseDetail.createRoute(groupId, expenseId))
                    },
                    onOpenChat = { id, name ->
                        val encodedName = java.net.URLEncoder.encode(name, Charsets.UTF_8.name())
                        navController.navigate(
                            MainScreen.GroupChat.createRoute(id, encodedName)
                        )
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // Group Chat Screen
            composable(
                route = MainScreen.GroupChat.route,
                arguments = listOf(
                    navArgument("groupId") { type = NavType.StringType },
                    navArgument("groupName") { type = NavType.StringType }
                )
            ) { backStackEntry ->

                val groupId = backStackEntry.arguments?.getString("groupId") ?: ""

                val encodedName = backStackEntry.arguments?.getString("groupName") ?: ""
                val groupName = java.net.URLDecoder.decode(encodedName, Charsets.UTF_8.name())

                GroupChatScreen(
                    groupId = groupId,
                    groupName = groupName,
                    onBack = { navController.popBackStack() }
                )
            }



            // Add Expense (accepts groupId)
            composable(
                route = MainScreen.AddExpense.route,
                arguments = listOf(navArgument("groupId") { type = NavType.StringType })
            ) { backStackEntry ->
                val groupId = backStackEntry.arguments?.getString("groupId") ?: ""


                AddExpenseScreen(
                    groupId = groupId,
                    // ACCOMMODATED MINE: Scan feature needs navController
                    navController = navController,
                    onSaved = { navController.popBackStack() },
                    // ACCEPTED THEIRS: Open new Split Participants UI
                    onOpenSplitOptions = {
                        navController.navigate(MainScreen.SelectParticipants.createRoute(groupId))
                    }
                )
            }

            composable(
                route = MainScreen.SelectParticipants.route,
                arguments = listOf(navArgument("groupId") { type = NavType.StringType })
            ) { backStackEntry ->
                val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
                // Scope to AddExpense route so both screens share the same ExpenseViewModel instance
                val addExpenseEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(MainScreen.AddExpense.createRoute(groupId))
                }
                val expenseVm: ExpenseViewModel = hiltViewModel(addExpenseEntry)
                SelectParticipantsScreen(
                    groupId = groupId,
                    onBack = { navController.popBackStack() },
                    onDone = { navController.popBackStack() },
                    viewModel = expenseVm
                )
            }

            composable(
                route = MainScreen.ExpenseDetail.route,
                arguments = listOf(
                    navArgument("groupId") { type = NavType.StringType },
                    navArgument("expenseId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
                val expenseId = backStackEntry.arguments?.getString("expenseId") ?: ""
                val groupEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(MainScreen.GroupDetails.createRoute(groupId))
                }
                val vm: ExpenseViewModel = hiltViewModel(groupEntry)
                ExpenseDetailScreen(
                    groupId = groupId,
                    expenseId = expenseId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(MainScreen.AddExpense.createRoute(groupId)) },
                    viewModel = vm
                )
            }

            // Settle Up - List view
            composable(
                route = MainScreen.SettleUp.route,
                arguments = listOf(navArgument("friendId") { type = NavType.StringType })
            ) { backStackEntry ->
                // Get the SAME ViewModel instance from Home route
                val homeEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(MainScreen.Home.route)
                }
                val settlementViewModel: SettlementViewModel = hiltViewModel(homeEntry)

                SettleUpScreen(
                    onNavigateToPayment = { userId, balance, userName ->
                        val encodedUserName = URLEncoder.encode(userName, StandardCharsets.UTF_8.toString())
                        navController.navigate(
                            MainScreen.Payment.createRoute(userId, balance = balance.toString(), userName = encodedUserName)
                        )
                    },
                    settlementViewModel = settlementViewModel
                )
            }

            // Payment Screen - Full screen for recording payment
            composable(
                route = MainScreen.Payment.route,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType },
                    navArgument("userName") { type = NavType.StringType },
                    navArgument("balance") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                // Get the SAME ViewModel instance from Home route
                val homeEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(MainScreen.Home.route)
                }
                val settlementViewModel: SettlementViewModel = hiltViewModel(homeEntry)

                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                val userName = URLDecoder.decode(
                    backStackEntry.arguments?.getString("userName") ?: "",
                    StandardCharsets.UTF_8.toString()
                )
                val balance = backStackEntry.arguments?.getString("balance")?.toDoubleOrNull() ?: 0.0

                PaymentScreen(
                    userId = userId,
                    userName = userName,
                    balance = balance,
                    onDismiss = { navController.popBackStack() },
                    onConfirm = { amount, note ->
                        navController.popBackStack()
                    },
                    settlementViewModel = settlementViewModel
                )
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
                    onNavigateToLanguage = {
                        navController.navigate(MainScreen.Language.route)
                    },
                    onOpenPrivacy = {
                        navController.navigate(MainScreen.PrivacyPolicy.route)
                    }
                )
            }

            // ACCOMMODATED MINE: Scan Receipt Screen
            composable(MainScreen.ScanReceipt.route) { backStackEntry ->
                val groupId = backStackEntry.arguments?.getString("groupId") ?: return@composable

                ScanReceiptScreen(
                    groupId = groupId,
                    onBack = { navController.popBackStack() },
                    onSharesCalculated = { total, title, shares ->
                        // Pass result back to AddExpense
                        navController.previousBackStackEntry?.savedStateHandle?.apply {
                            set("scan_total", total)
                            set("scan_title", title)
                            set("scan_shares", ArrayList(shares)) // ArrayList is Parcelable
                        }
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}