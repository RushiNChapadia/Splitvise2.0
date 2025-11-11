package com.code4galaxy.splitvise.presentation.view.feature.groupdetailscreen

import android.util.Log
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
import com.code4galaxy.splitvise.presentation.viewmodel.MemberBalanceUiModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*


private fun norm(id: String?): String = id?.trim().orEmpty()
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
    val members by viewModel.members.collectAsState() // List<UserDto>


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
            members = members
        )
    }
}

@Composable
fun GroupDetailsContent(
    modifier: Modifier = Modifier,
    state: ExpenseUiState,
    groupName: String,
    members: List<UserDto>
) {


    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""
    val userMap = remember(members) { members.associateBy { it.userId } }



    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7FAFA))
    ) {
        // ===== Header (Splitwise-style) =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Teal)
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
//            Column {
//                Text(
//                    text = groupName,
//                    color = Color.White,
//                    fontSize = 22.sp,
//                    fontWeight = FontWeight.Bold
//                )
//
//                Spacer(modifier = Modifier.height(4.dp))
//                val me = remember(currentUserId) { norm(currentUserId) }
//
//                // Build per-member balances from the current user's perspective
//                val memberBalances = remember(state.expenses, currentUserId, members) {
//                    calculateMemberBalances(state.expenses, currentUserId, members.map { it.userId })
//                }.filter { it.userId != currentUserId }   // ensure no self slips through
//
//
//                // Split into "they owe you" (positive) and "you owe them" (negative)
//                val (theyOweYou, youOweThem) = remember(memberBalances) {
//                    memberBalances.partition { it.amount > 0.0 }
//                }
////                LaunchedEffect(memberBalances, currentUserId) {
////                    Log.d("BalancesDEBUG", "current=$currentUserId; balances=" +
////                            memberBalances.joinToString { "${it.userId}:${"%.2f".format(it.amount)}" })
////                }
//                LaunchedEffect(memberBalances, me) {
//                    android.util.Log.d(
//                        "BalancesDEBUG",
//                        buildString {
//                            append("me=").append(me).append(" len=").append(me.length).append("; ")
//                            memberBalances.forEach { mb ->
//                                val id = norm(mb.userId)
//                                append(" [id=").append(id)
//                                    .append(" len=").append(id.length)
//                                    .append(" eqMe=").append(id == me)
//                                    .append(" amt=").append("%.2f".format(mb.amount))
//                                    .append(" name=").append(id.toDisplayName(userMap, me))
//                                    .append("]")
//                            }
//                        }
//                    )
//                }
//
//
//
//                // Helper to render a single line like "Alice owes you $12.50" or "You owe Bob $8.00"
//                @Composable
//                fun BalanceLine(name: String, textColor: Color, label: String, amount: Double) {
//                    Text(
//                        text = "$name $label $${"%.2f".format(kotlin.math.abs(amount))}",
//                        color = textColor,
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                }
//
//                if (theyOweYou.isEmpty() && youOweThem.isEmpty()) {
//                    Text(
//                        text = "All settled up!",
//                        color = Color.White,
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                } else {
//                    val maxLines = 3
//
//                    // 1) Who owes you
//                    theyOweYou
//                        .sortedByDescending { it.amount }
//                        .take(maxLines)
//                        .forEach { mb ->
//                            val name = mb.userId.toDisplayName(userMap, currentUserId)
//                            BalanceLine(
//                                name = name,
//                                textColor = Color(0xFFC8E6C9), // greenish
//                                label = "owes you",
//                                amount = mb.amount
//                            )
//                        }
//                    val remainingOweYou = (theyOweYou.size - maxLines).coerceAtLeast(0)
//                    if (remainingOweYou > 0) {
//                        Text(
//                            text = "+$remainingOweYou more owe you",
//                            color = Color(0xFFC8E6C9),
//                            fontSize = 14.sp,
//                            fontWeight = FontWeight.Medium
//                        )
//                    }
//
//                    if (theyOweYou.isNotEmpty() && youOweThem.isNotEmpty()) {
//                        Spacer(modifier = Modifier.height(2.dp))
//                    }
//
//                    // 2) You owe whom
//                    youOweThem
//                        .sortedByDescending { -it.amount } // negative numbers → sort by absolute desc
//                        .take(maxLines)
//                        .forEach { mb ->
//                            val name = mb.userId.toDisplayName(userMap, currentUserId)
//                            BalanceLine(
//                                name = name,
//                                textColor = Color(0xFFFFF59D), // yellowish
//                                label = "— you owe",
//                                amount = mb.amount // negative; BalanceLine uses abs()
//                            )
//                        }
//                    val remainingYouOwe = (youOweThem.size - maxLines).coerceAtLeast(0)
//                    if (remainingYouOwe > 0) {
//                        Text(
//                            text = "+$remainingYouOwe more you owe",
//                            color = Color(0xFFFFF59D),
//                            fontSize = 14.sp,
//                            fontWeight = FontWeight.Medium
//                        )
//                    }
//
//                    // Optional: show net at the end
//                    val netHeader = theyOweYou.sumOf { it.amount } + youOweThem.sumOf { it.amount }
//                    if (netHeader != 0.0) {
//                        Spacer(modifier = Modifier.height(2.dp))
//                        Text(
//                            text = if (netHeader > 0)
//                                "Net: you are owed $${"%.2f".format(netHeader)}"
//                            else
//                                "Net: you owe $${"%.2f".format(kotlin.math.abs(netHeader))}",
//                            color = Color.White,
//                            fontSize = 14.sp,
//                            fontWeight = FontWeight.Medium
//                        )
//                    }
//                }
//            }
            Text(
                text = groupName,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // ===== Tabs row =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryTab(text = "Settle up", isPrimary = true)
            SummaryTab(text = "Balances")
        }

        // ===== Expenses grouped by month (newest first) =====
        val sortedExpenses = state.expenses.sortedByDescending { it.date }
        val grouped = linkedMapOf<String, MutableList<Expense>>()
        sortedExpenses.forEach { expense ->
            val month = expense.getFormattedMonthYear()
            grouped.getOrPut(month) { mutableListOf() }.add(expense)
        }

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

// ===== UI components =====

@Composable
fun SummaryTab(text: String, isPrimary: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isPrimary) Color(0xFFFF7043) else Color.White,
        shadowElevation = if (isPrimary) 4.dp else 1.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.height(34.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isPrimary) Color.White else Color.DarkGray,
                fontSize = 13.sp,
                fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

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

    // Prefer shares if present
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

    val payerName = payerId.toDisplayName(userMap, currentUserId)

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
            // Date column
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

            // Middle: title + paidBy
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF37474F)
                    )
                )
                Text(
                    text = paidByText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.Gray
                    )
                )
            }

            // Right: you borrowed / you lent
            if (label.isNotEmpty()) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = labelColor
                    )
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

