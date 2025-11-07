package com.code4galaxy.splitvise.presentation.view.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.Group
import com.code4galaxy.splitvise.data.datamodel.GroupStatus
import com.code4galaxy.splitvise.data.datamodel.dummyExpenses
import com.code4galaxy.splitvise.data.datamodel.sampleGroups
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.Friend
import com.code4galaxy.splitvise.domain.sampleFriends
import com.code4galaxy.splitvise.presentation.view.components.CustomPillTab
import com.code4galaxy.splitvise.presentation.view.feature.activity.ActivityItem
import com.code4galaxy.splitvise.presentation.view.feature.activity.ActivityItemCard
import com.code4galaxy.splitvise.presentation.view.feature.friend.FriendCard
import com.code4galaxy.splitvise.presentation.view.theme.BackgroundLight
import com.code4galaxy.splitvise.presentation.view.theme.GreenOwed
import com.code4galaxy.splitvise.presentation.view.theme.RedOwe
import com.code4galaxy.splitvise.presentation.view.theme.SplitBuddyBlue
import com.code4galaxy.splitvise.presentation.view.theme.SplitViseTheme
import com.code4galaxy.splitvise.presentation.view.theme.TabBackgroundColor

@Composable
fun SplitBuddyHeader(
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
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
                .size(48.dp)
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
    val tabs = listOf("Groups", "Friends", "Activity")

    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(50.dp))
            .height(40.dp),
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

@Composable
fun GroupCard(
    group: Group,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (statusText, statusColor) = when (group.status) {
        is GroupStatus.YouAreOwed ->
            "You are owed $${group.status.amount}" to GreenOwed

        is GroupStatus.YouOwe ->
            "You owe $${group.status.amount}" to RedOwe

        GroupStatus.SettledUp ->
            "Settled up" to Color.Gray
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(group.iconBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = group.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = group.name,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = statusText,
                    fontSize = 15.sp,
                    color = statusColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    onAddGroupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .border(
                width = 2.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onAddGroupClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE3F2FD)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = SplitBuddyBlue,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "No groups yet?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Create your first group and start splitting expenses with your friends. Just tap the plus button!",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun GroupsScreenContent(
    groups: List<Group>,
    onGroupClick: (String) -> Unit,
    onAddGroupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(groups.size) { index ->
            GroupCard(
                group = groups[index],
                onClick = { onGroupClick(groups[index].id) }
            )
        }

        if (groups.isEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                EmptyStateCard(onAddGroupClick = onAddGroupClick)
            }
        }
    }
}

@Composable
fun FriendsScreenContent(
    friends: List<Friend>,
    onFriendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(friends.size) { index ->
            FriendCard(friend = friends[index])
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun ActivityScreenContent(
    expenses: List<Expense>,
    onExpenseClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val activities = expenses.take(6).mapIndexed { index, expense ->
        val iconRes = R.drawable.ic_wallet
        val iconBgColor = Color(0xFF64B5F6)
        val groupName = expense.groupId.ifBlank { "Group ${index + 1}" }
        val date = "Today"




        ActivityItem(
            icon = iconRes,
            title = groupName,
            subtitle = expense.title,
            amount = "₹${expense.amount.toInt()}",
            time = date,
            amountColor = Color.Gray,
            iconBgColor = iconBgColor
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(activities.size) { index ->
            ActivityItemCard(item = activities[index])
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenGroup: (String) -> Unit,
    onOpenAddGroup: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier,
        containerColor = Color.White,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddGroup,
                containerColor = SplitBuddyBlue,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Group",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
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
                0 -> GroupsScreenContent(
                    groups = sampleGroups,
                    onGroupClick = onOpenGroup,
                    onAddGroupClick = onOpenAddGroup
                )

                1 -> FriendsScreenContent(
                    friends = sampleFriends,
                    onFriendClick = onOpenFriends
                )

                2 -> ActivityScreenContent(
                    expenses = dummyExpenses,
                    onExpenseClick = onOpenActivity
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
fun PreviewHomeScreen() {
    SplitViseTheme {
        HomeScreen(
            onOpenGroup = {},
            onOpenAddGroup = {},
            onOpenFriends = {},
            onOpenActivity = {},
            onOpenProfile = {}
        )
    }
}