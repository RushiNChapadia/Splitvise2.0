//package com.code4galaxy.splitvise.presentation.view.feature.expense
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.code4galaxy.splitvise.R
//import com.code4galaxy.splitvise.data.datamodel.Person
//import com.code4galaxy.splitvise.presentation.view.theme.Green
//
//@Composable
//fun SettleUpScreen(
//    friendId: String,
//    onSettled: () -> Unit,
//    onClose: () -> Unit = {}
//) {
//    var selectedPersonIndex by remember { mutableIntStateOf(0) }
//    var amount by remember { mutableStateOf("") }
//    var note by remember { mutableStateOf("") }
//
//    val people = remember {
//        listOf(
//            Person("Jane D.", true),
//            Person("John S.", false),
//            Person("Alex R.", false),
//            Person("Emily W.", false)
//        )
//    }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(Color(0xFFF5F5F5))
//            .padding(24.dp)
//    ) {
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            IconButton(onClick = onClose) {
//                Icon(
//                    painter = painterResource(id = R.drawable.baseline_close_24),
//                    contentDescription = "Close",
//                    tint = Color.Black,
//                    modifier = Modifier.size(28.dp)
//                )
//            }
//
//            Text(
//                text = "Settle Up",
//                fontSize = 22.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black
//            )
//
//            Spacer(modifier = Modifier.size(28.dp))
//        }
//
//        Spacer(modifier = Modifier.height(40.dp))
//
//        Text(
//            text = "Who paid you?",
//            fontSize = 28.sp,
//            fontWeight = FontWeight.Bold,
//            color = Color.Black
//        )
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            people.forEachIndexed { index, person ->
//                PersonAvatar(
//                    person = person.copy(isSelected = index == selectedPersonIndex),
//                    onClick = { selectedPersonIndex = index },
//                    modifier = Modifier.weight(1f)
//                )
//            }
//
//            Column(
//                modifier = Modifier.weight(1f),
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                Box(
//                    modifier = Modifier
//                        .size(60.dp)
//                        .background(
//                            Color.White,
//                            shape = androidx.compose.foundation.shape.CircleShape
//                        )
//                        .padding(1.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.outline_add_24),
//                        contentDescription = "Add",
//                        tint = Color.Gray,
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//                Spacer(modifier = Modifier.height(8.dp))
//                Text(
//                    text = "Add",
//                    fontSize = 13.sp,
//                    fontWeight = FontWeight.Medium,
//                    color = Color.Black
//                )
//            }
//        }
//
//        Spacer(modifier = Modifier.height(40.dp))
//
//        Text(
//            text = "Amount",
//            fontSize = 18.sp,
//            fontWeight = FontWeight.SemiBold,
//            color = Color.Black
//        )
//
//        Spacer(modifier = Modifier.height(12.dp))
//
//        OutlinedTextField(
//            value = amount,
//            onValueChange = { amount = it },
//            placeholder = {
//                Text(
//                    "$ 24.50",
//                    fontSize = 32.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.Gray.copy(alpha = 0.5f)
//                )
//            },
//            textStyle = LocalTextStyle.current.copy(
//                fontSize = 32.sp,
//                fontWeight = FontWeight.Bold
//            ),
//            singleLine = true,
//            colors = OutlinedTextFieldDefaults.colors(
//                focusedContainerColor = Color.White,
//                unfocusedContainerColor = Color.White,
//                focusedBorderColor = Color.Transparent,
//                unfocusedBorderColor = Color.Transparent,
//                cursorColor = Green
//            ),
//            shape = RoundedCornerShape(16.dp),
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(80.dp)
//        )
//
//        Spacer(modifier = Modifier.height(32.dp))
//
//        Text(
//            text = "Note (Optional)",
//            fontSize = 18.sp,
//            fontWeight = FontWeight.SemiBold,
//            color = Color.Black
//        )
//
//        Spacer(modifier = Modifier.height(12.dp))
//
//        OutlinedTextField(
//            value = note,
//            onValueChange = { note = it },
//            placeholder = {
//                Text(
//                    "e.g., Venmo for dinner",
//                    color = Color.Gray.copy(alpha = 0.6f)
//                )
//            },
//            singleLine = true,
//            colors = OutlinedTextFieldDefaults.colors(
//                focusedContainerColor = Color.White,
//                unfocusedContainerColor = Color.White,
//                focusedBorderColor = Color.Transparent,
//                unfocusedBorderColor = Color.Transparent,
//                cursorColor = Green
//            ),
//            shape = RoundedCornerShape(16.dp),
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(60.dp)
//        )
//
//        Spacer(modifier = Modifier.weight(1f))
//
//        Button(
//            onClick = onSettled,
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(56.dp),
//            colors = ButtonDefaults.buttonColors(
//                containerColor = Green,
//                contentColor = Color.Black
//            ),
//            shape = RoundedCornerShape(16.dp)
//        ) {
//            Text(
//                "Mark as Settled",
//                fontSize = 18.sp,
//                fontWeight = FontWeight.Bold
//            )
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun SettleUpScreenPreview() {
//    SettleUpScreen(
//        friendId = "1",
//        onSettled = {},
//        onClose = {}
//    )
//}

package com.code4galaxy.splitvise.presentation.view.feature.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.Person
import com.code4galaxy.splitvise.presentation.viewmodel.SettlementViewModel
import com.code4galaxy.splitvise.presentation.view.theme.Green

@Composable
fun SettleUpScreen(
    friendId: String,
    onSettled: () -> Unit,
    onClose: () -> Unit = {},
    viewModel: SettlementViewModel? = null
) {
    val settlementViewModel = viewModel ?: hiltViewModel<SettlementViewModel>()

    var selectedPersonIndex by remember { mutableIntStateOf(0) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val people = remember {
        listOf(
            Person("Jane D.", true),
            Person("John S.", false),
            Person("Alex R.", false),
            Person("Emily W.", false)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_close_24),
                    contentDescription = "Close",
                    tint = Color.Black,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = "Settle Up",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.size(28.dp))
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Who paid you?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            people.forEachIndexed { index, person ->
                PersonAvatar(
                    person = person.copy(isSelected = index == selectedPersonIndex),
                    onClick = { selectedPersonIndex = index },
//                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(Color.White, shape = RoundedCornerShape(50))
                        .padding(1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.outline_add_24),
                        contentDescription = "Add",
                        tint = Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Add",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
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
            onValueChange = { amount = it },
            placeholder = {
                Text(
                    "$ 24.50",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray.copy(alpha = 0.5f)
                )
            },
            textStyle = LocalTextStyle.current.copy(
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            ),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = Green
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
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
            placeholder = {
                Text(
                    "e.g., Venmo for dinner",
                    color = Color.Gray.copy(alpha = 0.6f)
                )
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = Green
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val amt = amount.toDoubleOrNull() ?: 0.0
                settlementViewModel.addDummySettlement(
                    fromUserId = "user_1",
                    toUserId = people[selectedPersonIndex].name,
                    amount = amt,
                    note = note
                )
                onSettled()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                "Mark as Settled",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun PersonAvatar(person: Person, onClick: () -> Unit) {
    TODO("Not yet implemented")
}

//@Preview(showBackground = true)
//@Composable
//fun SettleUpScreenPreview() {
//    SettleUpScreen(
//        friendId = "1",
//        onSettled = {},
//        onClose = {},
//        viewModel = null
//    )
//}
