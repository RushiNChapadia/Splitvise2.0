package com.code4galaxy.splitvise.presentation.view.feature.groupdetailscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiState
import com.code4galaxy.splitvise.presentation.view.theme.Teal
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.MemberBalanceUiModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(
    groupId: String,
    onAddExpense: () -> Unit,
    onBack: () -> Unit,
    viewModel: ExpenseViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val groupName by viewModel.groupName.collectAsState()

    LaunchedEffect(groupId) {
        viewModel.loadGroupName(groupId)
        viewModel.submitIntent(ExpenseIntent.LoadExpenses(groupId))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupName, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Teal)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpense,
                containerColor = Teal
            ) {
                Icon(Icons.Default.ReceiptLong, contentDescription = "Add Expense", tint = Color.White)
            }
        }
    ) { padding ->
        GroupDetailsContent(
            modifier = Modifier.padding(padding),
            state = state
        )
    }
}

@Composable
fun GroupDetailsContent(
    modifier: Modifier = Modifier,
    state: ExpenseUiState
) {
    val auth = FirebaseAuth.getInstance()
    val currentUserName =
        auth.currentUser?.displayName ?: auth.currentUser?.email?.substringBefore("@") ?: "You"

    val memberNames = state.expenses.flatMap { it.splitAmong }.distinct()
    val memberBalances = calculateMemberBalances(state.expenses, currentUserName, memberNames)
    val (totalOwe, totalOwed) = calculateBalance(state.expenses, currentUserName)
    val mainBalance = findPrimaryBalance(state.expenses, currentUserName)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7FAFA))
    ) {
        // ===== Summary Section =====
        Column(modifier = Modifier.padding(16.dp)) {
            if (mainBalance != null) {
                val (person, amount) = mainBalance
                if (amount > 0) {
                    Text(
                        text = "You owe $person ₹${"%.2f".format(amount)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "$person lent you ₹${"%.2f".format(amount)}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )
                } else {
                    Text(
                        text = "$person owes you ₹${"%.2f".format(-amount)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "You lent $person ₹${"%.2f".format(-amount)}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )
                }
            } else {
                Text(
                    text = "All settled up!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "No pending balances",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Settle up", true)
                ActionButton("Balances")
            }
        }

        // ===== Sort & Group Expenses =====
        val sortedExpenses = state.expenses.sortedByDescending { it.date }

        val grouped = linkedMapOf<String, MutableList<Expense>>()
        sortedExpenses.forEach { expense ->
            val month = expense.getFormattedMonthYear()
            grouped.getOrPut(month) { mutableListOf() }.add(expense)
        }

        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            grouped.forEach { (month, expenses) ->
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = month,
                        color = Teal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(expenses) { expense ->
                    ExpenseItem(expense, currentUserName)
                }
            }
        }
    }
}

@Composable
fun ActionButton(text: String, isPrimary: Boolean = false) {
    Button(
        onClick = { },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPrimary) Teal else Color.White,
            contentColor = if (isPrimary) Color.White else Color.Black
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = ButtonDefaults.buttonElevation(2.dp)
    ) { Text(text) }
}

@Composable
fun ExpenseItem(expense: Expense, currentUserName: String) {
    val payerIsYou = expense.paidBy.equals(currentUserName, ignoreCase = true)
    val youInvolved = expense.splitAmong.any { it.equals(currentUserName, ignoreCase = true) }

    val youOwe = !payerIsYou && youInvolved
    val owesYou = payerIsYou && expense.splitAmong.size > 1
    val amountPerPerson = expense.amount / expense.splitAmong.size

    val rightLabel = when {
        youOwe -> "You owe"
        owesYou -> "You lent"
        else -> ""
    }

    val amountColor = when {
        youOwe -> Color(0xFFD32F2F)
        owesYou -> Color(0xFF2E7D32)
        else -> Color.Gray
    }

    val paidByText = if (payerIsYou)
        "You paid ₹${"%.2f".format(expense.amount)}"
    else
        "${expense.paidBy} paid ₹${"%.2f".format(expense.amount)}"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = null,
                    tint = Color.Gray.copy(alpha = 0.8f),
                    modifier = Modifier
                        .size(22.dp)
                        .padding(end = 10.dp)
                )
                Column {
                    Text(
                        text = expense.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                    )
                    Text(
                        text = paidByText,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (rightLabel.isNotEmpty()) {
                    Text(
                        text = rightLabel,
                        color = amountColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "₹${"%.2f".format(amountPerPerson)}",
                        color = amountColor,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        Divider(
            color = Color(0xFFBDBDBD),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// ====== Balance Logic ======

fun calculateBalance(expenses: List<Expense>, currentUserName: String): Pair<Double, Double> {
    var totalOwe = 0.0
    var totalOwed = 0.0

    expenses.forEach { expense ->
        val payer = expense.paidBy
        expense.shares.forEach { share ->
            val user = share.userId ?: return@forEach
            val amount = share.amountOwed ?: 0.0
            if (user.equals(currentUserName, ignoreCase = true) && !payer.equals(currentUserName, ignoreCase = true))
                totalOwe += amount
            if (payer.equals(currentUserName, ignoreCase = true) && !user.equals(currentUserName, ignoreCase = true))
                totalOwed += amount
        }
    }
    return totalOwe to totalOwed
}

fun calculateMemberBalances(
    expenses: List<Expense>,
    currentUserName: String,
    members: List<String>
): List<MemberBalanceUiModel> {
    val balances = mutableMapOf<String, Double>()

    expenses.forEach { expense ->
        val payer = expense.paidBy
        expense.shares.forEach { share ->
            val user = share.userId ?: return@forEach
            val amount = share.amountOwed ?: 0.0

            if (payer.equals(currentUserName, ignoreCase = true) && !user.equals(currentUserName, ignoreCase = true))
                balances[user] = (balances[user] ?: 0.0) + amount

            if (user.equals(currentUserName, ignoreCase = true) && !payer.equals(currentUserName, ignoreCase = true))
                balances[payer] = (balances[payer] ?: 0.0) - amount
        }
    }

    return balances.filterValues { it != 0.0 }
        .map { (name, amt) -> MemberBalanceUiModel(userName = name, userId = name, amount = amt) }
}

fun findPrimaryBalance(expenses: List<Expense>, currentUserName: String): Pair<String, Double>? {
    val balances = mutableMapOf<String, Double>()
    for (expense in expenses) {
        val paidBy = expense.paidBy
        val amountPerPerson = expense.amount / expense.splitAmong.size
        for (user in expense.splitAmong) {
            if (!user.equals(paidBy, ignoreCase = true)) {
                balances[paidBy] = (balances[paidBy] ?: 0.0) + amountPerPerson
                balances[user] = (balances[user] ?: 0.0) - amountPerPerson
            }
        }
    }

    val net = balances[currentUserName] ?: 0.0
    return when {
        net > 0 -> {
            val owesYou = balances.filterValues { it < 0 }.minByOrNull { it.value }
            owesYou?.key?.let { it to net }
        }
        net < 0 -> {
            val oweTo = balances.filterValues { it > 0 }.maxByOrNull { it.value }
            oweTo?.key?.let { it to -net }
        }
        else -> null
    }
}

fun Expense.getFormattedMonthYear(): String {
    val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    return sdf.format(Date(this.date))
}
