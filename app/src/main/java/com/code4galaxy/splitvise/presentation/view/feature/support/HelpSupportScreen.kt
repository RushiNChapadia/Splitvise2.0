package com.code4galaxy.splitvise.presentation.view.feature.support

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.intent.ChatEvent
import com.code4galaxy.splitvise.presentation.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(
    onBackClick: () -> Unit = {},
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var userMessage by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }

    val context = LocalContext.current
    val supportPhone = "+1-111-555-7777"           // <-- put your number here
    val supportEmail = "support@splitbuddy.com"

    // Load predefined question options from Firebase once
    LaunchedEffect(Unit) {
        viewModel.onEvent(ChatEvent.LoadQuestions)
    }

    // Show error once
    LaunchedEffect(state.error) {
        state.error?.let { msg ->
            snackbarHostState.showSnackbar(message = msg)
            viewModel.onEvent(ChatEvent.ClearError)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(
                    stringResource(R.string.help_support),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Left) },
                navigationIcon = {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F8F6))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = userMessage,
                    onValueChange = { userMessage = it },
                    placeholder = { Text(stringResource(R.string.type_your_question)) },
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
                            // send via ViewModel (generic free-text question)
                            viewModel.onEvent(
                                ChatEvent.SendQuestion(
                                    userMessage.lowercase(),
                                    userMessage
                                )
                            )
                            userMessage = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF00E676), CircleShape)
                        .offset(y = (-4).dp)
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
            // 🔹 Horizontal list of question suggestions (from Firebase)
            if (state.questions.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.questions.forEach { (key, text) ->
                            Box(
                                modifier = Modifier
                                    .border(1.dp, Color(0xFFE1E8E3), RoundedCornerShape(50))
                                    .background(Color(0xFFF7FBF8), RoundedCornerShape(50))
                                    .clickable {
                                        coroutineScope.launch {
                                            viewModel.onEvent(ChatEvent.SendQuestion(key, text))
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(text, fontSize = 14.sp, color = Color.Black)
                            }
                        }
                    }
                }
            }

            // 🔹 All chat messages
            items(state.messages) { msg ->
                if (msg.isUser)
                    UserMessage(msg.message)
                else
                    BotMessage(msg.message)
            }

            // 🔹 Optional static help box at the bottom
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
                        Text(stringResource(R.string.still_need_help), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(stringResource(R.string.talk_to_a_real_person), color = Color.Gray, fontSize = 14.sp)
                        Button(
                            onClick = {
                                // Open email chooser
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:") // important: ensures only email apps handle it
                                    putExtra(Intent.EXTRA_EMAIL, arrayOf(supportEmail))
                                    putExtra(Intent.EXTRA_SUBJECT, "SplitBuddy Support")
                                    // You can also prefill body:
                                    // putExtra(Intent.EXTRA_TEXT, "Hi SplitBuddy team, …")
                                }
                                try {
                                    context.startActivity(Intent.createChooser(intent, "Contact support"))
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(context, "No email app found", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.email_support), fontWeight = FontWeight.Medium)
                        }
                        Button(
                            onClick = {
                                // Open dial pad with number filled in
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${supportPhone.replace(" ", "")}")
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(context, "No dialer app found", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.call_support), fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // 🔹 Loading Indicator
    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFF00E676))
        }
    }

    // 🔹 Error Snackbar
    state.error?.let { error ->
        LaunchedEffect(error) {
            // Reset error after showing
            viewModel.onEvent(ChatEvent.LoadQuestions)
        }
    }
}

@Composable
fun BotMessage(text: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.splitbuddy_bot),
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
        Text(
            stringResource(R.string.you),
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(end = 46.dp, bottom = 4.dp)
        )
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

@Preview
@Composable
private fun HelpSupportScreenPrev() {
    HelpSupportScreen()
}