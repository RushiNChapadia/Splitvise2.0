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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendIntent
import com.code4galaxy.splitvise.presentation.viewmodel.FriendViewModel
import com.code4galaxy.splitvise.presentation.view.theme.Teal
import com.google.firebase.auth.FirebaseAuth
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    onAddFriend: () -> Unit,
    onSettleUp: (String) -> Unit,
    viewModel: FriendViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // Search state
    var searchQuery by remember { mutableStateOf("") }

    // Load friends when userId becomes available
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            viewModel.intents.send(AddFriendIntent.LoadFriends(userId))
        }
    }

    Scaffold(
        containerColor = Color(0xFFF7F8FA),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Friends",
                        fontSize = 20.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { /* TODO: drawer or back action */ }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: sort functionality */ }) {
                        Icon(Icons.Default.SwapVert, contentDescription = "Sort")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Teal)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddFriend() },
                containerColor = Color(0xFF4285F4)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Friend", tint = Color.White)
            }
        }
    ) { padding ->

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Teal)
                }
            }

            state.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.error ?: "Error loading friends",
                        color = Color.Red,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            state.friends.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No friends found.\nTap + to add a new friend!",
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // 🔍 Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by name or email") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 🔎 Filter friends dynamically
                    val filteredFriends = state.friends.filter { friend ->
                        friend.name.contains(searchQuery, ignoreCase = true) ||
                                friend.email.contains(searchQuery, ignoreCase = true)
                    }

                    // 🧾 Display filtered list
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredFriends) { friend ->
                            FriendCard(friend)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FriendCard(friend: Friend) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.outline_person_24),
                contentDescription = friend.name,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0F0F0))
                    .padding(8.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(friend.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    friend.statusText,
                    color = friend.getStatusColor(),
                    fontSize = 13.sp
                )
            }

            Text(
                text = friend.amount.toString(),
                color = friend.getStatusColor(),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
