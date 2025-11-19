package com.code4galaxy.splitvise.presentation.view.feature.expense

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiEvent
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    groupId: String,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: ExpenseViewModel = hiltViewModel()

    val members by viewModel.members.collectAsState()
    val formState by viewModel.formState.collectAsState()

    // Load members
    LaunchedEffect(groupId) {
        viewModel.loadMembers(groupId)
    }

    // Events
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ExpenseUiEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()

                is ExpenseUiEvent.ExpenseAdded -> onSaved()
            }
        }
    }

    // Date picker state
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = formState.selectedDateMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }
        }
    )
    val showDatePicker = remember { mutableStateOf(false) }
    val defaultFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val dateText = remember(formState.selectedDateMillis) {
        defaultFormatter.format(Date(formState.selectedDateMillis))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add New Expense",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onSaved) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_close_24),
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {

            // Expense Title
            Text(
                "Expense Title",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Light,
                fontSize = 18.sp
            )

            OutlinedTextField(
                value = formState.title,
                onValueChange = {
                    if (it.matches(Regex("^[a-zA-Z0-9 ]{0,25}$"))) {
                        viewModel.onTitleChange(it)
                    } else {
                        Toast.makeText(
                            context,
                            "Only alphanumeric, max 25 characters",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                isError = formState.titleError != null,
                placeholder = {
                    Text(
                        "eg: Dinner with friends",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.outline_receipt_long_24),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )

            if (formState.titleError != null) {
                Text(
                    text = formState.titleError!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            // Amount & Paid By
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Amount
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Amount",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Light,
                        fontSize = 18.sp
                    )

                    OutlinedTextField(
                        value = formState.amount,
                        onValueChange = { input ->
                            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}\$"))) {
                                viewModel.onAmountChange(input)
                            }
                        },
                        isError = formState.amountError != null,
                        placeholder = {
                            Text("0.00", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.outline_attach_money_24),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        shape = RoundedCornerShape(50.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            cursorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    if (formState.amountError != null) {
                        Text(
                            text = formState.amountError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }

                // Paid By
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Paid By",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Light,
                        fontSize = 18.sp
                    )

                    val expandedDropDown = remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = expandedDropDown.value,
                        onExpandedChange = {
                            expandedDropDown.value = !expandedDropDown.value
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        val isDark = isSystemInDarkTheme()
                        val arrowColor = if (isDark) {
                            Color.Black
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }

                        val paidByUser = members.firstOrNull {
                            it.userId == formState.selectedPaidByUserId
                        }

                        val paidByName = paidByUser?.name.takeIf { !it.isNullOrBlank() }
                            ?: paidByUser?.email?.substringBefore("@")
                            ?: "Select"

                        TextField(
                            value = paidByName,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor(),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = expandedDropDown.value
                                )
                            },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onPrimary
                            ),
                            colors = ExposedDropdownMenuDefaults.textFieldColors(
                                focusedContainerColor = MaterialTheme.colorScheme.primary,
                                unfocusedContainerColor = MaterialTheme.colorScheme.primary,
                                focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                                unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = MaterialTheme.colorScheme.onPrimary,
                                focusedTrailingIconColor = arrowColor,
                                unfocusedTrailingIconColor = arrowColor
                            ),
                            shape = RoundedCornerShape(50.dp),
                        )

                        ExposedDropdownMenu(
                            expanded = expandedDropDown.value,
                            onDismissRequest = {
                                expandedDropDown.value = false
                            }
                        ) {
                            members.forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            item.name.ifBlank {
                                                item.email.substringBefore("@")
                                            },
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        viewModel.onPaidByChange(item.userId)
                                        expandedDropDown.value = false
                                    },
                                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Date
            Text(
                "Date",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Light,
                fontSize = 18.sp
            )

            OutlinedTextField(
                value = dateText,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Select Date",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            showDatePicker.value = true
                        }
                    )
                },
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(Modifier.height(24.dp))

            // Split Among
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Split Among",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    "Select All",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.clickable {
                        viewModel.selectAllPeople(members.map { it.userId })
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            if (members.isEmpty()) {
                Text(
                    text = "No members available. Add friends or group members first.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(members, key = { it.userId }) { user ->
                        val isSelected = formState.selectedPeopleIds.contains(user.userId)
                        UserAvatar(
                            user = user,
                            isSelected = isSelected,
                            onClick = { viewModel.onTogglePerson(user.userId) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(36.dp))

            // Save Button
            Button(
                onClick = { viewModel.submitExpense(groupId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    "Save Expense",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    // Date Picker Dialog
    if (showDatePicker.value) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker.value = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            viewModel.onDateChange(millis)
                        }
                        showDatePicker.value = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker.value = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun UserAvatar(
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

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        val selectedBorder = MaterialTheme.colorScheme.primary
        val unselectedBackground = MaterialTheme.colorScheme.surfaceVariant
        val unselectedIconTint = MaterialTheme.colorScheme.onSurfaceVariant

        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(
                    color = if (isSelected)
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    else unselectedBackground
                )
                .border(
                    width = 2.dp,
                    color = if (isSelected) selectedBorder else Color.Transparent,
                    shape = CircleShape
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
                        .size(40.dp)
                        .clip(CircleShape)
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-4).dp, y = (-4).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.outline_check_small_24),
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = user.name.ifBlank { "User" },
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Light
        )
    }
}
