package com.code4galaxy.splitvise.domain.model

import androidx.compose.ui.graphics.Color
import com.code4galaxy.splitvise.presentation.view.theme.GreenOwed
import com.code4galaxy.splitvise.presentation.view.theme.RedOwe
import kotlin.String

data class Friend(
    val id: String = "",
    val name: String,
    val email: String = "",
    val phone: String = "",
    val imageUrl: String = "",
    val statusText: String = "settled up",
    val amount: Double = 0.00,
    val statusColor: Color = Color.Gray,
    val userId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    var userRef: String = ""
)


val sampleFriends = listOf(
    Friend(
        id = "1",
        name = "Rahul Kumar",
        imageUrl = "",
        statusText = "owes you",
        amount = 300.00,
        statusColor = GreenOwed,
        userId = ""
    ),
    Friend(
        id = "2",
        name = "Priya Sharma",
        imageUrl = "",
        statusText = "you owe",
        amount = 150.00,
        statusColor = RedOwe,
        userId = ""
    ),
    Friend(
        id = "3",
        name = "Amit Patel",
        imageUrl = "",
        statusText = "settled up",
        amount = 0.00,
        statusColor = Color.Gray,
        userId = ""
    ),
    Friend(
        id = "4",
        name = "Sneha Reddy",
        imageUrl = "",
        statusText = "owes you",
        amount = 200.00,
        statusColor = GreenOwed,
        userId = ""
    ),
    Friend(
        id = "5",
        name = "Vikram Singh",
        imageUrl = "",
        statusText = "you owe",
        amount = 450.00,
        statusColor = RedOwe,
        userId = ""
    )
)