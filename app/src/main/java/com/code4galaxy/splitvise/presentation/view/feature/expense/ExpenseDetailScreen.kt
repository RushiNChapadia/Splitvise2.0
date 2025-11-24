package com.code4galaxy.splitvise.presentation.view.feature.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.LocalMovies
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocalPharmacy
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    groupId: String,
    expenseId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: ExpenseViewModel
) {
    val state by viewModel.state.collectAsState()
    val members by viewModel.members.collectAsState()

    val expense = state.expenses.firstOrNull { it.id == expenseId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.startEditing(groupId, expenseId)
                        onEdit()
                    }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit")
                    }
                    var showDelete by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                    }
                    if (showDelete) {
                        androidx.compose.material3.AlertDialog(
                            onDismissRequest = { showDelete = false },
                            title = { Text("Delete expense?") },
                            text = { Text("This action cannot be undone.") },
                            confirmButton = {
                                androidx.compose.material3.TextButton(onClick = {
                                    showDelete = false
                                    viewModel.deleteExpense(groupId, expenseId)
                                    onBack()
                                }) { Text("Delete") }
                            },
                            dismissButton = {
                                androidx.compose.material3.TextButton(onClick = { showDelete = false }) { Text("Cancel") }
                            }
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
    ) { padding ->
        if (expense == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Expense not found")
            }
            return@Scaffold
        }

        val userMap = members.associateBy { it.userId }
        val formatter = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        val dateStr = formatter.format(Date(expense.date))
        val payerName = userMap[expense.paidBy]?.name ?: "Someone"

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
        ) {
            item {
                // TOP SUMMARY ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Category icon in soft square
                        val icon = categoryIcon(expense.category, expense.title)
                        Column(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = expense.title.ifBlank { "Expense" },
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Added by $payerName on $dateStr",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    // Receipt placeholder square
                    Column(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.CameraAlt, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "$${"%.2f".format(expense.amount)}",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )
                if (!expense.placeName.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Place,
                            contentDescription = "Location",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = shortLocationName(expense.placeName!!),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Spacer(Modifier.height(12.dp))
                Divider()
                Spacer(Modifier.height(12.dp))
                Text("$payerName paid $${"%.2f".format(expense.amount)}", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }

            // Participant breakdown
            items(expense.shares) { share ->
                val userName = userMap[share.userId]?.name ?: "Unknown"
                val amt = share.amountOwed ?: 0.0
                val (label, color) = if (amt > 0) {
                    "owes $${"%.2f".format(amt)}" to MaterialTheme.colorScheme.onSurface
                } else if (amt < 0) {
                    "is owed $${"%.2f".format(-amt)}" to MaterialTheme.colorScheme.primary
                } else {
                    "settled" to MaterialTheme.colorScheme.onSurfaceVariant
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Small user avatar
                        val user = userMap[share.userId]
                        val avatarRes = user?.profileImage?.let { name ->
                            AvatarUtil.getAvatarResId(name, LocalContext.current)
                        } ?: 0
                        if (avatarRes != 0) {
                            Icon(
                                painter = painterResource(id = avatarRes),
                                contentDescription = userName,
                                tint = androidx.compose.ui.graphics.Color.Unspecified,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.outline_person_24),
                                contentDescription = userName,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(userName, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(label, fontSize = 14.sp, color = color, fontWeight = FontWeight.Medium)
                }
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            }

            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Split among: ${expense.splitAmong.size} people",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun categoryIcon(category: String?, title: String) = when (category?.lowercase()) {
    "food" -> Icons.Outlined.Restaurant
    "groceries" -> Icons.Outlined.LocalGroceryStore
    "shopping" -> Icons.Outlined.ShoppingBag
    "entertainment" -> Icons.Outlined.LocalMovies
    "fuel" -> Icons.Outlined.LocalGasStation
    "travel / stay" -> Icons.Outlined.Hotel
    "travel" -> Icons.Outlined.Flight
    "water" -> Icons.Outlined.WaterDrop
    "internet" -> Icons.Outlined.Wifi
    "phone" -> Icons.Outlined.PhoneIphone
    "ride" -> Icons.Outlined.LocalTaxi
    "parking" -> Icons.Outlined.LocalParking
    "transit" -> Icons.Outlined.DirectionsBus
    "health" -> Icons.Outlined.LocalPharmacy
    "home" -> Icons.Outlined.Home
    "pets" -> Icons.Outlined.Pets
    "alcohol" -> Icons.Outlined.LocalBar
    "coffee" -> Icons.Outlined.BakeryDining
    "electricity" -> Icons.Outlined.Lightbulb
    else -> {
        val l = title.lowercase()
        when {
            listOf("electric", "pge", "pg&e", "power").any { l.contains(it) } -> Icons.Outlined.Lightbulb
            listOf("movie", "cinema").any { l.contains(it) } -> Icons.Outlined.LocalMovies
            listOf("grocery", "supermarket").any { l.contains(it) } -> Icons.Outlined.LocalGroceryStore
            listOf("restaurant", "dinner", "lunch", "cafe").any { l.contains(it) } -> Icons.Outlined.Restaurant
            else -> Icons.Outlined.ShoppingBag
        }
    }
}

private fun shortLocationName(full: String): String {
    // Nominatim display_name is "Name, City, State, Country..."
    // We only want the first token as the location label.
    val first = full.split(",").firstOrNull()?.trim().orEmpty()
    return if (first.isNotBlank()) first else full
}


