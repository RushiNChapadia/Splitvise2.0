package com.code4galaxy.splitvise.presentation.view.feature.home

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.presentation.view.components.CustomPillTab
import com.code4galaxy.splitvise.presentation.view.feature.activity.ActivityScreen
import com.code4galaxy.splitvise.presentation.view.feature.expense.SettleUpScreen
import com.code4galaxy.splitvise.presentation.view.feature.friend.FriendsScreen
import com.code4galaxy.splitvise.presentation.view.feature.group.GroupScreenContent
import com.code4galaxy.splitvise.presentation.view.intent.GroupIntent
import com.code4galaxy.splitvise.presentation.view.theme.SplitBuddyBlue
import com.code4galaxy.splitvise.presentation.view.theme.TabBackgroundColor
import com.code4galaxy.splitvise.presentation.viewmodel.GroupViewModel
import com.google.firebase.auth.FirebaseAuth
import com.code4galaxy.splitvise.presentation.view.feature.activity.ActivityItem
import com.code4galaxy.splitvise.presentation.view.feature.activity.ActivityItemCard
import com.code4galaxy.splitvise.presentation.view.feature.friend.FriendCard
import com.code4galaxy.splitvise.presentation.view.theme.*
import com.code4galaxy.splitvise.presentation.viewmodel.GroupDetailsViewModel

@Composable
fun SplitBuddyHeader(
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "SplitBuddy",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color(0xFFE3F2FD))
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = "Profile",
                tint = SplitBuddyBlue,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun CustomTabRow(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Groups", "Friends", "Activity", "Settle")

    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(50.dp))
            .height(48.dp),
        containerColor = TabBackgroundColor,
        indicator = { Box {} },
        divider = {}
    ) {
        tabs.forEachIndexed { index, title ->
            CustomPillTab(
                selected = selectedIndex == index,
                onClick = { onTabSelected(index) },
                text = title
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenGroup: (String) -> Unit,
    onOpenAddGroup: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenAddFriend: () -> Unit,
    onOpenSettleUp: (String) -> Unit,
    onOpenActivity: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    groupViewModel: GroupViewModel = hiltViewModel()
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val groupState by groupViewModel.state.collectAsState()
    val userId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }

    // Load groups when userId is available and not empty
    LaunchedEffect(userId) {
        Log.d("HomeScreen", userId)
        if (userId.isNotEmpty()) {
            groupViewModel.handleIntent(GroupIntent.LoadGroups(userId))
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            SplitBuddyHeader(onProfileClick = onOpenProfile)
            CustomTabRow(
                selectedIndex = selectedTabIndex,
                onTabSelected = { index -> selectedTabIndex = index }
            )

            when (selectedTabIndex) {
                0 -> GroupScreenContent(
                    state = groupState,
                    onAddGroupClick = onOpenAddGroup,
                    onDeleteGroupClick = { groupId ->
                        groupViewModel.handleIntent(GroupIntent.DeleteGroup(groupId))
                    },
                    onOpenGroup = onOpenGroup
                )

                1 -> FriendsScreen(
                    onAddFriend = onOpenAddFriend,
                    onSettleUp = onOpenSettleUp
                )

                2 -> ActivityScreen(
                    viewModel = hiltViewModel(),
                    onOpenGroup  = onOpenGroup
                )

                3 -> SettleUpScreen(
                    friendId = "",
                    onSettled = { },
                    onClose = { }
                )
            }
        }
    }
}
