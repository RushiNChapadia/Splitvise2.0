package com.code4galaxy.splitvise.presentation.view.feature.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectParticipantsScreen(
    groupId: String,
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: ExpenseViewModel
) {
    val members by viewModel.members.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val splitMethod by viewModel.splitMethod.collectAsState()
    val percentageMap by viewModel.percentageMap.collectAsState()
    val shareMap by viewModel.shareMap.collectAsState()

    val scrollState = rememberScrollState()

    LaunchedEffect(groupId) {
        viewModel.loadMembers(groupId)
    }

    // Compute selection and validation so TopAppBar can react
    val selectedIds = remember(members, formState.selectedPeopleIds) {
        if (formState.selectedPeopleIds.isEmpty()) members.map { it.userId } else formState.selectedPeopleIds
    }

    val totalPercentForValidation = remember(percentageMap, selectedIds, splitMethod) {
        if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE)
            selectedIds.sumOf { percentageMap[it]?.toIntOrNull() ?: 0 }
        else 0
    }

    val anyOverHundred = remember(percentageMap, selectedIds, splitMethod) {
        if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE)
            selectedIds.any { (percentageMap[it]?.toIntOrNull() ?: 0) > 100 }
        else false
    }

    val totalSharesForValidation = remember(shareMap, selectedIds, splitMethod) {
        if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_SHARES)
            selectedIds.sumOf { shareMap[it]?.toIntOrNull()?.coerceAtLeast(0) ?: 0 }
        else 0
    }

    val hasSelection = selectedIds.isNotEmpty()

    val canConfirm = when (splitMethod) {
        ExpenseViewModel.ExpenseSplitMethod.EQUALLY -> hasSelection
        ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE -> hasSelection && totalPercentForValidation == 100 && !anyOverHundred
        ExpenseViewModel.ExpenseSplitMethod.BY_SHARES -> hasSelection && totalSharesForValidation > 0
        ExpenseViewModel.ExpenseSplitMethod.ITEMIZED -> true // Itemized is pre-validated by scan
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Split options", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_close_24),
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onDone,
                        enabled = canConfirm,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.4f)
                        )
                    ) {
                        Text("Done", fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header
            Text(
                text = when (splitMethod) {
                    ExpenseViewModel.ExpenseSplitMethod.ITEMIZED -> "Itemized Split"
                    else -> "Split equally"
                },
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = when (splitMethod) {
                    ExpenseViewModel.ExpenseSplitMethod.ITEMIZED -> "Amounts detected from receipt scan."
                    else -> "Select which people owe an equal share."
                },
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            // Split method chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(40.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.ITEMIZED) {
                    // If Itemized, show a special single chip or visual indicator
                    SplitOptionChip(
                        text = "Scanned Receipt (Itemized)",
                        isSelected = true,
                        modifier = Modifier.fillMaxWidth()
                    ) { /* No-op */ }
                } else {
                    SplitOptionChip(
                        text = "Equally",
                        isSelected = splitMethod == ExpenseViewModel.ExpenseSplitMethod.EQUALLY,
                        modifier = Modifier.weight(1f)
                    ) { viewModel.setSplitMethod(ExpenseViewModel.ExpenseSplitMethod.EQUALLY) }

                    SplitOptionChip(
                        text = "By Percentage",
                        isSelected = splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE,
                        modifier = Modifier.weight(1f)
                    ) { viewModel.setSplitMethod(ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE) }

                    SplitOptionChip(
                        text = "By Shares",
                        isSelected = splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_SHARES,
                        modifier = Modifier.weight(1f)
                    ) { viewModel.setSplitMethod(ExpenseViewModel.ExpenseSplitMethod.BY_SHARES) }
                }
            }

            // Inline validation banner
            when (splitMethod) {
                ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE -> {
                    if (anyOverHundred || totalPercentForValidation != 100) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (anyOverHundred) "A person's percentage cannot exceed 100%" else "Percentages must add up to 100%",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                ExpenseViewModel.ExpenseSplitMethod.BY_SHARES -> {
                    if (totalSharesForValidation <= 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Enter at least 1 share for someone",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                else -> {}
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Participants",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light
                )
                // Hide "Select all" if in Itemized mode
                if (splitMethod != ExpenseViewModel.ExpenseSplitMethod.ITEMIZED) {
                    Text(
                        text = "Select all",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.clickable {
                            viewModel.selectAllPeople(members.map { it.userId })
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // In ITEMIZED mode, we might want to filter to only involved users,
            // but showing everyone allows manual overrides if you switch methods.
            // For now, we show all members.
            val activeParticipants = members

            val amountDouble = formState.amount.toDoubleOrNull() ?: 0.0

            val totalShares = if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_SHARES) {
                val ids = if (formState.selectedPeopleIds.isEmpty()) activeParticipants.map { it.userId } else formState.selectedPeopleIds
                ids.sumOf { id -> shareMap[id]?.toIntOrNull()?.coerceAtLeast(0) ?: 0 }.coerceAtLeast(0)
            } else 0

            activeParticipants.forEach { user ->
                val isSelected = if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.ITEMIZED) {
                    // In itemized, check if they have a non-zero share in customShares
                    val share = formState.customShares?.find { it.userId == user.userId }
                    share != null && share.amountOwed != 0.0
                } else {
                    formState.selectedPeopleIds.isEmpty() || formState.selectedPeopleIds.contains(user.userId)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            else
                                Color.Transparent
                        )
                        .then(
                            if (splitMethod != ExpenseViewModel.ExpenseSplitMethod.ITEMIZED) {
                                Modifier.clickable { viewModel.onTogglePerson(user.userId) }
                            } else Modifier
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    SelectableUserAvatar(user = user, isSelected = isSelected) {
                        if (splitMethod != ExpenseViewModel.ExpenseSplitMethod.ITEMIZED) {
                            viewModel.onTogglePerson(user.userId)
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // FIXED: Added the ITEMIZED branch here
                    when (splitMethod) {
                        ExpenseViewModel.ExpenseSplitMethod.EQUALLY -> {
                            Text(
                                text = if (isSelected) "Included" else "Excluded",
                                color = if (isSelected)
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                fontSize = 13.sp
                            )
                        }

                        ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE -> {
                            val value = percentageMap[user.userId] ?: ""
                            val userPercent = value.toDoubleOrNull() ?: 0.0
                            val exceeds = (value.toIntOrNull() ?: 0) > 100
                            val userShareAmount =
                                if (amountDouble > 0 && userPercent > 0) {
                                    amountDouble * (userPercent / 100.0)
                                } else 0.0

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.Center
                            ) {
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { input ->
                                        if (input.length <= 3 && input.all { it.isDigit() }) {
                                            val intVal = input.toIntOrNull()
                                            if (intVal == null || intVal in 0..100) {
                                                viewModel.updatePercentage(user.userId, input)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .width(120.dp)
                                        .heightIn(min = 44.dp),
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    shape = RoundedCornerShape(12.dp),
                                    isError = exceeds,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    trailingIcon = {
                                        Text(
                                            "%",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }
                                )

                                if (amountDouble > 0 && userPercent > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "≈ $${String.format("%.2f", userShareAmount)}",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        ExpenseViewModel.ExpenseSplitMethod.BY_SHARES -> {
                            val value = shareMap[user.userId] ?: ""
                            val sharesForUser = value.toIntOrNull()?.coerceAtLeast(0) ?: 0
                            val userShareAmount =
                                if (amountDouble > 0 && totalShares > 0 && sharesForUser > 0) {
                                    amountDouble * sharesForUser / totalShares
                                } else 0.0

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.Center
                            ) {
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { input ->
                                        if (input.length <= 2 && input.all { it.isDigit() }) {
                                            viewModel.updateShare(user.userId, input)
                                        }
                                    },
                                    modifier = Modifier
                                        .width(120.dp)
                                        .heightIn(min = 44.dp),
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    trailingIcon = {
                                        Text(
                                            "x",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }
                                )

                                if (amountDouble > 0 && totalShares > 0 && sharesForUser > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "≈ $${String.format("%.2f", userShareAmount)}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        ExpenseViewModel.ExpenseSplitMethod.ITEMIZED -> {
                            // Recover data from customShares (populated by scan)
                            val share = formState.customShares?.find { it.userId == user.userId }
                            val rawOwed = share?.amountOwed ?: 0.0
                            val displayAmount = if (rawOwed < 0) 0.0 else rawOwed

                            Text(
                                text = "$${String.format("%.2f", displayAmount)}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE) {
                val activeSelectedIds = if (formState.selectedPeopleIds.isEmpty())
                    members.map { it.userId }
                else
                    formState.selectedPeopleIds

                val totalPercent = activeSelectedIds.sumOf {
                    percentageMap[it]?.toIntOrNull() ?: 0
                }
                val remaining = 100 - totalPercent

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${totalPercent}%",
                        color = if (totalPercent == 100)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Remaining",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${remaining}%",
                        color = if (remaining == 0)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun SplitOptionChip(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(34.dp)
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(50.dp))
            .clickable { onClick() },
        color = if (isSelected)
            MaterialTheme.colorScheme.onPrimary
        else
            Color.Transparent
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isSelected)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SelectableUserAvatar(
    user: UserDto,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val avatarName = user.profileImage
    val avatarRes = if (avatarName.isNotBlank()) {
        AvatarUtil.getAvatarResId(avatarName, context)
    } else 0
    val hasAvatar = avatarRes != 0

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        val unselectedBackground = MaterialTheme.colorScheme.surfaceVariant
        val unselectedIconTint = MaterialTheme.colorScheme.onSurfaceVariant

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    color = if (isSelected)
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    else unselectedBackground
                )
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (hasAvatar) {
                Icon(
                    painter = painterResource(id = avatarRes),
                    contentDescription = user.name,
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.outline_person_24),
                    contentDescription = user.name,
                    tint = if (isSelected)
                        MaterialTheme.colorScheme.primary
                    else unselectedIconTint,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = user.name.ifBlank { user.email.substringBefore("@") },
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Light
        )
    }
}