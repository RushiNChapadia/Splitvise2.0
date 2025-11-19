package com.code4galaxy.splitvise.presentation.view.feature.group

import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.view.components.UserAvatar
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendIntent
import com.code4galaxy.splitvise.presentation.view.intent.GroupIntent
import com.code4galaxy.splitvise.presentation.view.theme.Black
import com.code4galaxy.splitvise.presentation.view.theme.LightBorder
import com.code4galaxy.splitvise.presentation.view.theme.LightCard
import com.code4galaxy.splitvise.presentation.view.theme.PrimaryGreen100
import com.code4galaxy.splitvise.presentation.viewmodel.FriendViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.GroupViewModel
import com.google.firebase.auth.FirebaseAuth
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    onBackClick: () -> Unit,
    onGroupCreated: () -> Unit,
    viewModel: GroupViewModel = hiltViewModel(),
    friendViewModel: FriendViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var groupName by remember { mutableStateOf("") }
    var selectedFriends by remember { mutableStateOf<Set<String>>(emptySet()) }
    val state by viewModel.state.collectAsState()
    val friendState by friendViewModel.state.collectAsState()

    val userId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }

    // Load friends when screen opens
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            friendViewModel.intents.send(AddFriendIntent.LoadFriends(userId))
        }
    }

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
                        stringResource(R.string.create_group),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Left,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Group Name Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp, 0.dp, 24.dp, 24.dp)
            ) {
                Text(
                    text = stringResource(R.string.group_name),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding( top = dimensionResource(id = R.dimen.dimen_10_dp))
                )
                OutlinedTextField(
                    value = groupName,
                    onValueChange = {
                        if (it.length <= 30) {
                            groupName = it
                        }
                    },
                    placeholder = {
                        Text(
                            stringResource(R.string.enter_group_name_placeholder),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = LightCard,
                        unfocusedContainerColor = LightCard,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = LightBorder,
                        focusedTextColor = Black,
                        unfocusedTextColor = Black
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.select_members),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.x_selected, selectedFriends.size),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Divider(color = LightBorder, thickness = 1.dp)

                when {
                    friendState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    friendState.friends.isEmpty() -> {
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
                                    text = stringResource(R.string.no_friends_yet),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.add_friends_to_include),
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(friendState.friends) { friend ->
                                FriendSelectionItemFromFriend(
                                    friend = friend,
                                    isSelected = selectedFriends.contains(friend.userRef),
                                    onToggleSelection = {
                                        selectedFriends = if (selectedFriends.contains(friend.userRef)) {
                                            selectedFriends - friend.userRef
                                        } else {
                                            selectedFriends + friend.userRef
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (groupName.isBlank()) return@Button

                    if (selectedFriends.isEmpty()) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.add_at_least_one_friend_toast),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }


                    if (groupName.isNotBlank()) {
                        // Convert Friend to UserDto for group members
                        val selectedMembers = friendState.friends
                            .filter { selectedFriends.contains(it.userRef) }
                            .map { friend ->
                                UserDto(
                                    userId = friend.userRef,
                                    name = friend.name,
                                    email = friend.email,
                                    phone = friend.phone,
                                    profileImage = friend.imageUrl,
                                    totalOwe = if (friend.amount < 0) -friend.amount else 0.0,
                                    totalOwed = if (friend.amount > 0) friend.amount else 0.0,
                                    friends = emptyList()
                                )
                            }

                        val newGroup = GroupDto(
                            groupId = UUID.randomUUID().toString(),
                            groupName = groupName,
                            createdBy = userId,
                            createdAt = System.currentTimeMillis(),
                            members = selectedMembers,
                            memberIds = selectedFriends.toList() + userId,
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
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
            ) {
                if (state.isAddingGroup) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.create_group),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FriendSelectionItemFromFriend(
    friend: Friend,
    isSelected: Boolean,
    onToggleSelection: () -> Unit,
    viewModel: FriendViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val avatarName = viewModel.avatarMap[friend.id] ?: ""
    val avatarRes = AvatarUtil.getAvatarResId(avatarName, context)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleSelection)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(50.dp),
            contentAlignment = Alignment.Center
        ) {
            if (avatarRes != 0 && avatarName.isNotEmpty()) {
                UserAvatar(avatarRes, 50)
            } else {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) PrimaryGreen100
                            else LightBorder
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = friend.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (friend.email.isNotEmpty()) {
                Text(
                    text = friend.email,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else LightBorder,
                    shape = CircleShape
                )
                .background(
                    if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}