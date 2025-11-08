package com.code4galaxy.splitvise.presentation.view.feature.activity

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.viewmodel.Activities
import com.code4galaxy.splitvise.presentation.viewmodel.ActivityViewModel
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
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(item.iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = item.icon),
                    contentDescription = null,
                    tint = Color.White,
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
                Text(
                    text = item.subtitle,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.amount,
                    color = item.amountColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.time,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ActivityScreen(
    viewModel: ActivityViewModel = hiltViewModel(),
    onOpenGroup: (String) -> Unit
) {
    val activityState by viewModel.activitiesState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.observeActivities("user123")
    }

    when (activityState) {
        is ResultWrapper.Loading -> {
            Text(
                text = "Loading activities...",
                modifier = Modifier.padding(16.dp)
            )
        }

        is ResultWrapper.Error -> {
            Text(
                text = "Error loading activities.",
                color = Color.Red,
                modifier = Modifier.padding(16.dp)
            )
        }

        is ResultWrapper.Success -> {
            val activities = (activityState as ResultWrapper.Success<List<Activities>>).data

            // Sort and group by date
            val grouped = activities.groupBy {
                getDateGroup(it.createdAt)
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    Text(
                        text = "Activity",
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                grouped.forEach { (dateLabel, items) ->
                    item { SectionTitle(dateLabel) }

                    items(items) { activity ->
                        val (icon, iconBg, amountColor, formattedAmount) = when (activity.type) {
                            "ADD_EXPENSE" -> Triple(
                                R.drawable.ic_wallet,
                                Color(0xFFD75348),
                                Color(0xFFD93025),
                            )
                            "SETTLE_UP" -> Triple(
                                R.drawable.ic_wallet,
                                Color(0xFF00A86B),
                                Color(0xFF00A86B),
                            )
                            "JOINED_GROUP" -> Triple(
                                R.drawable.outline_person_add_24,
                                Color(0xFFFFA500),
                                Color.Gray,
                            )
                            else -> Triple(
                                R.drawable.ic_wallet,
                                Color(0xFF888888),
                                Color.Gray,
                            )
                        }.let {
                            val amountText = when (activity.type) {
                                "SETTLE_UP" -> "200}"
                                "ADD_EXPENSE" -> "90}"
//                                 "SETTLE_UP" -> "+₹${activity.amount ?: "0"}"
//                                "ADD_EXPENSE" -> "-₹${activity.amount ?: "0"}"
                                else -> ""
                            }
                            listOf(it.first, it.second, it.third, amountText)
                        }

                        val item = ActivityItem(
                            icon = icon as Int,
                            title = activity.message,
                            subtitle = "Group: ${activity.groupId}",
                            amount = formattedAmount as String,
                            time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(activity.createdAt)),
                            amountColor = amountColor as Color,
                            iconBgColor = iconBg as Color
                        )

                        ActivityItemCard(item)
                    }
                }
            }
        }
    }
}

/** function for "Today", "Yesterday", or date */
private fun getDateGroup(timestamp: Long): String {
    val cal = Calendar.getInstance()
    val today = Calendar.getInstance()
    cal.timeInMillis = timestamp

    return when {
        isSameDay(cal, today) -> "Today"
        isYesterday(cal, today) -> "Yesterday"
        else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(cal.time)
    }
}

private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

private fun isYesterday(cal1: Calendar, today: Calendar): Boolean {
    today.add(Calendar.DAY_OF_YEAR, -1)
    val result = isSameDay(cal1, today)
    today.add(Calendar.DAY_OF_YEAR, 1)
    return result
}
