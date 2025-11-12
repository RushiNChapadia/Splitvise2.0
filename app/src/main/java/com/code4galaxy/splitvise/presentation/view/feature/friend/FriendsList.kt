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
import com.google.firebase.auth.FirebaseAuth
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.presentation.view.theme.TabBackgroundColor

@OptIn(ExperimentalMaterial3Api::class)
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

    // Load friends when userId becomes available
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            viewModel.intents.send(AddFriendIntent.LoadFriends(userId))
        }
    }

    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        topBar = {
            TopAppBar(
                modifier = Modifier
                    .height(62.dp), // 👈 reduced height
                title = {
                    Text(
                        text = "Friends",
                        fontSize = 18.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                actions = {
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = "Sort",
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Name (A–Z)") },
                                onClick = {
                                    sortType = "Name (A–Z)"
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Name (Z–A)") },
                                onClick = {
                                    sortType = "Name (Z–A)"
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Amount (Low → High)") },
                                onClick = {
                                    sortType = "Amount (Low → High)"
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Amount (High → Low)") },
                                onClick = {
                                    sortType = "Amount (High → Low)"
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF9FAFB)
                )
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
                    CircularProgressIndicator(color = Color(0xFF4CAF50))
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
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by name or email") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Filter + Sort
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

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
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
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
                Text(
                    text = friend.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = friend.statusText,
                    color = friend.getStatusColor(),
                    fontSize = 13.sp
                )
            }

            Text(
                text = "$${String.format("%.2f", friend.amount)}",
                color = friend.getStatusColor(),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
