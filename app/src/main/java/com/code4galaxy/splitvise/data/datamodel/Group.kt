package com.code4galaxy.splitvise.data.datamodel

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Group(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val iconBackgroundColor: Color,
    val status: GroupStatus
)