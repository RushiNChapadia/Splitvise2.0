package com.code4galaxy.splitvise.presentation.view.feature.group

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.data.datamodel.Friend
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.presentation.view.intent.GroupIntent
import com.code4galaxy.splitvise.presentation.view.state.GroupScreenState
import com.code4galaxy.splitvise.presentation.view.state.GroupUiState
import com.code4galaxy.splitvise.presentation.viewmodel.GroupViewModel
import java.util.UUID

@Composable
fun GroupScreen(
    viewModel: GroupViewModel = hiltViewModel(),
    userId: String,
    onNavigateToCreateGroup: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(userId) {
        viewModel.handleIntent(GroupIntent.LoadGroups(userId))
    }

    GroupScreenContent(
        state = state,
        onAddGroupClick = onNavigateToCreateGroup,
        onDeleteGroupClick = { groupId ->
            viewModel.handleIntent(GroupIntent.DeleteGroup(groupId))
        }
    )
}

@Composable
fun GroupScreenContent(
    state: GroupScreenState,
    onAddGroupClick: () -> Unit,
    onDeleteGroupClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        // Only show Create Group Button when there are groups
        val showButton = when (val groupsState = state.groupsState) {
            is GroupUiState.Success -> groupsState.groups.isNotEmpty()
            else -> false
        }

        if (showButton) {
            Button(
                onClick = onAddGroupClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00E676),
                    contentColor = Color.Black
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Create New Group",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Groups Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when (val groupsState = state.groupsState) {
                is GroupUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF00E676)
                    )
                }
                is GroupUiState.Success -> {
                    if (groupsState.groups.isEmpty()) {
                        EmptyGroupsState(
                            onAddGroupClick = onAddGroupClick,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(groupsState.groups) { group ->
                                GroupItem(
                                    group = group,
                                    onDeleteClick = { onDeleteGroupClick(group.groupId) }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
                is GroupUiState.Error -> {
                    ErrorState(
                        message = groupsState.message,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is GroupUiState.Idle -> {}
            }
        }
    }
}

@Composable
fun EmptyGroupsState(
    onAddGroupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFF00E676).copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Group,
                contentDescription = null,
                tint = Color(0xFF00E676),
                modifier = Modifier.size(50.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "No groups yet",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Create your first group and start\nsplitting expenses with friends",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAddGroupClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00E676),
                contentColor = Color.Black
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Create Group",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "⚠️",
            fontSize = 48.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            fontSize = 16.sp,
            color = Color.Red,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun GroupItem(
    group: GroupDto,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E676).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = group.groupName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${group.members.size} members",
                        fontSize = 14.sp,
                        color = Color(0xFF4B9965)
                    )
                }
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFEBEE))
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private val fakeGroupsList = listOf(
    GroupDto(
        groupId = "1",
        groupName = "Roommates",
        createdBy = "user1",
        createdAt = 0L,
        members = listOf(
            UserDto(
                userId = "0",
                name = "Sid",
                email = "sid@example",
                phone = "1234567890",
                profileImage = "",
                totalOwe = 100.0,
                totalOwed = 50.0,
                friends = listOf(
                    Friend(
                        name = "Friend",
                        imageUrl = "",
                        statusText = "Owes",
                        amount = "10.0",
                        statusColor = Color.Red
                    )
                )
            )
        )
    ),
    GroupDto(
        groupId = "2",
        groupName = "Weekend Trip",
        createdBy = "user1",
        createdAt = 0L,
        members = listOf(
            UserDto(
                userId = "1",
                name = "John",
                email = "john@example",
                phone = "1234567890",
                profileImage = "",
                totalOwe = 200.0,
                totalOwed = 150.0,
                friends = emptyList()
            )
        )
    )
)

@Preview(name = "Success with Data", showBackground = true)
@Composable
private fun GroupScreenPreview_Success() {
    GroupScreenContent(
        state = GroupScreenState(
            groupsState = GroupUiState.Success(fakeGroupsList)
        ),
        onAddGroupClick = {},
        onDeleteGroupClick = {}
    )
}

@Preview(name = "Loading State", showBackground = true)
@Composable
private fun GroupScreenPreview_Loading() {
    GroupScreenContent(
        state = GroupScreenState(
            groupsState = GroupUiState.Loading
        ),
        onAddGroupClick = {},
        onDeleteGroupClick = {}
    )
}

@Preview(name = "Empty State", showBackground = true)
@Composable
private fun GroupScreenPreview_Empty() {
    GroupScreenContent(
        state = GroupScreenState(
            groupsState = GroupUiState.Success(emptyList())
        ),
        onAddGroupClick = {},
        onDeleteGroupClick = {}
    )
}

@Preview(name = "Error State", showBackground = true)
@Composable
private fun GroupScreenPreview_Error() {
    GroupScreenContent(
        state = GroupScreenState(
            groupsState = GroupUiState.Error("Failed to load groups. Please try again.")
        ),
        onAddGroupClick = {},
        onDeleteGroupClick = {}
    )
}