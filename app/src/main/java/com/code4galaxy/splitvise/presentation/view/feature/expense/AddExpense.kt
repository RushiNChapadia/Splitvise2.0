package com.code4galaxy.splitvise.presentation.view.feature.expense

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiEvent
import com.code4galaxy.splitvise.presentation.view.theme.Teal
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseInputUiModel
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel
import com.google.firebase.auth.FirebaseAuth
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

    LaunchedEffect(groupId) {
        viewModel.loadMembers(groupId)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ExpenseUiEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                is ExpenseUiEvent.ExpenseAdded -> onSaved()
            }
        }
    }

    // Date picker
//    val datePickerState = rememberDatePickerState()
//    val showDatePicker = remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                // Block future dates
                return utcTimeMillis <= System.currentTimeMillis()
            }
        }
    )
    val showDatePicker = remember { mutableStateOf(false) }

    val defaultFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val selectedDate = remember { mutableStateOf(defaultFormatter.format(Date())) }

    // Inputs
    val expenseTitle = remember { mutableStateOf("") }
    val amount = remember { mutableStateOf("") }

    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""
    val currentUserName = auth.currentUser?.displayName
        ?: auth.currentUser?.email?.substringBefore("@")
        ?: "You"

    val expandedDropDown = remember { mutableStateOf(false) }
    val selectedItem = remember {
        mutableStateOf(
            UserDto(userId = currentUserId, name = "You")
        )
    }

    // UI-only wrapper to track selection without mutating UserDto
    data class SelectableUser(val user: UserDto, val isSelected: Boolean)

    // People list state: You + members (exclude duplicate You)
    val people = remember(members, currentUserId) {
        mutableStateOf(
            buildList {
                add(SelectableUser(user = UserDto(userId = currentUserId, name = "You"), isSelected = true))
                members.forEach { u ->
                    if (u.userId != currentUserId) add(SelectableUser(user = u, isSelected = false))
                }
            }
        )
    }

    // ---------- Helpers to ensure we always save UIDs ----------
    fun buildAliasMap(members: List<UserDto>): Map<String, String> {
        val m = mutableMapOf<String, String>()
        members.forEach { u ->
            val uid = u.userId.trim()
            if (uid.isNotBlank()) {
                m[uid.lowercase()] = uid // uid → uid
            }
            u.name?.takeIf { it.isNotBlank() }?.let { m[it.trim().lowercase()] = uid }
            u.email?.substringBefore("@")?.takeIf { it.isNotBlank() }?.let {
                m[it.trim().lowercase()] = uid
            }
            u.email?.takeIf { it.isNotBlank() }?.let {
                m[it.trim().lowercase()] = uid
            }
        }
        // also map "you" and the current user's display name → current UID
        m["you"] = currentUserId
        if (currentUserName.isNotBlank()) m[currentUserName.trim().lowercase()] = currentUserId
        return m
    }

    fun normalizeId(raw: String?, alias: Map<String, String>): String? {
        val x = raw?.trim().orEmpty()
        if (x.isBlank()) return null
        // if alias knows it (name/email/uid), return UID
        alias[x.lowercase()]?.let { return it }
        // otherwise assume it's already a UID (unknown to alias) and keep as-is
        return x
    }
    // ----------------------------------------------------------

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 36.dp)
    ) {
        // Header
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.baseline_close_24),
                contentDescription = "Close",
                tint = Color.Black,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onSaved() }
            )
            Spacer(modifier = Modifier.width(24.dp))
            Text("Add New Expense", fontSize = 22.sp, fontWeight = FontWeight.Medium)
        }

        // Title
        Text("Expense Title", fontWeight = FontWeight.Light, fontSize = 18.sp)
        OutlinedTextField(
            value = expenseTitle.value,
            onValueChange = {
//                expenseTitle.value = it
                if (it.matches(Regex("^[a-zA-Z0-9 ]{0,25}$"))) {
                    expenseTitle.value = it
                } else {
                    Toast.makeText(context, "Only alphanumeric, max 25 characters", Toast.LENGTH_SHORT).show()
                }


            },
            placeholder = { Text("eg: Dinner with friends", color = Teal) },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.outline_receipt_long_24),
                    contentDescription = null,
                    tint = Teal
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            shape = RoundedCornerShape(50.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Teal,
                unfocusedBorderColor = Teal.copy(alpha = 0.6f),
                cursorColor = Teal
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Amount + Paid By
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Amount", fontWeight = FontWeight.Light, fontSize = 18.sp)
                OutlinedTextField(
                    value = amount.value,
                    onValueChange = { input ->
                        // Only digits with optional single decimal and up to 2 places
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}\$"))) {
//                            amount.value = input
                            val value = input.toDoubleOrNull()
                            if (value == null || value <= 10000) {
                                amount.value = input
                            } else {
                                Toast.makeText(context, "Maximum allowed amount is 10,000", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    placeholder = { Text("0.00", color = Teal) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.outline_attach_money_24),
                            contentDescription = null,
                            tint = Teal
                        )
                    },
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(50.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Teal,
                        unfocusedBorderColor = Teal.copy(alpha = 0.6f),
                        cursorColor = Teal
                    )
                )
            }

            // Paid by
            Column(modifier = Modifier.weight(1f)) {
                Text("Paid By", fontWeight = FontWeight.Light, fontSize = 18.sp)
                ExposedDropdownMenuBox(
                    expanded = expandedDropDown.value,
                    onExpandedChange = { expandedDropDown.value = !expandedDropDown.value },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    TextField(
                        modifier = Modifier.menuAnchor(),
                        value = selectedItem.value.name,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropDown.value)
                        },
                        colors = ExposedDropdownMenuDefaults.textFieldColors(
                            focusedContainerColor = Teal,
                            unfocusedContainerColor = Teal,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Color.White
                        ),
                        shape = RoundedCornerShape(50.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                    )

                    ExposedDropdownMenu(
                        expanded = expandedDropDown.value,
                        onDismissRequest = { expandedDropDown.value = false }
                    ) {
                        // Members (your loadMembers already renames current user to "You")
                        members.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.name.ifBlank { item.email.substringBefore("@") }) },
                                onClick = {
                                    selectedItem.value = item
                                    expandedDropDown.value = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Date
        Text("Date", fontWeight = FontWeight.Light, fontSize = 18.sp)
        OutlinedTextField(
            value = selectedDate.value,
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Select Date",
                    tint = Teal,
                    modifier = Modifier.clickable { showDatePicker.value = true }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            shape = RoundedCornerShape(50.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Teal,
                unfocusedBorderColor = Teal.copy(alpha = 0.6f),
                cursorColor = Teal
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Split Among header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Split Among", fontWeight = FontWeight.Light, fontSize = 18.sp)
            Text(
                "Select All",
                color = Teal,
                fontWeight = FontWeight.Light,
                modifier = Modifier.clickable {
                    people.value = people.value.map { it.copy(isSelected = true) }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Split Among avatars - horizontally scrollable
        if (people.value.isEmpty()) {
            Text(
                text = "No members available. Add friends or group members first.",
                color = Color.Gray,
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
                itemsIndexed(people.value) { index, selectable ->
                    UserAvatar(
                        user = selectable.user,
                        isSelected = selectable.isSelected,
                        onClick = {
                            people.value = people.value.mapIndexed { i, su ->
                                if (i == index) su.copy(isSelected = !su.isSelected) else su
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Save
        Button(
            onClick = {
                val selectedPeopleRaw = people.value
                    .filter { it.isSelected }
                    .map { it.user.userId }

                if (selectedPeopleRaw.isEmpty()) {
                    Toast.makeText(context, "Please select at least one member", Toast.LENGTH_LONG)
                        .show()
                    return@Button
                }

                if (selectedPeopleRaw.size == 1 && selectedPeopleRaw.contains(currentUserId)) {
                    Toast.makeText(
                        context,
                        "You cannot create an expense only for yourself",
                        Toast.LENGTH_LONG
                    ).show()
                    return@Button
                }

                if (expenseTitle.value.isBlank()) {
                    Toast.makeText(context, "Please enter a title", Toast.LENGTH_LONG).show()
                    return@Button
                }

                if (amount.value.isBlank()) {
                    Toast.makeText(context, "Please enter an amount", Toast.LENGTH_LONG).show()
                    return@Button
                }

                val totalAmount = amount.value.toDoubleOrNull()
                if (totalAmount == null || totalAmount <= 0) {
                    Toast.makeText(context, "Enter a valid amount", Toast.LENGTH_LONG).show()
                    return@Button
                }

                val safeMillis = try {
                    defaultFormatter.parse(selectedDate.value)?.time
                        ?: System.currentTimeMillis()
                } catch (e: Exception) {
                    System.currentTimeMillis()
                }

                // ---------- Normalize to UIDs before saving ----------
                val alias = buildAliasMap(members)

                val normalizedPeople = selectedPeopleRaw
                    .mapNotNull { normalizeId(it, alias) }
                    .distinct()

                val resolvedPaidByRaw = selectedItem.value.userId
                val normalizedPaidBy = normalizeId(resolvedPaidByRaw, alias)

                if (normalizedPaidBy == null || normalizedPeople.isEmpty()) {
                    Toast.makeText(context, "Could not resolve members to UIDs", Toast.LENGTH_LONG).show()
                    return@Button
                }
                // -----------------------------------------------------

                val input = ExpenseInputUiModel(
                    title = expenseTitle.value.trim(),
                    amount = totalAmount,
                    paidBy = normalizedPaidBy,
                    selectedPeople = normalizedPeople,
                    groupId = groupId,
                    date = safeMillis
                )

                viewModel.submitIntent(ExpenseIntent.AddExpense(input))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Teal,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50.dp)
        ) {
            Text("Save Expense", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Date picker dialog
    if (showDatePicker.value) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker.value = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val formatted = defaultFormatter.format(Date(millis))
                            selectedDate.value = formatted
                        }
                        showDatePicker.value = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Teal)
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker.value = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Teal)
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
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color(0xFFE8F5E9) else Color(0xFFE0E0E0))
                .border(
                    width = 2.dp,
                    color = if (isSelected) Teal else Color.Transparent,
                    shape = CircleShape
                )
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.outline_person_24),
                contentDescription = user.name,
                tint = if (isSelected) Teal else Color.Gray,
                modifier = Modifier.size(38.dp)
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Teal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.outline_check_small_24),
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = user.name.ifBlank { "User" },
            fontSize = 13.sp,
            fontWeight = FontWeight.Light
        )
    }
}
