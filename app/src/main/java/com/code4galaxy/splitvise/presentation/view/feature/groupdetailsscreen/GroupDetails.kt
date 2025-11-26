package com.code4galaxy.splitvise.presentation.view.feature.groupdetailscreen

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.LocalMovies
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.LocalPharmacy
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong as OutlinedReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ModalBottomSheet
import com.code4galaxy.splitvise.presentation.view.intent.GroupIntent
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.model.Expense
import com.code4galaxy.splitvise.presentation.view.feature.groupdetailsscreen.PieChart.GroupBalanceSheet
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiState
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.GroupViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(
    groupId: String,
    onAddExpense: () -> Unit,
    onOpenExpense: (String) -> Unit,
    onOpenChat: (String, String) -> Unit,
    onBack: () -> Unit,
    viewModel: ExpenseViewModel = hiltViewModel(),
    groupViewModel: GroupViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val groupName by viewModel.groupName.collectAsState()
    val members by viewModel.members.collectAsState()

    var showChart by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }

    LaunchedEffect(groupId) {
        viewModel.loadGroupName(groupId)
        viewModel.loadMembers(groupId)
        viewModel.submitIntent(ExpenseIntent.LoadExpenses(groupId))
        groupViewModel.handleIntent(GroupIntent.GetGroupById(groupId))
    }

    val view = LocalView.current
    val green = MaterialTheme.colorScheme.primary
    val isDark = isSystemInDarkTheme()

    DisposableEffect(Unit) {
        val window = (view.context as Activity).window
        val insetsController = WindowCompat.getInsetsController(window, view)

        val previousColor = window.statusBarColor
        val previousAppearance = insetsController.isAppearanceLightStatusBars

        window.statusBarColor = green.toArgb()
        insetsController.isAppearanceLightStatusBars = !isDark

        onDispose {
            window.statusBarColor = previousColor
            insetsController.isAppearanceLightStatusBars = previousAppearance
        }
    }

    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.group_details_back),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = groupName,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Left,
                    )
                },
                actions = {
                    // Pie chart
                    IconButton(onClick = { showChart = true }) {
                        Icon(
                            imageVector = Icons.Outlined.PieChart,
                            contentDescription = stringResource(R.string.chart),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    // Info
                    IconButton(onClick = { showInfo = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Group info",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    // Chat
                    IconButton(
                        onClick = { onOpenChat(groupId, groupName) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "Chat",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpense,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.ReceiptLong,
                    contentDescription = stringResource(R.string.group_details_add_expense),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { padding ->
        GroupDetailsContent(
            modifier = Modifier.padding(padding),
            state = state,
            groupName = groupName,
            members = members,
            viewModel = viewModel,
            groupViewModel = groupViewModel,
            groupId = groupId,
            currentUserId = currentUserId,
            onOpenExpense = onOpenExpense
        )
    }

    if (showChart) {
        GroupBalanceSheet(
            onDismiss = { showChart = false },
            expenses = state.expenses,
            members = members
        )
    }

    if (showInfo) {
        // Find the loaded group
        val groupState = groupViewModel.state.collectAsState().value.groupsState
        val group = if (groupState is com.code4galaxy.splitvise.presentation.view.state.GroupUiState.Success)
            groupState.groups.firstOrNull { it.groupId == groupId } else null
        val createdAt = group?.createdAt ?: 0L
        val createdById = group?.createdBy
        val creator = members.firstOrNull { it.userId == createdById }
        val createdByName = creator?.name ?: "Unknown"
        val createdDate = if (createdAt > 0) java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault()).format(java.util.Date(createdAt)) else ""

        ModalBottomSheet(
            onDismissRequest = { showInfo = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Group info",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Name: $groupName",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (createdDate.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Created on $createdDate by $createdByName",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Members (${members.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                ) {
                    items(members) { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val avatarRes = m.profileImage.takeIf { it.isNotBlank() }?.let {
                                AvatarUtil.getAvatarResId(it, LocalView.current.context)
                            } ?: 0
                            if (avatarRes != 0) {
                                Icon(
                                    painter = painterResource(id = avatarRes),
                                    contentDescription = m.name,
                                    tint = androidx.compose.ui.graphics.Color.Unspecified,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                )
                            } else {
                                Icon(
                                    painter = painterResource(id = R.drawable.outline_person_24),
                                    contentDescription = m.name,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = m.name.ifBlank { m.email.substringBefore("@") },
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = m.email,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun GroupDetailsContent(
    modifier: Modifier = Modifier,
    state: ExpenseUiState,
    groupName: String,
    members: List<UserDto>,
    viewModel: ExpenseViewModel,
    groupViewModel: GroupViewModel,
    groupId: String,
    currentUserId: String,
    onOpenExpense: (String) -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val actualCurrentUserId = auth.currentUser?.uid ?: ""
    val userMap = remember(members) { members.associateBy { it.userId } }

    val grouped = viewModel.groupExpensesByMonth()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {


        if (grouped.isEmpty() || grouped.all { it.value.isEmpty() }) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Image(
                    painter = painterResource(id = R.drawable.getstarted_illustration),
                    contentDescription = stringResource(R.string.group_details_empty_image_desc),
                    modifier = Modifier
                        .size(350.dp)
                        .padding(bottom = 24.dp)
                )

                Text(
                    text = stringResource(R.string.group_details_empty_text),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light
                )
            }
        } else {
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    items(expenses) { expense ->
                        ExpenseItemRow(
                            expense = expense,
                            currentUserId = actualCurrentUserId,
                            userMap = userMap,
                            onOpen = onOpenExpense
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseItemRow(
    expense: Expense,
    currentUserId: String,
    userMap: Map<String, UserDto>,
    onOpen: (String) -> Unit = {}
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
            stringResource(R.string.group_details_you_borrowed),
            MaterialTheme.colorScheme.error,
            "$${"%.2f".format(youBorrowed)}"
        )
        youLent > 0.0 -> Triple(
            stringResource(R.string.group_details_you_lent),
            MaterialTheme.colorScheme.primary,
            "$${"%.2f".format(youLent)}"
        )
        else -> Triple("", MaterialTheme.colorScheme.onSurfaceVariant, "")
    }

    val payerName = if (payerIsYou)
        "You"
    else
        userMap[payerId]?.name ?: stringResource(R.string.group_details_unknown_user)

    val paidByText =
        if (payerIsYou)
            stringResource(R.string.group_details_you_paid, expense.amount)
        else
            stringResource(R.string.group_details_other_paid, payerName, expense.amount)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp)
                .clickable { if (expense.id.isNotBlank()) onOpen(expense.id) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.width(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = month,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = day,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            val categoryIcon = remember(expense.category, expense.title) {
                when (expense.category?.lowercase()) {
                    "food" -> Icons.Outlined.Restaurant
                    "entertainment" -> Icons.Outlined.LocalMovies
                    "fuel" -> Icons.Outlined.LocalGasStation
                    "travel / stay" -> Icons.Outlined.Hotel
                    "travel" -> Icons.Outlined.Flight
                    "shopping" -> Icons.Outlined.ShoppingBag
                    "groceries" -> Icons.Outlined.LocalGroceryStore
                    "electricity" -> Icons.Outlined.Lightbulb
                    "water" -> Icons.Outlined.WaterDrop
                    "internet" -> Icons.Outlined.Wifi
                    "phone" -> Icons.Outlined.PhoneIphone
                    "rent" -> Icons.Outlined.Home
                    "subscription" -> Icons.Outlined.Subscriptions
                    "ride" -> Icons.Outlined.LocalTaxi
                    "parking" -> Icons.Outlined.LocalParking
                    "transit" -> Icons.Outlined.DirectionsBus
                    "health" -> Icons.Outlined.LocalPharmacy
                    "home" -> Icons.Outlined.Handyman
                    "gifts" -> Icons.Outlined.CardGiftcard
                    "pets" -> Icons.Outlined.Pets
                    "alcohol" -> Icons.Outlined.LocalBar
                    "coffee" -> Icons.Outlined.Coffee
                    else -> {
                        val titleLower = expense.title.lowercase()
                        when {
                            listOf("dinner", "lunch", "food", "restaurant", "cafe")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.Restaurant

                            listOf("coffee", "latte", "chai", "bakery", "donut", "burger", "pizza")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.BakeryDining

                            listOf("movie", "cinema").any { titleLower.contains(it) } ->
                                Icons.Outlined.LocalMovies

                            listOf("petrol", "diesel", "gas", "fuel").any { titleLower.contains(it) } ->
                                Icons.Outlined.LocalGasStation

                            listOf("electric", "electricity", "power", "pge", "pg&e")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.Lightbulb

                            listOf("water", "sewer", "trash", "garbage", "waste")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.WaterDrop

                            listOf(
                                "internet",
                                "wifi",
                                "broadband",
                                "fiber",
                                "xfinity",
                                "comcast",
                                "spectrum",
                                "jio",
                                "airtel"
                            ).any { titleLower.contains(it) } ->
                                Icons.Outlined.Wifi

                            listOf("phone", "mobile", "cellular", "recharge", "topup", "sim")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.PhoneIphone

                            listOf("rent", "lease", "mortgage", "landlord")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.Home

                            listOf(
                                "netflix",
                                "prime",
                                "spotify",
                                "youtube",
                                "subscription",
                                "membership"
                            ).any { titleLower.contains(it) } ->
                                Icons.Outlined.Subscriptions

                            listOf("uber", "lyft", "ola", "taxi", "cab", "ride")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.LocalTaxi

                            listOf("parking", "toll", "ezpass", "fastag", "meter")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.LocalParking

                            listOf("metro", "bus", "train", "subway", "transit")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.DirectionsBus

                            listOf(
                                "pharmacy",
                                "medicine",
                                "clinic",
                                "hospital",
                                "dental",
                                "doctor"
                            ).any { titleLower.contains(it) } ->
                                Icons.Outlined.LocalPharmacy

                            listOf(
                                "hardware",
                                "tools",
                                "paint",
                                "ikea",
                                "repair",
                                "maintenance",
                                "home depot",
                                "lowe"
                            ).any { titleLower.contains(it) } ->
                                Icons.Outlined.Handyman

                            listOf("gift", "present", "donation", "charity")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.CardGiftcard

                            listOf("pet", "dog", "cat", "vet", "grooming")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.Pets

                            listOf("bar", "pub", "alcohol", "beer", "wine", "liquor")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.LocalBar

                            listOf("hotel", "stay", "lodging")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.Hotel

                            listOf("flight", "airport", "air")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.Flight

                            listOf("shop", "mall", "clothes", "electronics")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.ShoppingBag

                            listOf("grocery", "supermarket")
                                .any { titleLower.contains(it) } ->
                                Icons.Outlined.LocalGroceryStore

                            else -> Icons.Outlined.OutlinedReceiptLong
                        }
                    }
                }
            }

            Icon(
                imageVector = categoryIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = paidByText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            if (label.isNotEmpty()) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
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
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.20f),
            thickness = 1.dp,
            modifier = Modifier.padding(start = 40.dp, top = 2.dp)
        )
    }
}
