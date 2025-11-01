package com.code4galaxy.splitvise.data.datamodel

import androidx.compose.ui.graphics.Color

data class Friend(
    val name: String,
    val imageUrl: String,
    val statusText: String,
    val amount: String,
    val statusColor: Color
)
