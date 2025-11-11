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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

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
    // Use mutableStateListOf for reactive list updates
    private val _notifications = mutableStateListOf<Notification>()
    val notifications: List<Notification> = _notifications

    init {
        // Load initial data - Replace this with DB call
        loadNotifications()
    }

    private fun loadNotifications() {
        // This should be replaced with Room database query
        val sampleNotifications = listOf(
            Notification(
                id = "1",
                icon = Icons.Default.Person,
                iconBgColor = Color(0xFF6B7280),
                title = "Ravi paid you ₹200",
                subtitle = "For: Goa Trip",
                time = "5m ago",
                timestamp = System.currentTimeMillis() - 300000,
                isUnread = true
            ),
            Notification(
                id = "2",
                icon = Icons.Default.Add,
                iconBgColor = Color(0xFF4ADE80),
                title = "New expense added to Goa Trip",
                subtitle = "Lunch at Britto's: ₹1,200",
                time = "1h ago",
                timestamp = System.currentTimeMillis() - 3600000,
                isUnread = true
            ),
            Notification(
                id = "3",
                icon = Icons.Default.Notifications,
                iconBgColor = Color(0xFFFBBF24),
                title = "Reminder: You owe Priya ₹500",
                subtitle = "For: Movie Tickets",
                time = "3h ago",
                timestamp = System.currentTimeMillis() - 10800000,
                isUnread = false
            ),
            Notification(
                id = "4",
                icon = Icons.Default.Person,
                iconBgColor = Color(0xFF4ADE80),
                title = "Aarav added you to Mumbai Flatmates",
                subtitle = "",
                time = "Yesterday",
                timestamp = System.currentTimeMillis() - 86400000,
                isUnread = false
            ),
            Notification(
                id = "5",
                icon = Icons.Default.Check,
                iconBgColor = Color(0xFF4ADE80),
                title = "Goa Trip has been settled up!",
                subtitle = "All expenses are cleared.",
                time = "Yesterday",
                timestamp = System.currentTimeMillis() - 90000000,
                isUnread = false
            )
        )
        _notifications.addAll(sampleNotifications)
    }

    // Mark single notification as read
    fun markAsRead(notificationId: String) {
        val index = _notifications.indexOfFirst { it.id == notificationId }
        if (index != -1) {
            val notification = _notifications[index]
            if (notification.isUnread) {
                _notifications[index] = notification.copy(isUnread = false)
                // TODO: Update in database
                // notificationRepository.markAsRead(notificationId)
            }
        }
    }

    // Mark all notifications as read
    fun markAllAsRead() {
        _notifications.forEachIndexed { index, notification ->
            if (notification.isUnread) {
                _notifications[index] = notification.copy(isUnread = false)
            }
        }
        // TODO: Update all in database
        // notificationRepository.markAllAsRead()
    }

    // Get today's notifications
    fun getTodayNotifications(): List<Notification> {
        val oneDayAgo = System.currentTimeMillis() - 86400000
        return _notifications.filter { it.timestamp >= oneDayAgo }
    }

    // Get yesterday's notifications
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
                        "Notifications",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(padding)
        ) {
            // Today section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "TODAY",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Mark all as read",
                        fontSize = 14.sp,
                        color = Color(0xFF4ADE80),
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
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "YESTERDAY",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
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
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isUnread) Color(0xFFF9FAFB) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(notification.iconBgColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = notification.icon,
                        contentDescription = null,
                        tint = notification.iconBgColor,
                        modifier = Modifier.size(24.dp)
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
                            modifier = Modifier.padding(top = 2.dp)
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
                            .padding(top = 4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4ADE80))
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