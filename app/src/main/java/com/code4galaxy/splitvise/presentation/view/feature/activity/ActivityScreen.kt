package com.code4galaxy.splitvise.presentation.view.feature.activity

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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


data class ActivityItem(
    @DrawableRes val icon: Int,
    val title: String,
    val subtitle: String,
    val amount: String,
    val time: String,
    val amountColor: Color,
    val iconBgColor: Color
)

// handle titles based on dates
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

//@Composable
//fun ActivityScreen(
//    onOpenGroup: (String) -> Unit
//) {
//    // Collect state from ViewModel
////    val activityState by viewModel.activitiesState.collectAsState()
//
//    // Trigger fetching activities
////    LaunchedEffect(userId) {
////        viewModel.observeActivities(userId)
////    }
//
//    // Map Activities -> ActivityItem
////    val activityItems = when (activityState) {
////        is ResultWrapper.Loading -> emptyList<ActivityItem>() // need to  handle errors
////        is ResultWrapper.Error -> emptyList<ActivityItem>()
////        is ResultWrapper.Success -> {
////            (activityState as ResultWrapper.Success<List<Activities>>).data.map { activity ->
////                ActivityItem(
////                    icon = R.drawable.ic_wallet, // you can set different icons based on activity.type
////                    title = activity.message,
////                    subtitle = if (activity.groupId.isNotEmpty()) "Group: ${activity.groupId}" else "Personal",
////                    amount = "", // you can parse amount from message or add it to Activities model
////                    time = java.text.SimpleDateFormat("hh:mm a").format(java.util.Date(activity.createdAt)),
////                    amountColor = if (activity.type == "SETTLE_UP") Color(0xFF00A86B) else Color(0xFFD93025),
////                    iconBgColor = Color(0xFFE0E0E0)
////                )
////            }
////        }
////    }
//
//    // Optional: group by day (Today, Yesterday, older). For simplicity, showing as one list
//    LazyColumn(modifier = Modifier.fillMaxSize()) {
//        item {
//            Text(
//                text = "Activity",
//                fontWeight = FontWeight.Bold,
//                fontSize = 24.sp,
//                modifier = Modifier.padding(16.dp),
//                color = MaterialTheme.colorScheme.onBackground
//            )
//        }
//
////        items(activityItems) { ActivityItemCard(it) }
//    }
//}

@Composable
fun ActivityItemCard(
    item: ActivityItem) {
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
            // Circular icon background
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

            // Title & subtitle text
            Column(
                modifier = Modifier.weight(1f)
            ) {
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

            Spacer(modifier = Modifier.width(8.dp))

            // Amount & time text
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
    // Collect state from ViewModel
    val activityState by viewModel.activitiesState.collectAsState()

    // Load once when the screen opens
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

                items(activities) { activity ->
                    val item = ActivityItem(
                        icon = R.drawable.ic_wallet,
                        title = activity.message,
                        subtitle = "Group: ${activity.groupId}",
                        amount = if (activity.type == "ADD_EXPENSE") "+₹500" else "",
                        time = java.text.SimpleDateFormat("hh:mm a").format(java.util.Date(activity.createdAt)),
                        amountColor = if (activity.type == "SETTLE_UP") Color(0xFF00A86B) else Color(0xFFD93025),
                        iconBgColor = Color(0xFFD9F9E7)
                    )
                    ActivityItemCard(item)
                }
            }
        }
    }
}
