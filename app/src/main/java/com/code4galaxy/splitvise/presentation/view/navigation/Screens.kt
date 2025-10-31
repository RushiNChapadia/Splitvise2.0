package com.code4galaxy.splitvise.presentation.view.navigation

import androidx.compose.runtime.Composable

@Composable
fun SplashScreen(onContinue: () -> Unit) { /* TODO: Implement UI; call onContinue when ready */
}

@Composable
fun LoginScreen(onLogin: () -> Unit, onSignup: () -> Unit) { /* TODO: Implement */
}

@Composable
fun SignupScreen(onSignupComplete: () -> Unit) { /* TODO: Implement */
}

@Composable
fun HomeScreen(
    onOpenGroup: (String) -> Unit,
    onOpenAddGroup: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenProfile: () -> Unit
) { /* TODO: Implement */
}

@Composable
fun GroupDetailsScreen(
    groupId: String,
    onAddExpense: () -> Unit,
    onBack: () -> Unit
) { /* TODO: Implement */
}

@Composable
fun AddExpenseScreen(groupId: String, onSaved: () -> Unit) { /* TODO: Implement */
}

@Composable
fun ActivityScreen(onOpenGroup: (String) -> Unit) { /* TODO: Implement */
}

@Composable
fun FriendsScreen(onAddFriend: () -> Unit, onSettleUp: (String) -> Unit) { /* TODO: Implement */
}

@Composable
fun AddFriendScreen(onSaved: () -> Unit) { /* TODO: Implement */
}

@Composable
fun ProfileScreen(onEdit: () -> Unit) { /* TODO: Implement */
}

@Composable
fun SettleUpScreen(friendId: String, onSettled: () -> Unit) { /* TODO: Implement */
}

@Composable
fun AboutScreen() { /* TODO: Implement */
}