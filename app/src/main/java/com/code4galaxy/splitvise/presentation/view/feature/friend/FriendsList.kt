package com.code4galaxy.splitvise.presentation.view.feature.friend

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendIntent
import com.code4galaxy.splitvise.presentation.viewmodel.FriendViewModel
import com.google.firebase.auth.FirebaseAuth

import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.view.components.UserAvatar
import com.code4galaxy.splitvise.presentation.view.feature.animation.LottieLoadingOverlay

@Composable
fun FriendsScreen(
    onAddFriend: () -> Unit,
    onSettleUp: (String) -> Unit,
    viewModel: FriendViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    var searchQuery by remember { mutableStateOf("") }
    var sortType by remember { mutableStateOf("Name (A–Z)") }
    var showSortMenu by remember { mutableStateOf(false) }

    // Load friends once
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            viewModel.intents.send(AddFriendIntent.LoadFriends(userId))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {

        Column(modifier = Modifier.fillMaxSize()) {

            Spacer(Modifier.height(12.dp))

            // ------------------- SEARCH + SORT --------------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name or email",
                        fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box {
                    FilledIconButton(
                        onClick = { showSortMenu = true },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Sort",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Name (A–Z)") },
                            onClick = { sortType = "Name (A–Z)"; showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Name (Z–A)") },
                            onClick = { sortType = "Name (Z–A)"; showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Amount (Low → High)") },
                            onClick = { sortType = "Amount (Low → High)"; showSortMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Amount (High → Low)") },
                            onClick = { sortType = "Amount (High → Low)"; showSortMenu = false }
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // ---------------- FILTER + SORT LOGIC ----------------
            val filteredFriends = remember(searchQuery, sortType, state.friends) {
                var list = state.friends.filter { friend ->
                    friend.name.contains(searchQuery, ignoreCase = true) ||
                            friend.email.contains(searchQuery, ignoreCase = true)
                }

                list = when (sortType) {
                    "Name (A–Z)" -> list.sortedBy { it.name.lowercase() }
                    "Name (Z–A)" -> list.sortedByDescending { it.name.lowercase() }
                    "Amount (Low → High)" -> list.sortedBy { it.amount }
                    "Amount (High → Low)" -> list.sortedByDescending { it.amount }
                    else -> list
                }

                list
            }

            // ---------------- FRIEND LIST ----------------
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        LottieLoadingOverlay(
                            visible = true,
                            rawRes = R.raw.friends_loader
                        )
                    }
                }

                state.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            state.error ?: "Error loading friends",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                filteredFriends.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "No friends found.\nTap + to add a new friend!",
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(8.dp)) // Smaller gap

                            Box(
                                modifier = Modifier.size(220.dp)
                            ) {
                                LottieLoadingOverlay(
                                    visible = true,
                                    rawRes = R.raw.friends_loader
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 90.dp)
                    ) {
                        items(filteredFriends, key = { it.id }) { friend ->
                            SwipeToDeleteFriend(
                                onDelete = {
                                    viewModel.deleteFriend(
                                        currentUserId = userId,
                                        friendId = friend.userRef
                                    )
                                }
                            ) {
                                FriendCard(friend = friend)
                            }
                        }
                    }
                }
            }
        }

        // ---------------- FAB ----------------
        FloatingActionButton(
            onClick = onAddFriend,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Friend")
        }
    }
}



@Composable
fun FriendCard(
    friend: Friend,
    viewModel: FriendViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    val avatarName = viewModel.avatarMap[friend.id] ?: ""
    val avatarRes = AvatarUtil.getAvatarResId(avatarName, context)

    val finalRes = if (avatarRes == 0) R.drawable.outline_person_24 else avatarRes


    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(finalRes),
                contentDescription = friend.name,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = friend.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = friend.statusText,
                    color = friend.getStatusColor(),
                    fontSize = 13.sp
                )
            }
        }
    }
}

