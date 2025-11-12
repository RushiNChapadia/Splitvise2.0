package com.code4galaxy.splitvise.presentation.view.feature.expense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    val userNames by settlementViewModel.userNames.collectAsState()
    val isLoading by settlementViewModel.isLoading.collectAsState()

    var showPaymentDialog by remember { mutableStateOf(false) }
    var selectedUserId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        settlementViewModel.loadUserBalances()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 0.dp, horizontal = 24.dp)
    ) {

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            if (balances.isEmpty()) {
                // No balances to show
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "All settled up! 🎉",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            } else {
                // Split balances into two categories
                val youOwe = balances.filter { it.value < 0 }
                val theyOweYou = balances.filter { it.value > 0 }

                // Scrollable list of users with balances
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // You owe section
                    if (youOwe.isNotEmpty()) {
                        item {
                            Text(
                                text = "You owe",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD32F2F),
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        items(youOwe.toList()) { (userId, balance) ->
                            UserBalanceItem(
                                userName = userNames[userId] ?: userId,
                                balance = balance,
                                onPayClick = {
                                    selectedUserId = userId
                                    showPaymentDialog = true
                                }
                            )
                        }
                    }

                    // They owe you section
                    if (theyOweYou.isNotEmpty()) {
                        item {
                            Text(
                                text = "People owe you",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF388E3C),
                                modifier = Modifier.
                                padding(
                                    vertical = if (youOwe.isNotEmpty()) 16.dp else 8.dp
                                )
                            )
                        }
                        items(theyOweYou.toList()) { (userId, balance) ->
                            UserBalanceItem(
                                userName = userNames[userId] ?: userId,
                                balance = balance,
                                onPayClick = {
                                    selectedUserId = userId
                                    showPaymentDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Payment Dialog
    if (showPaymentDialog && selectedUserId != null) {
        PaymentDialog(
            userName = userNames[selectedUserId] ?: selectedUserId!!,
            balance = balances[selectedUserId] ?: 0.0,
            onDismiss = {
                showPaymentDialog = false
                selectedUserId = null
            },
            onConfirm = { amount, note ->
                settlementViewModel.settleAmount(selectedUserId!!, amount, note)
                showPaymentDialog = false
                selectedUserId = null
                onSettled()
            }
        )
    }
}

@Composable
fun UserBalanceItem(
    userName: String,
    balance: Double,
    onPayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine the relationship and colors
    val youOwe = balance < 0
    val amountValue = abs(balance)

    val balanceColor = if (youOwe) Color(0xFFD32F2F) else Color(0xFF388E3C)
    val backgroundColor = if (youOwe) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)

    val relationshipText = if (youOwe) {
        "You owe $userName"
    } else {
        "$userName owes you"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = relationshipText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Text(
                    text = "$${"%.2f".format(amountValue)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = balanceColor,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Action button
            OutlinedButton(
                onClick = onPayClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = balanceColor
                )
            ) {
                Text(
                    text = if (youOwe) "Pay" else "Record payment",
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun PaymentDialog(
    userName: String,
    balance: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val youOwe = balance < 0
    val maxAmount = abs(balance)

    val title = if (youOwe) {
        "Record payment to $userName"
    } else {
        "Record payment from $userName"
    }

    val description = if (youOwe) {
        "You owe $${"%.2f".format(maxAmount)}"
    } else {
        "$userName owes you $${"%.2f".format(maxAmount)}"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Amount input
                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                        showError = false
                    },
                    label = { Text("Amount") },
                    placeholder = { Text("0.00") },
                    leadingIcon = { Text("$", fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Enter amount between $0.01 and $${"%.2f".format(maxAmount)}") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick amount buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickAmounts = listOf(
                        maxAmount / 2,
                        maxAmount
                    )

                    quickAmounts.forEach { quickAmount ->
                        OutlinedButton(
                            onClick = { amount = "%.2f".format(quickAmount) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (quickAmount == maxAmount) "Full amount" else "Half",
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Note input
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("Add a note...") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull() ?: 0.0
                    if (amountValue > 0 && amountValue <= maxAmount) {
                        onConfirm(amountValue, note)
                    } else {
                        showError = true
                    }
                }
            ) {
                Text("Record payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}