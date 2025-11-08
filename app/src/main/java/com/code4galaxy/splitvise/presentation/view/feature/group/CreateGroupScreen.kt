package com.code4galaxy.splitvise.presentation.view.feature.group

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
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
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.presentation.view.intent.GroupIntent
import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.GroupViewModel
import com.google.firebase.auth.FirebaseAuth
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    friends: List<UserDto>,
    onBackClick: () -> Unit,
    onGroupCreated: () -> Unit,
    viewModel: GroupViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var groupName by remember { mutableStateOf("") }
    var selectedFriends by remember { mutableStateOf<Set<String>>(emptySet()) }
    val state by viewModel.state.collectAsState()
    val authState by authViewModel.state.collectAsState()

    val userId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }

    LaunchedEffect(state.isAddingGroup) {
        if (!state.isAddingGroup && !state.showAddDialog && groupName.isNotEmpty()) {
            onGroupCreated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Create Group",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8F9FA))
        ) {
            // Group Name Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(24.dp)
            ) {
                Text(
                    text = "Group Name",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    placeholder = { Text("Enter group name", color = Color.Gray) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF5F5F5),
                        unfocusedContainerColor = Color(0xFFF5F5F5),
                        focusedBorderColor = Color(0xFF00E676),
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Members",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                    Text(
                        text = "${selectedFriends.size} selected",
                        fontSize = 14.sp,
                        color = Color(0xFF4B9965)
                    )
                }

                Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)

                if (friends.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Text(
                                text = "No friends yet",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Add friends to include them in groups",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(friends) { friend ->
                            FriendSelectionItem(
                                friend = friend,
                                isSelected = selectedFriends.contains(friend.userId),
                                onToggleSelection = {
                                    selectedFriends = if (selectedFriends.contains(friend.userId)) {
                                        selectedFriends - friend.userId
                                    } else {
                                        selectedFriends + friend.userId
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (groupName.isNotBlank()) {
                        val selectedMembers = friends.filter {
                            selectedFriends.contains(it.userId)
                        }

                        val newGroup = GroupDto(
                            groupId = UUID.randomUUID().toString(),
                            groupName = groupName,
                            createdBy = userId,
                            createdAt = System.currentTimeMillis(),
                            members = selectedMembers,
                            totalBalance = 0.0,
                            groupImage = ""
                        )
                        viewModel.handleIntent(GroupIntent.AddGroup(newGroup))
                    }
                },
                enabled = groupName.isNotBlank() && !state.isAddingGroup,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00E676),
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF00E676).copy(alpha = 0.5f)
                )
            ) {
                if (state.isAddingGroup) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.Black,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Create Group",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FriendSelectionItem(
    friend: UserDto,
    isSelected: Boolean,
    onToggleSelection: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleSelection)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Friend Avatar
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) Color(0xFF00E676).copy(alpha = 0.2f)
                    else Color(0xFFE0E0E0)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (friend.profileImage.isNotEmpty()) {
                // TODO: Load image from URL
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = if (isSelected) Color(0xFF00E676) else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = if (isSelected) Color(0xFF00E676) else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Friend Info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = friend.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            if (friend.email.isNotEmpty()) {
                Text(
                    text = friend.email,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }

        // Checkbox
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (isSelected) Color(0xFF00E676) else Color(0xFFE0E0E0),
                    shape = CircleShape
                )
                .background(
                    if (isSelected) Color(0xFF00E676) else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private val sampleFriends = listOf(
    UserDto(
        userId = "1",
        name = "John Doe",
        email = "john@example.com",
        phone = "1234567890",
        profileImage = "",
        totalOwe = 100.0,
        totalOwed = 50.0,
        friends = emptyList()
    ),
    UserDto(
        userId = "2",
        name = "Jane Smith",
        email = "jane@example.com",
        phone = "0987654321",
        profileImage = "",
        totalOwe = 200.0,
        totalOwed = 150.0,
        friends = emptyList()
    ),
    UserDto(
        userId = "3",
        name = "Mike Johnson",
        email = "mike@example.com",
        phone = "5555555555",
        profileImage = "",
        totalOwe = 50.0,
        totalOwed = 75.0,
        friends = emptyList()
    )
)

@Preview(showBackground = true)
@Composable
fun PreviewCreateGroupScreen() {
    CreateGroupScreen(
        friends = sampleFriends,
        onBackClick = {},
        onGroupCreated = {}
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewCreateGroupScreenEmpty() {
    CreateGroupScreen(
        friends = emptyList(),
        onBackClick = {},
        onGroupCreated = {}
    )
}