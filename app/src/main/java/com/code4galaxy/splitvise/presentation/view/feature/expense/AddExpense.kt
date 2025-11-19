package com.code4galaxy.splitvise.presentation.view.feature.expense

import android.R.attr.statusBarColor
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiEvent
import com.code4galaxy.splitvise.presentation.view.theme.*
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


    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }
        }
    )
    val showDatePicker = remember { mutableStateOf(false) }

    val defaultFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val selectedDate = remember { mutableStateOf(defaultFormatter.format(Date())) }

    val expenseTitle = remember { mutableStateOf("") }
    val amount = remember { mutableStateOf("") }

    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""
    val currentUserName = auth.currentUser?.displayName
        ?: auth.currentUser?.email?.substringBefore("@")
        ?: "You"

    val expandedDropDown = remember { mutableStateOf(false) }
    val selectedItem = remember {
        mutableStateOf(UserDto(userId = currentUserId, name = "You"))
    }

    data class SelectableUser(val user: UserDto, val isSelected: Boolean)

    val people = remember(members, currentUserId) {
        mutableStateOf(
            buildList {
                val currentFromMembers = members.find { it.userId == currentUserId }
                val youUser = currentFromMembers ?: UserDto(userId = currentUserId, name = "You")

                add(SelectableUser(user = youUser, isSelected = true))

                members.forEach { u ->
                    if (u.userId != currentUserId) add(SelectableUser(u, false))
                }
            }
        )
    }

    fun buildAliasMap(members: List<UserDto>): Map<String, String> {
        val m = mutableMapOf<String, String>()
        members.forEach { u ->
            val uid = u.userId.trim()
            if (uid.isNotBlank()) m[uid.lowercase()] = uid
            u.name.takeIf { it.isNotBlank() }?.let { m[it.trim().lowercase()] = uid }
            u.email.substringBefore("@")
                .takeIf { it.isNotBlank() }?.let { m[it.trim().lowercase()] = uid }
            u.email.takeIf { it.isNotBlank() }?.let { m[it.trim().lowercase()] = uid }
        }
        m["you"] = currentUserId
        if (currentUserName.isNotBlank()) m[currentUserName.trim().lowercase()] = currentUserId
        return m
    }

    fun normalizeId(raw: String?, alias: Map<String, String>): String? {
        val x = raw?.trim().orEmpty()
        if (x.isBlank()) return null
        alias[x.lowercase()]?.let { return it }
        return x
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

            // ---------- Expense Title ----------
            Text(
                "Expense Title",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Light,
                fontSize = 18.sp
            )

            OutlinedTextField(
                value = expenseTitle.value,
                onValueChange = {
                    if (it.matches(Regex("^[a-zA-Z0-9 ]{0,25}$"))) {
                        expenseTitle.value = it
                    } else {
                        Toast.makeText(
                            context,
                            "Only alphanumeric, max 25 characters",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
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

            Spacer(Modifier.height(20.dp))

            // ---------- Amount & Paid By ----------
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
                        value = amount.value,
                        onValueChange = { input ->
                            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}\$"))) {
                                val v = input.toDoubleOrNull()
                                if (v == null || v <= 100000) amount.value = input
                                else Toast.makeText(
                                    context,
                                    "Maximum allowed amount is 10,0000",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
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
                }

                // Paid By
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Paid By",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Light,
                        fontSize = 18.sp
                    )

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

                        TextField(
                            value = selectedItem.value.name,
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

            Spacer(Modifier.height(20.dp))

            // ---------- Date ----------
            Text(
                "Date",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Light,
                fontSize = 18.sp
            )

            OutlinedTextField(
                value = selectedDate.value,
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

            // ---------- Split Among ----------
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
                        people.value = people.value.map { it.copy(isSelected = true) }
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            if (people.value.isEmpty()) {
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
                    itemsIndexed(people.value) { index, selectable ->
                        UserAvatar(
                            user = selectable.user,
                            isSelected = selectable.isSelected,
                            onClick = {
                                people.value = people.value.mapIndexed { i, su ->
                                    if (i == index) su.copy(isSelected = !su.isSelected)
                                    else su
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(36.dp))

            // ---------- Save Button ----------
            Button(
                onClick = {
                    val selectedPeopleRaw = people.value
                        .filter { it.isSelected }
                        .map { it.user.userId }

                    if (selectedPeopleRaw.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Please select at least one member",
                            Toast.LENGTH_LONG
                        ).show()
                        return@Button
                    }

                    if (selectedPeopleRaw.size == 1 && selectedPeopleRaw.contains(currentUserId)) {
                        if (selectedItem.value.userId == currentUserId) {
                            Toast.makeText(
                                context,
                                "You cannot create an expense only for yourself",
                                Toast.LENGTH_LONG
                            ).show()
                            return@Button
                        }
                    }

                    if (expenseTitle.value.isBlank()) {
                        Toast.makeText(
                            context,
                            "Please enter a title",
                            Toast.LENGTH_LONG
                        ).show()
                        return@Button
                    }

                    if (amount.value.isBlank()) {
                        Toast.makeText(
                            context,
                            "Please enter an amount",
                            Toast.LENGTH_LONG
                        ).show()
                        return@Button
                    }

                    val totalAmount = amount.value.toDoubleOrNull()
                    if (totalAmount == null || totalAmount <= 0) {
                        Toast.makeText(
                            context,
                            "Enter a valid amount",
                            Toast.LENGTH_LONG
                        ).show()
                        return@Button
                    }

                    val safeMillis = try {
                        defaultFormatter.parse(selectedDate.value)?.time
                            ?: System.currentTimeMillis()
                    } catch (e: Exception) {
                        System.currentTimeMillis()
                    }

                    val alias = buildAliasMap(members)

                    val normalizedPeople = selectedPeopleRaw
                        .mapNotNull { normalizeId(it, alias) }
                        .distinct()

                    val normalizedPaidBy =
                        normalizeId(selectedItem.value.userId, alias)

                    if (normalizedPaidBy == null || normalizedPeople.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Could not resolve members to UIDs",
                            Toast.LENGTH_LONG
                        ).show()
                        return@Button
                    }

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

    // ======= Date Picker Dialog =======
    if (showDatePicker.value) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker.value = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            selectedDate.value = defaultFormatter.format(Date(millis))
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
                .background(
                    color = if (isSelected)
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    else unselectedBackground,
                    shape = CircleShape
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
                        .offset(x = (-4).dp, y = (-4).dp) // a bit inside the circle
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



