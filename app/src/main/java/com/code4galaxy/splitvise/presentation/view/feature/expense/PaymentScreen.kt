package com.code4galaxy.splitvise.presentation.view.feature.expense

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.viewmodel.SettlementViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    userId: String,
    userName: String,
    balance: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit,
    settlementViewModel: SettlementViewModel = hiltViewModel()
) {
    var note by remember { mutableStateOf("") }
    var selectedGroupIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val balanceDetails by settlementViewModel.balanceDetails.collectAsState()
    val userBalanceDetail = balanceDetails[userId]

    val youOwe = balance < 0
    val maxAmount = abs(balance)
    val formattedMaxAmount = "%.2f".format(maxAmount)

    // --- THEME LOGIC ---
    val view = LocalView.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val isDark = isSystemInDarkTheme()

    DisposableEffect(Unit) {
        val window = (view.context as Activity).window
        val insetsController = WindowCompat.getInsetsController(window, view)
        val previousColor = window.statusBarColor
        val previousAppearance = insetsController.isAppearanceLightStatusBars
        window.statusBarColor = primaryColor.toArgb()
        insetsController.isAppearanceLightStatusBars = !isDark
        onDispose {
            window.statusBarColor = previousColor
            insetsController.isAppearanceLightStatusBars = previousAppearance
        }
    }

    // --- DATA CALCULATION ---
    val title = if (youOwe) stringResource(R.string.record_payment_to, userName)
    else stringResource(R.string.record_payment_from, userName)

    val description = if (youOwe) stringResource(R.string.you_owe_amount, "$$formattedMaxAmount")
    else stringResource(R.string.user_owes_you_amount, userName, "$$formattedMaxAmount")

    val allBreakdowns = userBalanceDetail?.breakdowns ?: emptyList()
    val settleableBreakdowns = if (youOwe) allBreakdowns.filter { it.amount < 0 }
    else allBreakdowns.filter { it.amount > 0 }
    val offsetBreakdowns = if (youOwe) allBreakdowns.filter { it.amount > 0 }
    else allBreakdowns.filter { it.amount < 0 }

    val settleableSelected = settleableBreakdowns.filter { selectedGroupIds.contains(it.groupId) }
        .sumOf { abs(it.amount) }
    val offsetAmount = offsetBreakdowns.sumOf { abs(it.amount) }

    // Logic for Offsets
    val willApplyOffset = settleableSelected >= offsetAmount && offsetAmount > 0 && selectedGroupIds.isNotEmpty()
    val selectedAmount = if (willApplyOffset) settleableSelected - offsetAmount else settleableSelected
    val formattedSelectedAmount = "%.2f".format(selectedAmount)

    val buttonText = if (youOwe) stringResource(R.string.pay_user_amount, userName, "$$formattedSelectedAmount")
    else stringResource(R.string.record_payment_from_user, userName, "$$formattedSelectedAmount")

    val selectedGroupNames = settleableBreakdowns
        .filter { selectedGroupIds.contains(it.groupId) }
        .map { it.groupName }

    // Include offset groups in the note if they are being auto-settled
    val offsetGroupNames = if (willApplyOffset) {
        offsetBreakdowns.map { it.groupName }
    } else {
        emptyList()
    }

    val allInvolvedGroups = selectedGroupNames + offsetGroupNames
    val groupListString = allInvolvedGroups.joinToString(", ")

    val autoGeneratedNote = remember(selectedGroupIds, willApplyOffset) {
        if (selectedGroupIds.isEmpty()) {
            ""
        } else {
            if (youOwe) {
                // Paying logic
                "Settling $groupListString with $userName"
            } else {
                // Receiving logic
                "$userName settled $groupListString with you"
            }
        }
    }

    // Update the note text whenever the auto-generated text changes
    LaunchedEffect(autoGeneratedNote) {
        if (autoGeneratedNote.isNotEmpty()) {
            note = autoGeneratedNote
        } else if (selectedGroupIds.isEmpty()) {
            note = "" // Clear note if nothing is selected
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_close_24),
                            contentDescription = stringResource(R.string.cancel)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            // 1. SCROLLABLE CONTENT
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Balance Summary Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Text(
                        text = description,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (youOwe) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.select_groups_to_settle),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Groups Selection
                if (settleableBreakdowns.isNotEmpty() || offsetBreakdowns.isNotEmpty()) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        // Settle All
                        if (settleableBreakdowns.isNotEmpty()) {
                            GroupSettlementOption(
                                groupName = stringResource(R.string.settle_all_groups),
                                amount = settleableBreakdowns.sumOf { abs(it.amount) },
                                isSelected = selectedGroupIds.size == settleableBreakdowns.size && settleableBreakdowns.all { selectedGroupIds.contains(it.groupId) },
                                onClick = {
                                    selectedGroupIds = if (selectedGroupIds.size == settleableBreakdowns.size && settleableBreakdowns.all { selectedGroupIds.contains(it.groupId) }) {
                                        emptySet()
                                    } else {
                                        settleableBreakdowns.map { it.groupId }.toSet()
                                    }
                                },
                                isAllOption = true,
                                isNegativeAmount = youOwe
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // Individual Groups
                        settleableBreakdowns.forEachIndexed { index, breakdown ->
                            GroupSettlementOption(
                                groupName = breakdown.groupName,
                                amount = breakdown.amount,
                                isSelected = selectedGroupIds.contains(breakdown.groupId),
                                onClick = {
                                    selectedGroupIds = if (selectedGroupIds.contains(breakdown.groupId)) {
                                        selectedGroupIds - breakdown.groupId
                                    } else {
                                        selectedGroupIds + breakdown.groupId
                                    }
                                },
                                isNegativeAmount = breakdown.amount < 0,
                                isEnabled = true
                            )
                            if (index < settleableBreakdowns.size - 1) Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Offset Groups
                        if (offsetBreakdowns.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = "Offsetting amounts",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                                if (willApplyOffset) {
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Auto-settling",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            if (willApplyOffset) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Text(
                                            text = "These groups will be auto-settled ($${"%.2f".format(offsetAmount)} offset)",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            offsetBreakdowns.forEachIndexed { index, breakdown ->
                                GroupSettlementOption(
                                    groupName = breakdown.groupName,
                                    amount = breakdown.amount,
                                    isSelected = false,
                                    onClick = { },
                                    isNegativeAmount = breakdown.amount < 0,
                                    isEnabled = false,
                                    showMinusSign = true,
                                    isAutoSettling = willApplyOffset
                                )
                                if (index < offsetBreakdowns.size - 1) Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 2. STATIC FOOTER
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { if (it.length <= 200) note = it }, // Increased char limit slightly
                        label = { Text(stringResource(R.string.note_optional)) },
                        placeholder = { Text(stringResource(R.string.note_placeholder)) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (selectedGroupIds.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (willApplyOffset) {
                                    Text("After offset", fontSize = 11.sp, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Medium)
                                }
                            }
                            Text(
                                text = "$$formattedSelectedAmount",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (selectedGroupIds.isNotEmpty() && userBalanceDetail != null) {
                                settlementViewModel.settleAmountByGroups(userId, selectedGroupIds.toList(), userBalanceDetail, note)
                                onConfirm(selectedAmount, note)
                            }
                        },
                        enabled = selectedGroupIds.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(buttonText, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun GroupSettlementOption(
    groupName: String,
    amount: Double,
    isSelected: Boolean,
    onClick: () -> Unit,
    isAllOption: Boolean = false,
    isNegativeAmount: Boolean = false,
    isEnabled: Boolean = true,
    showMinusSign: Boolean = false,
    isAutoSettling: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isEnabled) Modifier.clickable(onClick = onClick) else Modifier),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isAutoSettling -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                !isEnabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected || isAutoSettling) 2.dp else 0.dp
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isAutoSettling) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)) else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = groupName,
                        fontSize = if (isAllOption) 16.sp else 15.sp,
                        fontWeight = if (isAllOption) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isAutoSettling || isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )

                    if (isAutoSettling) {
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "AUTO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                if (!isAllOption) {
                    Text(
                        text = if (isAutoSettling) "Will be auto-settled" else if (isNegativeAmount) "You owe" else "They owe you",
                        fontSize = 12.sp,
                        color = if (isAutoSettling || isEnabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        modifier = Modifier.padding(top = 2.dp),
                        fontWeight = if (isAutoSettling) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = (if (showMinusSign) "-$" else "$") + String.format("%.2f", abs(amount)),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAutoSettling) MaterialTheme.colorScheme.onSurfaceVariant else if (isEnabled) if (isNegativeAmount) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )

                if (isEnabled) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}