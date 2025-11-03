package com.code4galaxy.splitvise.data.datamodel

import androidx.compose.ui.graphics.Color
import com.code4galaxy.splitvise.presentation.view.theme.GreenOwed
import com.code4galaxy.splitvise.presentation.view.theme.RedOwe

data class Friend(
    val name: String,
    val imageUrl: String,
    val statusText: String,
    val amount: String,
    val statusColor: Color
)


val sampleFriends = listOf(
    Friend(
        name = "Rahul Kumar",
        imageUrl = "",
        statusText = "owes you",
        amount = "₹300",
        statusColor = GreenOwed
    ),
    Friend(
        name = "Priya Sharma",
        imageUrl = "",
        statusText = "you owe",
        amount = "₹150",
        statusColor = RedOwe
    ),
    Friend(
        name = "Amit Patel",
        imageUrl = "",
        statusText = "settled up",
        amount = "₹0",
        statusColor = Color.Gray
    ),
    Friend(
        name = "Sneha Reddy",
        imageUrl = "",
        statusText = "owes you",
        amount = "₹200",
        statusColor = GreenOwed
    ),
    Friend(
        name = "Vikram Singh",
        imageUrl = "",
        statusText = "you owe",
        amount = "₹450",
        statusColor = RedOwe
    )
)