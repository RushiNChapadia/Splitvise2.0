package com.code4galaxy.splitvise.presentation.view.feature.expense

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextField
import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.code4galaxy.splitvise.data.remote.NominatimApi
import com.code4galaxy.splitvise.data.remote.NominatimPlace

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    groupId: String,
    onSaved: () -> Unit,
    onOpenSplitOptions: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: ExpenseViewModel = hiltViewModel()

    val members by viewModel.members.collectAsState()
    val formState by viewModel.formState.collectAsState()

    val scrollState = rememberScrollState()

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
                is ExpenseUiEvent.ExpenseDeleted -> {
                    // No-op for this screen; deletion is triggered from details screen
                }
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


    // Split configuration is managed on the Split Options screen and stored in ViewModel
    val splitMethod by viewModel.splitMethod.collectAsState()
    val percentageMap by viewModel.percentageMap.collectAsState()
    val shareMap by viewModel.shareMap.collectAsState()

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
                .verticalScroll(scrollState)
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {


            Text(
                "Expense Title",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Light,
                fontSize = 16.sp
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
                shape = RoundedCornerShape(40.dp),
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
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(16.dp))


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
                        fontSize = 16.sp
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
                        shape = RoundedCornerShape(40.dp),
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
                            fontSize = 11.sp
                        )
                    }
                }

                // Paid By
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Paid By",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Light,
                        fontSize = 16.sp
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
                            shape = RoundedCornerShape(40.dp),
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

            Spacer(Modifier.height(16.dp))

            Text(
                "Date",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Light,
                fontSize = 16.sp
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
                shape = RoundedCornerShape(40.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )

            // Location selector (OpenStreetMap Nominatim)
            Spacer(Modifier.height(16.dp))
            Text(
                "Location",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Light,
                fontSize = 16.sp
            )

            val placeName = formState.placeName
            var showLocationDialog by remember { mutableStateOf(false) }

            if (placeName.isNullOrBlank()) {
                OutlinedButton(
                    onClick = { showLocationDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(40.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_search_24),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Add location")
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_search_24),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = placeName,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { showLocationDialog = true }) { Text("Change") }
                        TextButton(onClick = { viewModel.clearPlace() }) { Text("Clear") }
                    }
                }
            }

            if (showLocationDialog) {
                LocationSearchDialog(
                    onDismiss = { showLocationDialog = false },
                    onSelect = { p ->
                        viewModel.onPlaceSelected(
                            placeId = p.placeId,
                            placeName = p.name,
                            placeTypes = listOfNotNull(p.category, p.type)
                        )
                        showLocationDialog = false
                    }
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                "Participants & split",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 16.sp,
                fontWeight = FontWeight.Light
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .clickable { onOpenSplitOptions() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Open split options", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                    val selectedCount = if (formState.selectedPeopleIds.isEmpty()) members.size else formState.selectedPeopleIds.size
                    val subtitle = when (splitMethod) {
                        ExpenseViewModel.ExpenseSplitMethod.EQUALLY -> "Equally"
                        ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE -> "By percentage"
                        ExpenseViewModel.ExpenseSplitMethod.BY_SHARES -> "By shares"
                    } + " • $selectedCount people"
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Text("Edit", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }


            // Split options UI moved to separate screen


            /* 
            val activeParticipants = remember(members, formState.selectedPeopleIds) {
                if (formState.selectedPeopleIds.isEmpty()) members
                else members.filter { formState.selectedPeopleIds.contains(it.userId) }
            }


            val amountDouble = formState.amount.toDoubleOrNull() ?: 0.0


            val totalShares = if (splitMethod == SplitMethod.BY_SHARES) {
                activeParticipants.sumOf { participant ->
                    shareMap[participant.userId]?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                }.coerceAtLeast(0)
            } else 0

            activeParticipants.forEach { user ->
                val isSelected = formState.selectedPeopleIds.isEmpty() ||
                        formState.selectedPeopleIds.contains(user.userId)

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
                        .clickable { viewModel.onTogglePerson(user.userId) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    UserAvatar(
                        user = user,
                        isSelected = isSelected,
                        onClick = { viewModel.onTogglePerson(user.userId) }
                    )

                    Spacer(Modifier.weight(1f))

                    when (splitMethod) {
                        SplitMethod.EQUALLY -> {
                            Text(
                                text = if (isSelected) "Included" else "Excluded",
                                color = if (isSelected)
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                fontSize = 13.sp
                            )
                        }

                        SplitMethod.BY_PERCENTAGE -> {
                            val value = percentageMap[user.userId] ?: ""


                            val userPercent = value.toDoubleOrNull() ?: 0.0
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
                                        // digits only, length ≤ 3, value ≤ 100
                                        if (input.length <= 3 && input.all { it.isDigit() }) {
                                            val intVal = input.toIntOrNull()
                                            if (intVal == null || intVal in 0..100) {
                                                percentageMap = percentageMap.toMutableMap().apply {
                                                    this[user.userId] = input
                                                }
                                            }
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
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        SplitMethod.BY_SHARES -> {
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
                                            shareMap = shareMap.toMutableMap().apply {
                                                this[user.userId] = input
                                            }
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
                                    placeholder = { Text("1") },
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
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (splitMethod == SplitMethod.BY_PERCENTAGE) {
                val active = if (formState.selectedPeopleIds.isEmpty())
                    members
                else
                    members.filter { formState.selectedPeopleIds.contains(it.userId) }

                val totalPercent = active.sumOf {
                    percentageMap[it.userId]?.toIntOrNull() ?: 0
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

                Spacer(Modifier.height(12.dp))
            */

            Spacer(Modifier.height(16.dp))


            Button(
                onClick = {
                    viewModel.submitExpense(
                        groupId = groupId,
                        splitMethod = splitMethod,
                        percentageMap = if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_PERCENTAGE) percentageMap else emptyMap(),
                        shareMap = if (splitMethod == ExpenseViewModel.ExpenseSplitMethod.BY_SHARES) shareMap else emptyMap()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Save Expense", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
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
private fun LocationSearchDialog(
    onDismiss: () -> Unit,
    onSelect: (NominatimPlace) -> Unit
) {
    var query by remember { mutableStateOf(TextFieldValue("")) }
    var isLoading by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<NominatimPlace>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(query.text) {
        val q = query.text.trim()
        if (q.length < 3) {
            results = emptyList()
            return@LaunchedEffect
        }
        isLoading = true
        // simple debounce
        kotlinx.coroutines.delay(350)
        results = NominatimApi.search(q).take(10)
        isLoading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        title = { Text("Search location") },
        text = {
            Column {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Type a place name...") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                }
                LazyColumn {
                    items(results) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(item) }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(text = item.name, color = MaterialTheme.colorScheme.onSurface)
                            val subtitle = listOfNotNull(item.category, item.type).joinToString(" • ")
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    }
                }
            }
        }
    )
}


enum class SplitMethod {
    EQUALLY,
    BY_PERCENTAGE,
    BY_SHARES
}

@Composable
private fun SplitMethodChip(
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
