package com.code4galaxy.splitvise.presentation.view.feature.support

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.theme.SplitBuddyBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ChatMessage(val text: String, val isUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(onBackClick: () -> Unit = {}) {
    var userMessage by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("Hi! How can I help you today?", false),
            ChatMessage("How is the total calculated?", true),
            ChatMessage(
                "The total for a group is the sum of all expenses logged. Each member's balance is calculated based on what they've paid versus their share of the total expenses. Was this helpful?",
                false
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help & Support", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White,
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F8F6))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .padding(bottom = 10.dp), // 🔹 adds small lift from bottom
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = userMessage,
                    onValueChange = { userMessage = it },
                    placeholder = { Text("Type your question...") },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    )
                )
                IconButton(
                    onClick = {
                        if (userMessage.isNotBlank()) {
                            messages.add(ChatMessage(userMessage, true))
                            userMessage = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF00E676), CircleShape)
                        .offset(y = (-4).dp) // 🔹 visually raises the send button a bit
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }

    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(vertical = 24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    val coroutineScope = rememberCoroutineScope()

                    listOf("Payments", "My Account", "Groups", "Tech").forEach { label ->
                        Box(
                            modifier = Modifier
                                .border(1.dp, Color(0xFFE1E8E3), RoundedCornerShape(50))
                                .background(Color(0xFFF7FBF8), RoundedCornerShape(50))
                                .clickable {
                                    messages.add(ChatMessage(label, true))
                                    coroutineScope.launch {
                                        delay(800L)
                                        val reply = when (label) {
                                            "Payments" -> "Payment issues usually resolve within 24 hours. Please check your transaction history."
                                            "My Account" -> "You can manage your account settings from the Profile screen."
                                            "Groups" -> "You can create or join groups from the Groups tab. Tap '+' to get started!"
                                            "Tech" -> "If you're facing technical issues, try restarting the app or reinstalling."
                                            else -> "Thanks for reaching out! Our team will get back to you soon 😊"
                                        }
                                        messages.add(ChatMessage(reply, false))
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(label, fontSize = 14.sp, color = Color.Black)
                        }
                    }

                }
            }

            items(messages) { msg ->
                if (msg.isUser)
                    UserMessage(msg.text)
                else
                    BotMessage(msg.text)
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF4F9F4), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Still need help?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "Talk to a real person.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Email Support", fontWeight = FontWeight.Medium)
                        }
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Call Support", fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun BotMessage(text: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "SplitBuddy Bot",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(start = 46.dp, bottom = 4.dp)
        )
        Row(verticalAlignment = Alignment.Top) {
            Image(
                painter = painterResource(id = R.drawable.ic_bot),
                contentDescription = "Bot",
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE6F4EA))
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .background(Color(0xFFE6F4EA), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .widthIn(max = 300.dp)
            ) {
                Text(text, fontSize = 15.sp, color = Color.Black)
            }
        }
    }
}

@Composable
fun UserMessage(text: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Text("You", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(end = 46.dp, bottom = 4.dp))
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.End) {
            Box(
                modifier = Modifier
                    .background(Color(0xFF00E676), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .widthIn(max = 300.dp)
            ) {
                Text(text, fontSize = 15.sp, color = Color.Black)
            }
            Spacer(Modifier.width(8.dp))
            Image(
                painter = painterResource(id = R.drawable.outline_account_circle_24),
                contentDescription = "User",
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF7E0))
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HelpSupportScreenPreview() {
    HelpSupportScreen()
}

