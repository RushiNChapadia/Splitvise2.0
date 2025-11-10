package com.code4galaxy.splitvise.data.mapper

import androidx.compose.ui.graphics.Color
import com.code4galaxy.splitvise.data.datamodel.FriendDto
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.presentation.view.theme.GreenOwed
import com.code4galaxy.splitvise.presentation.view.theme.RedOwe

fun FriendDto.toFriend(): Friend {
    val netAmount = owedAmount - oweAmount

    val statusColor = when {
        netAmount > 0 -> GreenOwed
        netAmount < 0 -> RedOwe
        else -> Color.Gray
    }

    val statusText = when {
        netAmount > 0 -> "You are owed"
        netAmount < 0 -> "You owe"
        else -> "Settled up"
    }

    return Friend(
        id = id ?: "",
        name = name,
        email = email,
        phone = phone,
        imageUrl = profileImage,
        statusText = statusText,
        amount = netAmount,
        statusColor = statusColor,
        userId = userId,
        userRef = userRef
    )
}

fun Friend.toDto(): FriendDto {
    val oweAmount = if (amount < 0) -amount else 0.0
    val owedAmount = if (amount > 0) amount else 0.0

    return FriendDto(
        id = id.ifBlank { null },
        email = email,
        name = name,
        phone = phone,
        profileImage = imageUrl,
        oweAmount = oweAmount,
        owedAmount = owedAmount,
        userId = userId,
        userRef = userRef
    )
}
