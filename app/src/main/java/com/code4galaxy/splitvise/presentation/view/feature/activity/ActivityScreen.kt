package com.code4galaxy.splitvise.presentation.view.feature.activity

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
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
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = Color.Gray,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun ActivityItemCard(item: ActivityItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(item.iconBgColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = item.icon),
                    contentDescription = null,
                    tint = item.iconBgColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.SemiBold,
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

            Box(modifier = Modifier.fillMaxHeight(),
                contentAlignment = Alignment.TopEnd
            ){
                Column(horizontalAlignment = Alignment.End) {
                    if (item.amount.isNotEmpty()) {
                        Text(
                            text = item.amount,
                            color = item.amountColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = item.time,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityScreen(
    viewModel: ActivityViewModel = hiltViewModel(),
    onOpenGroup: (String) -> Unit,
    groupId: String? = null
) {
    val state by viewModel.state.collectAsState()
    val currentUserId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }

    LaunchedEffect(groupId) {
        if (groupId != null) {
            viewModel.observeGroupActivities(groupId)
        } else if (currentUserId.isNotEmpty()) {
            viewModel.handleIntent(ActivityIntent.LoadActivities(currentUserId), currentUserId)
        }
    }

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00E676))
            }
        }
        state.error != null -> Text("Error: ${state.error}", color = Color.Red, modifier = Modifier.padding(16.dp))

        state.activities.isEmpty() -> {
            // Show this if no activities
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .background(Color(0xFFF8F9FA)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Outlined.NoteAlt, contentDescription = "Note Icon")

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No activities yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your recent actions will appear here.",
                        fontSize = 14.sp,
                        color = Color.LightGray
                    )
                }
            }
        }

        else -> LazyColumn(modifier = Modifier.background(Color(0xFFF8F9FA))) {
            item {
                Text(
                    text = if (groupId != null) "Group Activity" else "Your Activity",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }

            val grouped: Map<String, List<Activities>> = state.activities.groupBy { activity ->
                getDateGroup(activity.createdAt)
            }

            grouped.forEach { (dateLabel, items) ->
                item { SectionTitle(dateLabel) }
                items(items) { activity ->
                    val item = when (activity.type) {
                        "ADD_EXPENSE" -> ActivityItem(
                            icon = R.drawable.ic_wallet,
                            title = activity.message,
                            subtitle = "Group: ${activity.groupId}",
                            amount = "",
                            time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                Date(
                                    activity.createdAt
                                )
                            ),
                            amountColor = Color(0xFFD93025),
                            iconBgColor = Color(0xFFD75348)
                        )

                        "SETTLE_UP" -> ActivityItem(
                            icon = R.drawable.outline_contract_24,
                            title = activity.message,
                            subtitle = "",
                            amount = "",
                            time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                Date(
                                    activity.createdAt
                                )
                            ),
                            amountColor = Color(0xFF00A86B),
                            iconBgColor = Color(0xFF00A86B)
                        )

                        "FRIEND_ADDED" -> ActivityItem(
                            icon = R.drawable.outline_person_add_24,
                            title = activity.message,
                            subtitle = "",
                            amount = "",
                            time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                Date(
                                    activity.createdAt
                                )
                            ),
                            amountColor = Color.Gray,
                            iconBgColor = Color(0xFFB74BFF)
                        )

                        "GROUP_CREATED" -> ActivityItem(
                            icon = R.drawable.outline_supervised_user_circle_24,
                            title = activity.message,
                            subtitle = "",
                            amount = "",
                            time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                Date(
                                    activity.createdAt
                                )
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
                                Date(
                                    activity.createdAt
                                )
                            ),
                            amountColor = Color.Gray,
                            iconBgColor = Color(0xFF6C63FF)
                        )

                        else -> ActivityItem(
                            icon = R.drawable.outline_note_stack_24,
                            title = activity.message,
                            subtitle = "",
                            amount = "",
                            time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(
                                Date(
                                    activity.createdAt
                                )
                            ),
                            amountColor = Color.Gray,
                            iconBgColor = Color.LightGray
                        )
                    }
                    ActivityItemCard(item)
                }
            }
        }
    }
}


fun getDateGroup(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val oneDayMillis = 24 * 60 * 60 * 1000
    val diff = now - timestamp

    return when {
        diff < oneDayMillis -> "Today"
        diff < 2 * oneDayMillis -> "Yesterday"
        else -> {
            val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            format.format(Date(timestamp))
        }
    }
}


@Preview(showSystemUi = true, showBackground = true)
@Composable
private fun ActivityItemCardPrev() {
    // Sample data: A list of activities
    val sampleActivities = listOf(
        ActivityItem(
            icon = R.drawable.ic_wallet,
            title = "Bought groceries",
            subtitle = "Group: Family",
            amount = "$50",
            time = "12:30 PM",
            amountColor = Color(0xFFD93025),
            iconBgColor = Color(0xFFD75348)
        ),
        ActivityItem(
            icon = R.drawable.outline_contract_24,
            title = "Settled up with John",
            subtitle = "",
            amount = "$100",
            time = "1:15 PM",
            amountColor = Color(0xFF00A86B),
            iconBgColor = Color(0xFF00A86B)
        ),
        ActivityItem(
            icon = R.drawable.outline_person_add_24,
            title = "John added to the group",
            subtitle = "",
            amount = "",
            time = "2:00 PM",
            amountColor = Color.Gray,
            iconBgColor = Color(0xFFB74BFF)
        ),
        ActivityItem(
            icon = R.drawable.outline_supervised_user_circle_24,
            title = "New group created",
            subtitle = "",
            amount = "",
            time = "3:45 PM",
            amountColor = Color.Gray,
            iconBgColor = Color(0xFF6C63FF)
        ),
        ActivityItem(
            icon = R.drawable.group_deleted,
            title = "Group deleted",
            subtitle = "",
            amount = "",
            time = "4:30 PM",
            amountColor = Color.Gray,
            iconBgColor = Color(0xFF6C63FF)
        )
    )

    sampleActivities.forEach { item -> ActivityItemCard(item) }
}