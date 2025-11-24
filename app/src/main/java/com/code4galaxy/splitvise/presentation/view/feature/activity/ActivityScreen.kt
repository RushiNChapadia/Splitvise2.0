package com.code4galaxy.splitvise.presentation.view.feature.activity

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.presentation.view.intent.ActivityIntent
import com.code4galaxy.splitvise.presentation.viewmodel.ActivityViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

data class ActivityItem(
    @DrawableRes val icon: Int,
    val title: String,
    val subtitle: String,
    val amount: String,
    val time: String,
    val amountColor: Color,
    val iconBgColor: Color
)

@Composable
fun ActivityScreen(
    viewModel: ActivityViewModel = hiltViewModel(),
    onOpenGroup: (String) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val currentUserId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }
    val today = stringResource(R.string.today)
    val yesterday = stringResource(R.string.yesterday)

    LaunchedEffect(Unit) {
        viewModel.handleIntent(ActivityIntent.LoadActivities(currentUserId))
    }

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        state.error != null -> Text(
            "Error: ${state.error}",
            color = Color.Red,
            modifier = Modifier.padding(dimensionResource(R.dimen.dimen_16_dp))
        )

        state.activities.isEmpty() -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.empty_mailbox_8066044_cropped),
                        contentDescription = null,
                        modifier = Modifier.size(200.dp),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_12_dp)))
                    Text(
                        text = stringResource(R.string.no_activities_yet),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                }
            }
        }

        else -> {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    val grouped: Map<String, List<Activities>> =
                        state.activities.sortedByDescending { it.createdAt }
                            .groupBy { getDateGroup(it.createdAt, today, yesterday) }

                    val groupedList = grouped.toList()
                    groupedList.forEachIndexed { index, (dateLabel, items) ->
                        item {
                            SectionTitle(
                                title = dateLabel,
                                showFilter = index == 0,
                                onFilterSelected = { filter ->
                                    when (filter) {
                                        "All" -> viewModel.handleIntent(ActivityIntent.ClearFilter)
                                        "Expenses" -> viewModel.handleIntent(ActivityIntent.FilterByType("ADD_EXPENSE"))
                                        "Settlements" -> viewModel.handleIntent(ActivityIntent.FilterByType("SETTLEMENT_ADDED"))
                                        "Groups" -> viewModel.handleIntent(ActivityIntent.FilterByType("GROUP_CREATED"))
                                    }
                                }
                            )
                        }

                        items(items) { activity ->
                            val item = when (activity.type) {
                                "ADD_EXPENSE" -> {
                                    val addedByMe = activity.paidByUserId == currentUserId

                                    val title = if (addedByMe) {
                                        stringResource(
                                            R.string.expense_added_me,
                                            activity.amount,
                                            activity.groupId
                                        )
                                    } else {
                                        stringResource(
                                            R.string.expense_added_by_other,
                                            activity.paidBy,
                                            activity.amount,
                                            activity.groupId
                                        )
                                    }

                                    ActivityItem(
                                        icon = R.drawable.ic_wallet,
                                        title = title,
                                        subtitle = "",
                                        amount = "",
                                        time = SimpleDateFormat("hh:mm a", Locale.getDefault())
                                            .format(Date(activity.createdAt)),
                                        amountColor = Color(0xFFD93025),
                                        iconBgColor = Color(0xFFD75348)
                                    )
                                }

                                "SETTLEMENT_ADDED" -> {
                                    val isUserPayer = activity.paidByUserId == activity.userId

                                    val message = if (isUserPayer) {
                                        stringResource(
                                            R.string.settlement_you_paid,
                                            activity.paidTo,
                                            activity.currency,
                                            activity.amount.toString()
                                        )
                                    } else {
                                        stringResource(
                                            R.string.settlement_paid_you,
                                            activity.paidBy,
                                            activity.currency,
                                            activity.amount.toString()
                                        )
                                    }

                                    ActivityItem(
                                        icon = R.drawable.outline_contract_24,
                                        title = message,
                                        subtitle = stringResource(R.string.settling_from_the_groups) + activity.message,
                                        amount = "",
                                        time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                            Date(activity.createdAt)
                                        ),
                                        amountColor = Color(0xFF00A86B),
                                        iconBgColor = Color(0xFF00A86B)
                                    )
                                }

                                "FRIEND_ADDED" -> {
                                    val message = if (activity.userId == activity.paidByUserId) {
                                        stringResource(R.string.friend_added_you, activity.paidTo)
                                    } else {
                                        stringResource(R.string.friend_added_me, activity.paidBy)
                                    }

                                    ActivityItem(
                                        icon = R.drawable.outline_person_add_24,
                                        title = message,
                                        subtitle = "",
                                        amount = "",
                                        time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                            Date(activity.createdAt)
                                        ),
                                        amountColor = Color.Gray,
                                        iconBgColor = Color(0xFFB74BFF)
                                    )
                                }

                                "FRIEND_DELETED" -> {
                                    val message = if (activity.userId == activity.paidByUserId) {
                                        stringResource(R.string.friend_removed_me, activity.paidTo)
                                    } else {
                                        stringResource(
                                            R.string.friend_removed_by_other,
                                            activity.paidBy
                                        )
                                    }
                                    ActivityItem(
                                        icon = R.drawable.outline_person_add_24,
                                        title = message,
                                        subtitle = "",
                                        amount = "",
                                        time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                            Date(activity.createdAt)
                                        ),
                                        amountColor = Color.Gray,
                                        iconBgColor = Color(0xFFB74BFF)
                                    )
                                }

                                "GROUP_CREATED" -> ActivityItem(
                                    icon = R.drawable.outline_supervised_user_circle_24,
                                    title = stringResource(R.string.you_created_the_group) + activity.message,
                                    subtitle = "",
                                    amount = "",
                                    time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                        Date(activity.createdAt)
                                    ),
                                    amountColor = Color.Gray,
                                    iconBgColor = Color(0xFF6C63FF)
                                )

                                "GROUP_DELETED" -> ActivityItem(
                                    icon = R.drawable.group_deleted,
                                    title = activity.message,
                                    subtitle = "",
                                    amount = "",
                                    time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                        Date(activity.createdAt)
                                    ),
                                    amountColor = Color.Gray,
                                    iconBgColor = Color(0xFF6C63FF)
                                )

                                else -> ActivityItem(
                                    icon = R.drawable.outline_contract_24,
                                    title = activity.message,
                                    subtitle = "",
                                    amount = "",
                                    time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                        Date(activity.createdAt)
                                    ),
                                    amountColor = Color.Gray,
                                    iconBgColor = Color.Blue
                                )
                            }
                            ActivityItemCard(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    showFilter: Boolean = false,
    onFilterSelected: ((String) -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.dimen_16_dp),
                top = dimensionResource(R.dimen.dimen_16_dp),
                end = dimensionResource(R.dimen.dimen_16_dp),
                bottom = dimensionResource(R.dimen.dimen_8_dp)
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.Gray,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )

        if (showFilter && onFilterSelected != null) {
            FilterMenu(onFilterSelected = onFilterSelected)
        }
    }
}

