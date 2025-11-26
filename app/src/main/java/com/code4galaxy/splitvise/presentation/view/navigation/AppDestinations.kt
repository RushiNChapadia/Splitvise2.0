package com.code4galaxy.splitvise.presentation.view.navigation

sealed class RootRoute(val route: String) {
    object Splash : RootRoute("splash")

    object Onboarding : RootRoute("onboarding")
    object Auth : RootRoute("auth_graph")
    object Main : RootRoute("main_graph")
    object Terms : RootRoute("terms_conditions")
}

// Onboarding nested graph screens
sealed class OnboardingScreen(val route: String) {
    object LogExpenses : OnboardingScreen("welcome")
    object SplitBills : OnboardingScreen("split_bills")
    object SettleUp : OnboardingScreen("settle_up")
    object GetStarted : OnboardingScreen("get_started")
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
    object GroupChat : MainScreen("group_chat/{groupId}/{groupName}") {
        fun createRoute(groupId: String, groupName: String) =
            "group_chat/$groupId/$groupName"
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

    // Add Payment screen
    object Payment : MainScreen("payment/{userId}/{userName}/{balance}") {
        fun createRoute(userId: String, userName: String, balance: String) =
            "payment/$userId/$userName/$balance"
    }

    object ExpenseDetail : MainScreen("expense_detail/{groupId}/{expenseId}") {
        fun createRoute(groupId: String, expenseId: String) = "expense_detail/$groupId/$expenseId"
    }

    // New: Split options / participant selection screen in Add Expense flow
    object SelectParticipants : MainScreen("select_participants/{groupId}") {
        fun createRoute(groupId: String) = "select_participants/$groupId"
    }

    object About : MainScreen("about")
    object CreateGroup : MainScreen("create_group")
    object Notifications : MainScreen("notifications")
    object HelpSupport : MainScreen("help_support")
    object EditProfile : MainScreen("edit_profile")

    object Language : MainScreen("language")

    object ScanReceipt : MainScreen("scan_receipt/{groupId}") {
        fun createRoute(groupId: String) = "scan_receipt/$groupId"
    }

    object PrivacyPolicy : MainScreen("privacy_policy")
}