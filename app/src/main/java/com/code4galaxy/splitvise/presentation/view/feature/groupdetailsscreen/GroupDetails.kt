package com.code4galaxy.splitvise.presentation.view.feature.groupdetailscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiState
import com.code4galaxy.splitvise.presentation.view.theme.Teal
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel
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
    val members by viewModel.members.collectAsState()

    LaunchedEffect(groupId) {
        viewModel.loadGroupName(groupId)
        viewModel.loadMembers(groupId)
        viewModel.submitIntent(ExpenseIntent.LoadExpenses(groupId))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                title = {},
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Teal)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpense,
                containerColor = Teal
            ) {
                Icon(
                    Icons.Default.ReceiptLong,
                    contentDescription = "Add Expense",
                    tint = Color.White
                )
            }
        }
    ) { padding ->
        GroupDetailsContent(
            modifier = Modifier.padding(padding),
            state = state,
            groupName = groupName,
            members = members,
            viewModel = viewModel
        )
    }
}

@Composable
fun GroupDetailsContent(
    modifier: Modifier = Modifier,
    state: ExpenseUiState,
    groupName: String,
    members: List<UserDto>,
    viewModel: ExpenseViewModel
) {
    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""
    val userMap = remember(members) { members.associateBy { it.userId } }

    // Use ViewModel use-case helpers
    val memberBalances = viewModel.calculateBalancesForUi(currentUserId)
    val grouped = viewModel.groupExpensesByMonth()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7FAFA))
    ) {
        // ===== Header =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Teal)
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Column {
                Text(
                    text = groupName,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

//                Spacer(modifier = Modifier.height(4.dp))

//                // Sum positives (they owe you) and negatives (you owe them)
//                val youAreOwed = remember(memberBalances) {
//                    memberBalances.filter { it.amount > 0.0 }.sumOf { it.amount }
//                }
//                val youOwe = remember(memberBalances) {
//                    memberBalances.filter { it.amount < 0.0 }.sumOf { -it.amount }
//                }
//
//                when {
//                    youAreOwed > 0.0 -> Text(
//                        text = "You are owed $${"%.2f".format(youAreOwed)}",
//                        color = Color(0xFFC8E6C9),
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                    youOwe > 0.0 -> Text(
//                        text = "You owe $${"%.2f".format(youOwe)}",
//                        color = Color(0xFFFFF59D),
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                    else -> Text(
//                        text = "All settled up!",
//                        color = Color.White,
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                }
            }
        }

        // ===== Tabs row =====
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp, vertical = 12.dp),
//            horizontalArrangement = Arrangement.spacedBy(8.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
////            SummaryTab(text = "Settle up", isPrimary = true)
////            SummaryTab(text = "Balances")
//        }

        // ===== Expenses grouped by month =====
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            grouped.forEach { (month, expenses) ->
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = month,
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(expenses) { expense ->
                    ExpenseItemRow(
                        expense = expense,
                        currentUserId = currentUserId,
                        userMap = userMap
                    )
                }
            }
        }
    }
}

//@Composable
//fun SummaryTab(text: String, isPrimary: Boolean = false) {
//    Surface(
//        shape = RoundedCornerShape(20.dp),
//        color = if (isPrimary) Color(0xFFFF7043) else Color.White,
//        shadowElevation = if (isPrimary) 4.dp else 1.dp,
//        tonalElevation = 0.dp,
//        modifier = Modifier.height(34.dp)
//    ) {
//        Box(
//            modifier = Modifier
//                .padding(horizontal = 14.dp)
//                .fillMaxHeight(),
//            contentAlignment = Alignment.Center
//        ) {
//            Text(
//                text = text,
//                color = if (isPrimary) Color.White else Color.DarkGray,
//                fontSize = 13.sp,
//                fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Medium
//            )
//        }
//    }
//}

@Composable
fun ExpenseItemRow(
    expense: Expense,
    currentUserId: String,
    userMap: Map<String, UserDto>
) {
    val date = Date(expense.date)
    val month = SimpleDateFormat("MMM", Locale.getDefault()).format(date)
    val day = SimpleDateFormat("dd", Locale.getDefault()).format(date)

    val payerId = expense.paidBy
    val payerIsYou = payerId == currentUserId
    val youInvolved = expense.splitAmong.contains(currentUserId)

    val amountPerPerson =
        if (expense.splitAmong.isNotEmpty()) expense.amount / expense.splitAmong.size else 0.0

    val yourShareFromShares = expense.shares
        .firstOrNull { it.userId == currentUserId }
        ?.amountOwed

    val youBorrowed = when {
        payerIsYou -> 0.0
        !youInvolved -> 0.0
        yourShareFromShares != null -> yourShareFromShares
        else -> amountPerPerson
    }

    val youLent = when {
        !payerIsYou -> 0.0
        expense.shares.isNotEmpty() -> expense.shares
            .filter { it.userId != currentUserId }
            .sumOf { it.amountOwed ?: 0.0 }
        expense.splitAmong.size > 1 -> amountPerPerson * (expense.splitAmong.size - 1)
        else -> 0.0
    }

    val (label, labelColor, valueText) = when {
        youBorrowed > 0.0 -> Triple(
            "you borrowed",
            Color(0xFFD35400),
            "$${"%.2f".format(youBorrowed)}"
        )
        youLent > 0.0 -> Triple(
            "you lent",
            Color(0xFF2E7D32),
            "$${"%.2f".format(youLent)}"
        )
        else -> Triple("", Color.Gray, "")
    }

    val payerName = if (payerIsYou) "You" else userMap[payerId]?.name ?: "Unknown"

    val paidByText = if (payerIsYou)
        "You paid $${"%.2f".format(expense.amount)}"
    else
        "$payerName paid $${"%.2f".format(expense.amount)}"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.width(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = month,
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Text(
                    text = day,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF37474F)
                    )
                )
                Text(
                    text = paidByText,
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                )
            }

            if (label.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 8.dp)) {
                    Text(text = label, fontSize = 11.sp, color = labelColor)
                    Text(
                        text = valueText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = labelColor
                    )
                }
            }
        }

        Divider(
            color = Color(0xFFE0E0E0),
            thickness = 1.dp,
            modifier = Modifier.padding(start = 40.dp, top = 2.dp)
        )
    }
}
