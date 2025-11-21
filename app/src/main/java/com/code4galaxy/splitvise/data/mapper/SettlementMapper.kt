package com.code4galaxy.splitvise.data.mapper

import com.code4galaxy.splitvise.data.datamodel.SettlementDto
import com.code4galaxy.splitvise.domain.model.Settlement

fun Settlement.toDto(): SettlementDto {
    return SettlementDto(
        id = id.takeIf { it.isNotEmpty() },
        fromUserId = fromUserId,
        toUserId = toUserId,
        amount = amount,
        note = note,
        groupId = groupId,
        groups = groups,
        type = type,
        status = status,
        createdAt = createdAt
    )
}

fun SettlementDto.toDomain(): Settlement {
    return Settlement(
        id = id ?: "",
        fromUserId = fromUserId ?: "",
        toUserId = toUserId ?: "",
        amount = amount ?: 0.0,
        note = note ?: "",
        groupId = groupId,
        groups = groups,
        type = type ?: "friend",
        status = status ?: "completed",
        createdAt = createdAt ?: System.currentTimeMillis()
    )
}