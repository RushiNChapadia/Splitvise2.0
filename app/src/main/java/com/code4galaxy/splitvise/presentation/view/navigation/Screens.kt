package com.code4galaxy.splitvise.presentation.view.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun HomeScreen(
    onOpenGroup: (String) -> Unit,
    onOpenAddGroup: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Column (modifier = Modifier.fillMaxSize()) {
        Button(onClick = {onOpenGroup}) {
            Text("Open Group")
        }
        Button(onClick = onOpenAddGroup) {
            Text("Add Group")
        }
        Button(onClick = onOpenFriends) {
            Text("Friends")
        }
        Button(onClick = onOpenActivity) {
            Text("Activity")
        }
        Button(onClick = onOpenProfile) {
            Text("Profile")
        }
    }
}

@Composable
fun FriendsScreen(onAddFriend: () -> Unit, onSettleUp: (String) -> Unit) { /* TODO: Implement */
}

@Composable
fun SettleUpScreen(friendId: String, onSettled: () -> Unit) { /* TODO: Implement */
}

@Composable
fun AboutScreen() { /* TODO: Implement */
}