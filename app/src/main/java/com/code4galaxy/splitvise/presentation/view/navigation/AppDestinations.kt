package com.code4galaxy.splitvise.presentation.view.navigation

import androidx.compose.runtime.Composable

sealed class RootRoute(val route: String) {
    object Splash : RootRoute("splash")
    object Auth : RootRoute("auth_graph")
    object Main : RootRoute("main_graph")
    object Terms: RootRoute("terms_conditions")
}

// Auth nested graph screens
sealed class AuthScreen(val route: String) {
    object Login : AuthScreen("login")
    object Signup : AuthScreen("signup")

    object ForgotPassword : AuthScreen("forgot_password")
}

// Main nested graph - tabs and flows
sealed class MainScreen(val route: String) {
    object Home : MainScreen("home") // Dashboard / Groups list
    object GroupDetails : MainScreen("group/{groupId}") {
        fun createRoute(groupId: String) = "group/$groupId"
    }

    // Add expense flow
    object AddExpense : MainScreen("add_expense/{groupId}") {
        fun createRoute(groupId: String) = "add_expense/$groupId"
    }

    object Activity : MainScreen("activity")
    object Friends : MainScreen("friends")
    object AddFriend : MainScreen("add_friend")
    object Profile : MainScreen("profile")
    object SettleUp : MainScreen("settle_up/{friendId}") {
        fun createRoute(friendId: String) = "settle_up/$friendId"
    }

    object About : MainScreen("about")

    object CreateGroup : MainScreen("create_group")
    object Notifications : MainScreen("notifications")

    object HelpSupport : MainScreen("help_support")

    object EditProfile : MainScreen("edit_profile")
}
