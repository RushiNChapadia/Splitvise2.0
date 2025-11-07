package com.code4galaxy.splitvise.domain.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.code4galaxy.splitvise.data.datamodel.GroupStatus

data class Group(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val iconBackgroundColor: Color,
    val status: GroupStatus
)