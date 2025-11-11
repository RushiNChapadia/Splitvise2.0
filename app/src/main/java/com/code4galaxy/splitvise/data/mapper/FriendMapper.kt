package com.code4galaxy.splitvise.data.mapper

import com.code4galaxy.splitvise.data.datamodel.FriendDto
import com.code4galaxy.splitvise.domain.model.Friend

fun FriendDto.toFriend(): Friend {
    val netAmount = owedAmount - oweAmount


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
