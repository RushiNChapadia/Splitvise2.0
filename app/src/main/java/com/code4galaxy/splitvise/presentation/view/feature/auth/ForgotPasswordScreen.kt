package com.code4galaxy.splitvise.presentation.view.feature.auth


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.presentation.view.intent.AuthEvent
import com.code4galaxy.splitvise.presentation.view.state.AuthResult
import com.code4galaxy.splitvise.presentation.view.theme.Teal
import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onBackClick: () -> Unit = {},
    onResetSuccess: () -> Unit = {}
) {
    val viewModel: AuthViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()

    var email by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }

    // 🔒 Only react after we press "Send Reset Link"
    var submitted by remember { mutableStateOf(false) }

    LaunchedEffect(state.result, submitted) {
        if (!submitted) return@LaunchedEffect
        when (val result = state.result) {
            is AuthResult.Success -> {
                dialogMessage = "Reset link sent successfully to your email."
                showDialog = true
                submitted = false
            }
            is AuthResult.Error -> {
                dialogMessage = result.message ?: "Failed to send reset link."
                showDialog = true
                submitted = false
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Forgot Password") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text("Reset your password", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2B3C))
            Spacer(Modifier.height(8.dp))
            Text("Enter your registered email to receive a reset link.", fontSize = 14.sp, color = Color.Gray)
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Enter your email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(36.dp))

            Button(
                onClick = {
                    if (email.isNotBlank()) {
                        submitted = true
                        viewModel.onEvent(AuthEvent.ForgotPassword(email))
                    } else {
                        dialogMessage = "Please enter a valid email address."
                        showDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal)
            ) {
                Text("Send Reset Link", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBackClick() },
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Remember your password? ", color = Color.Gray, fontSize = 14.sp)
                Text("Login", color = Teal, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                confirmButton = {
                    TextButton(onClick = {
                        showDialog = false
                        if (dialogMessage.contains("successfully", ignoreCase = true)) {
                            onResetSuccess()
                        }
                    }) { Text("OK") }
                },
                title = { Text("Password Reset") },
                text = { Text(dialogMessage) }
            )
        }
    }
}
//@Composable
//fun ForgotPasswordScreen() {
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(horizontal = 24.dp)
//            .padding(top = 80.dp),
//        horizontalAlignment = Alignment.Start
//    ) {
//
//        Text(
//            text = "Forgot Password",
//            fontSize = 22.sp,
//            fontWeight = FontWeight.Bold,
//            color = Color(0xFF1A2B3C)
//        )
//
//        Spacer(modifier = Modifier.height(6.dp))
//
//
//        Text(
//            text = "Reset your password",
//            fontSize = 20.sp,
//            fontWeight = FontWeight.SemiBold,
//            color = Color(0xFF1A2B3C)
//        )
//
//        Spacer(modifier = Modifier.height(6.dp))
//
//        Text(
//            text = "Enter your registered email to receive a reset link.",
//            fontSize = 14.sp,
//            color = Color.Gray,
//            lineHeight = 20.sp
//        )
//
//        Spacer(modifier = Modifier.height(30.dp))
//
//
//        Text(
//            text = "Email",
//            fontSize = 14.sp,
//            fontWeight = FontWeight.Medium,
//            color = Color(0xFF1A2B3C)
//        )
//
//        Spacer(modifier = Modifier.height(6.dp))
//
//
//
//        OutlinedTextField(
//            value = "",
//            onValueChange = {},
//            placeholder = { Text("Enter your Email") },
//            leadingIcon = {
//                Icon(
//                    imageVector = Icons.Default.Email,
//                    contentDescription = "Email icon",
//                    tint = Color.Gray
//                )
//            },
//            singleLine = true,
//            shape = RoundedCornerShape(50.dp),
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(56.dp)
//        )
//
//        Spacer(modifier = Modifier.height(36.dp))
//
//
//        Button(
//            onClick = {},
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(56.dp),
//            shape = RoundedCornerShape(50.dp),
//            colors = ButtonDefaults.buttonColors(containerColor = Teal)
//        ) {
//            Text(
//                text = "Send Reset Link",
//                fontSize = 16.sp,
//                fontWeight = FontWeight.SemiBold,
//                color = Color.White
//            )
//        }
//
//        Spacer(modifier = Modifier.height(28.dp))
//
//
//        Row (
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.Center
//        ) {
//            Text(
//                text = "Remember your password? ",
//                color = Color.Gray,
//                fontSize = 14.sp
//            )
//            Text(
//                text = "Login",
//                color = Teal,
//                fontWeight = FontWeight.SemiBold,
//                fontSize = 14.sp
//            )
//        }
//    }
//}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordPreview() {
    ForgotPasswordScreen()
}