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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.view.components.CustomPillTab
import com.code4galaxy.splitvise.presentation.view.components.UserAvatar
import com.code4galaxy.splitvise.presentation.view.feature.activity.ActivityScreen
import com.code4galaxy.splitvise.presentation.view.feature.expense.SettleUpScreen
import com.code4galaxy.splitvise.presentation.view.feature.friend.FriendsScreen
import com.code4galaxy.splitvise.presentation.view.feature.group.GroupScreenContent
import com.code4galaxy.splitvise.presentation.view.intent.GroupIntent
import com.code4galaxy.splitvise.presentation.view.theme.PrimaryGreen100
import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.GroupViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.SettlementViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun SplitBuddyHeader(
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val state by authViewModel.state.collectAsStateWithLifecycle()

    val userViewModel: UserViewModel = hiltViewModel()
    val userState by userViewModel.userState.collectAsStateWithLifecycle()

    LaunchedEffect(state.user?.uid) {
        state.user?.uid?.let { uid ->
            userViewModel.loadUser(uid)
        }
    }

    val userFromAuth = state.userData
    val userFromFlow = (userState as? ResultWrapper.Success)?.data
    val displayUser = userFromAuth ?: userFromFlow
    val avatarName = displayUser?.profileImage ?: ""

    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.app_name),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Box(
            modifier = Modifier
                .size(42.dp)
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            if (avatarName.isNotEmpty()) {
                val resId = AvatarUtil.getAvatarResId(avatarName, context)
                UserAvatar(resId, 42)
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen100),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = stringResource(R.string.profile),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CustomTabRow(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    val tabs = listOf(
        stringResource(id = R.string.tab_groups),
        stringResource(id = R.string.tab_friends),
        stringResource(id = R.string.tab_activity),
        stringResource(id = R.string.tab_settle)
    )

    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(50.dp))
            .height(48.dp),
        containerColor = PrimaryGreen100,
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
    onOpenAddFriend: () -> Unit,
    onOpenSettleUp: (String) -> Unit,
    onNavigateToPayment: (String, Double, String) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    groupViewModel: GroupViewModel = hiltViewModel(),
    settlementViewModel: SettlementViewModel
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val groupState by groupViewModel.state.collectAsState()
    val userId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }

    LaunchedEffect(userId) {
        Log.d("HomeScreen", userId)
        if (userId.isNotEmpty()) {
            groupViewModel.handleIntent(GroupIntent.LoadGroups(userId))
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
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
                    onOpenGroup = onOpenGroup
                )

                3 -> SettleUpScreen(
                    onNavigateToPayment = onNavigateToPayment,
                    settlementViewModel = settlementViewModel
                )
            }
        }
    }
}