@Composable
fun ActivityItemCard(item: ActivityItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.dimen_16_dp),
                vertical = dimensionResource(R.dimen.dimen_6_dp)
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.dimen_2_dp)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_16_dp))
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.dimen_12_dp))
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.dimen_48_dp))
                    .clip(CircleShape)
                    .background(item.iconBgColor.copy(alpha = 0.2f))
                    .align(Alignment.CenterVertically),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = item.icon),
                    contentDescription = null,
                    tint = item.iconBgColor,
                    modifier = Modifier.size(dimensionResource(R.dimen.dimen_24_dp))
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_12_dp)))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            ) {
                Text(
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    text = item.title,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
                if (item.subtitle.isNotEmpty()) {
                    Text(
                        text = item.subtitle,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.align(Alignment.Top)
            ) {
                Text(
                    text = item.time,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                if (item.amount.isNotEmpty()) {
                    Text(
                        text = item.amount,
                        color = item.amountColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FilterMenu(
    onFilterSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                Icons.Default.FilterAlt,
                contentDescription = "Filter",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("All") },
                onClick = {
                    expanded = false
                    onFilterSelected("All")
                }
            )
            DropdownMenuItem(
                text = { Text("Expenses") },
                onClick = {
                    expanded = false
                    onFilterSelected("Expenses")
                }
            )
            DropdownMenuItem(
                text = { Text("Settlements") },
                onClick = {
                    expanded = false
                    onFilterSelected("Settlements")
                }
            )
            DropdownMenuItem(
                text = { Text("Groups") },
                onClick = {
                    expanded = false
                    onFilterSelected("Groups")
                }
            )
        }
    }
}

fun getDateGroup(timestamp: Long, today: String, yesterday: String): String {
    val now = System.currentTimeMillis()
    val oneDayMillis = 24 * 60 * 60 * 1000
    val diff = now - timestamp

    return when {
        diff < oneDayMillis -> today
        diff < 2 * oneDayMillis -> yesterday
        else -> {
            val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            format.format(Date(timestamp))
        }
    }
}