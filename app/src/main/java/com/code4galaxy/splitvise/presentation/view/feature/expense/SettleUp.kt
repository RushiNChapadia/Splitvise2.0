package com.code4galaxy.splitvise.presentation.view.feature.expense

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.presentation.viewmodel.FriendViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.SettlementViewModel
import com.code4galaxy.splitvise.presentation.view.theme.Green

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettleUpScreen(
    friendId: String = "",
    onSettled: () -> Unit = {},
    friendViewModel: FriendViewModel = hiltViewModel(),
    settlementViewModel: SettlementViewModel = hiltViewModel()
) {
    val friendsState by friendViewModel.state.collectAsState()
    var selectedFriend by remember { mutableStateOf<Friend?>(null) }
    var amount by remember { mutableStateOf("0.0") }
    var note by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Settle Up",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(40.dp))


        Text(
            text = "Who paid you?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(24.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(friendsState.friends) { friend ->
                FriendAvatar(
                    friend = friend,
                    isSelected = selectedFriend?.id == friend.id,
                    onClick = { selectedFriend = friend }
                )
            }


            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .border(1.dp, Color.Gray.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.outline_add_24),
                            contentDescription = "Add",
                            tint = Color.Gray,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add",
                        fontSize = 13.sp,
                        color = Color.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Amount",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { value ->
                if (value.all { it.isDigit() || it == '.' }) amount = value
            },
            placeholder = {
                Text(
                    "$ 0.00",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray.copy(alpha = 0.5f)
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .border(1.dp, Color.LightGray.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
        )

        Spacer(modifier = Modifier.height(32.dp))


        Text(
            text = "Note (Optional)",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            placeholder = { Text("e.g., Settled food or cab expense") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .border(1.dp, Color.LightGray.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
        )

        Spacer(modifier = Modifier.weight(1f))


        Button(
            onClick = {
                selectedFriend?.let { friend ->
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        settlementViewModel.settleFriend(friend, amt, note)
                        amount = "0.0"
                        note = ""
                        selectedFriend = null
                        showDialog = true
                    }
                }
            },
            enabled = selectedFriend != null && amount.toDoubleOrNull() ?: 0.0 > 0.0,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(50.dp)
        ) {
            Text(
                text = "Mark as Settled",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Success Dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        showDialog = false
                        onSettled()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green,
                        contentColor = Color.Black
                    )
                ) { Text("Okay") }
            },
            title = { Text("Settled Successfully") },
            text = { Text("Your payment has been settled successfully.") }
        )
    }
}

@Composable
fun FriendAvatar(friend: Friend, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        val borderColor = if (isSelected) Green else Color.Transparent
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .border(2.dp, borderColor, CircleShape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            if (friend.imageUrl.isNotBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(friend.imageUrl),
                    contentDescription = "Profile",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.outline_account_circle_24),
                    contentDescription = "Default Profile",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(friend.name, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}
