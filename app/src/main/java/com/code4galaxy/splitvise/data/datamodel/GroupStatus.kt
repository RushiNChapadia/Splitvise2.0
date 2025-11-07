package com.code4galaxy.splitvise.data.datamodel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import com.code4galaxy.splitvise.domain.model.Group
import com.code4galaxy.splitvise.presentation.view.theme.DarkGrayIcon
import com.code4galaxy.splitvise.presentation.view.theme.PurpleIcon
import com.code4galaxy.splitvise.presentation.view.theme.Teal

sealed class GroupStatus {
    data class YouAreOwed(val amount: Int) : GroupStatus()
    data class YouOwe(val amount: Int) : GroupStatus()
    object SettledUp : GroupStatus()
}

val sampleGroups = listOf(
    Group(
        id = "1",
        name = "Goa Trip",
        icon = Icons.Default.Place,
        iconBackgroundColor = Teal,
        status = GroupStatus.YouAreOwed(500)
    ),
    Group(
        id = "2",
        name = "Apartment Rent",
        icon = Icons.Default.Home,
        iconBackgroundColor = PurpleIcon,
        status = GroupStatus.YouOwe(250)
    ),
    Group(
        id = "3",
        name = "Weekend Dinner",
        icon = Icons.Default.Restaurant,
        iconBackgroundColor = DarkGrayIcon,
        status = GroupStatus.SettledUp
    )
)