// ===== Helpers & balance logic (userIds-based) =====

private fun String.toDisplayName(
    userMap: Map<String, UserDto>,
    currentUserId: String
): String {
    val me = norm(currentUserId)
    val id = norm(this)

    if (id.isBlank()) return "Unknown"
    if (id == me) return "You"
    val user = userMap[id]
    val name = user?.name?.takeIf { it.isNotBlank() }
    val emailName = user?.email?.substringBefore("@")
    return name ?: emailName ?: id
}

fun calculateMemberBalances(
    expenses: List<Expense>,
    currentUserId: String,
    members: List<String>
): List<MemberBalanceUiModel> {
    val me = norm(currentUserId)
    val balances = mutableMapOf<String, Double>()

    expenses.forEach { expense ->
        val payer = norm(expense.paidBy)
        expense.shares.forEach { share ->
            val userId = norm(share.userId)
            val amount = share.amountOwed ?: 0.0

            // If share references no user, skip
            if (userId.isBlank()) return@forEach

            // From current user's perspective:
            // Positive → they owe me; Negative → I owe them
            if (payer == me && userId != me) {
                balances[userId] = (balances[userId] ?: 0.0) + amount
            }
            if (userId == me && payer != me) {
                balances[payer] = (balances[payer] ?: 0.0) - amount
            }
        }
    }

    // Drop self keys & zeros (even if data contained a self-share)
    return balances
        .filter { (userId, amt) -> norm(userId) != me && amt != 0.0 }
        .map { (userId, amt) ->
            MemberBalanceUiModel(
                userName = userId,
                userId = norm(userId),
                amount = amt
            )
        }
}




fun Expense.getFormattedMonthYear(): String {
    val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    return sdf.format(Date(this.date))
}
