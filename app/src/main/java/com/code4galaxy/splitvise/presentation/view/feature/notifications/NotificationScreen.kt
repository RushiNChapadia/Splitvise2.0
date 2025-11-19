package com.code4galaxy.splitvise.presentation.view.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.code4galaxy.splitvise.R

// Data class for Notification
data class Notification(
    val id: String,
    val icon: ImageVector,
    val iconBgColor: Color,
    val title: String,
    val subtitle: String,
    val time: String,
    val timestamp: Long,
    val isUnread: Boolean = false
)

// ViewModel for managing notification state
class NotificationViewModel : ViewModel() {
    private val _notifications = mutableStateListOf<Notification>()
    val notifications: List<Notification> = _notifications

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        val sampleNotifications = emptyList<Notification>()
        _notifications.addAll(sampleNotifications)
    }

    fun markAsRead(notificationId: String) {
        val index = _notifications.indexOfFirst { it.id == notificationId }
        if (index != -1) {
            val notification = _notifications[index]
            if (notification.isUnread) {
                _notifications[index] = notification.copy(isUnread = false)
            }
        }
    }

    fun markAllAsRead() {
        _notifications.forEachIndexed { index, notification ->
            if (notification.isUnread) {
                _notifications[index] = notification.copy(isUnread = false)
            }
        }
    }

    fun getTodayNotifications(): List<Notification> {
        val oneDayAgo = System.currentTimeMillis() - 86400000
        return _notifications.filter { it.timestamp >= oneDayAgo }
    }

    fun getYesterdayNotifications(): List<Notification> {
        val oneDayAgo = System.currentTimeMillis() - 86400000
        val twoDaysAgo = System.currentTimeMillis() - 172800000
        return _notifications.filter { it.timestamp in twoDaysAgo..<oneDayAgo }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val todayNotifications = remember { derivedStateOf { viewModel.getTodayNotifications() } }
    val yesterdayNotifications = remember { derivedStateOf { viewModel.getYesterdayNotifications() } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.notifications),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Left
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {

            // Show empty UI
            if (todayNotifications.value.isEmpty() && yesterdayNotifications.value.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .height(500.dp)
                            .padding(dimensionResource(R.dimen.dimen_16_dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_8_dp)))
                            Text(
                                text = "No notifications yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Gray
                            )
                        }
                    }
                }
                return@LazyColumn
            }

            // Today section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.dimen_16_dp),
                            vertical = dimensionResource(R.dimen.dimen_8_dp)
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.today),
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        stringResource(R.string.mark_all_as_read),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable {
                            viewModel.markAllAsRead()
                        }
                    )
                }
            }

            items(
                items = todayNotifications.value,
                key = { it.id }
            ) { notification ->
                NotificationItem(
                    notification = notification,
                    onClick = {
                        viewModel.markAsRead(notification.id)
                    }
                )
            }

            // Yesterday section
            if (yesterdayNotifications.value.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
                    Text(
                        stringResource(R.string.yesterday),
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.dimen_16_dp),
                            vertical = dimensionResource(R.dimen.dimen_8_dp)
                        )
                    )
                }

                items(
                    items = yesterdayNotifications.value,
                    key = { it.id }
                ) { notification ->
                    NotificationItem(
                        notification = notification,
                        onClick = {
                            viewModel.markAsRead(notification.id)
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun NotificationItem(
    notification: Notification,
    onClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(dimensionResource(R.dimen.dimen_2_dp)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.dimen_16_dp),
                vertical = dimensionResource(R.dimen.dimen_4_dp)
            )
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isUnread) Color(0xFFF9FAFB) else MaterialTheme.colorScheme.background
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.dimen_16_dp),
                    vertical = dimensionResource(R.dimen.dimen_12_dp)
                ),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dimen_12_dp))
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.dimen_48_dp))
                        .clip(CircleShape)
                        .background(notification.iconBgColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = notification.icon,
                        contentDescription = null,
                        tint = notification.iconBgColor,
                        modifier = Modifier.size(dimensionResource(R.dimen.dimen_24_dp))
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = notification.title,
                        fontSize = 15.sp,
                        fontWeight = if (notification.isUnread) FontWeight.SemiBold else FontWeight.Normal,
                        color = Color.Black
                    )
                    if (notification.subtitle.isNotEmpty()) {
                        Text(
                            text = notification.subtitle,
                            fontSize = 13.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = dimensionResource(R.dimen.dimen_2_dp))
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = notification.time,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                if (notification.isUnread) {
                    Box(
                        modifier = Modifier
                            .padding(top = dimensionResource(R.dimen.dimen_4_dp))
                            .size(dimensionResource(R.dimen.dimen_8_dp))
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun NotificationScreenPrev() {
    NotificationScreen()
}
