package com.code4galaxy.splitvise.presentation.view.feature.expense

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.SettlementViewModel
import kotlin.math.abs

@Composable
fun SettleUpScreen(
    onSettled: () -> Unit = {},
    settlementViewModel: SettlementViewModel = hiltViewModel()
) {
    val balances by settlementViewModel.balances.collectAsState()
    val isLoading by settlementViewModel.isLoading.collectAsState()

    var selectedUserId by remember { mutableStateOf<String?>(null) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        settlementViewModel.loadUserBalances()
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Settle Up", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else {
            // Show list of users with balances
            balances.forEach { (userId, balance) ->
                UserBalanceItem(
                    userId = userId,
                    balance = balance,
                    isSelected = userId == selectedUserId,
                    onSelect = { selectedUserId = userId }
                )
            }

            Spacer(Modifier.height(24.dp))

            // Amount input
            selectedUserId?.let { selectedId ->
                val currentBalance = balances[selectedId] ?: 0.0
                val maxAmount = if (currentBalance > 0) currentBalance else -currentBalance

                Text("Amount to settle (max: $${"%.2f".format(maxAmount)})")

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("Note (optional)") }
                )

                Button(
                    onClick = {
                        val amtValue = amount.toDoubleOrNull() ?: 0.0
                        if (amtValue > 0 && amtValue <= maxAmount) {
                            settlementViewModel.settleAmount(selectedId, amtValue, note)
                            onSettled()
                        }
                    },
                    enabled = (amount.toDoubleOrNull() ?: 0.0) > 0.0
                ) {
                    Text("Settle")
                }
            }
        }
    }
}

@Composable
fun UserBalanceItem(
    userId: String,
    balance: Double,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val balanceColor = if (balance > 0) Color(0xFF2E7D32) else Color(0xFFD35400)
    val balanceText = if (balance > 0) "owes you" else "you owe"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFE0F2F1) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = userId, // Replace with actual username lookup
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = balanceText,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = "$${"%.2f".format(abs(balance))}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = balanceColor
            )
        }
    }
}