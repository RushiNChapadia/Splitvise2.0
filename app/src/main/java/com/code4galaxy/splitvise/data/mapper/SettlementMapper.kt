package com.code4galaxy.splitvise.data.mapper

import com.code4galaxy.splitvise.data.datamodel.SettlementDto
import com.code4galaxy.splitvise.domain.model.Settlement

fun SettlementDto.toDomain(): Settlement = Settlement(
    id = id ?: "",
    fromUserId = fromUserId ?: "",
    toUserId = toUserId ?: "",
    amount = amount ?: 0.0,
    note = note ?: "",
    groupId = groupId,
    type = type ?: "friend",
    status = status ?: "completed",
    createdAt = createdAt ?: System.currentTimeMillis()
)

fun Settlement.toDto(): SettlementDto = SettlementDto(
    id = if (id.isBlank()) null else id,
    fromUserId = fromUserId,
    toUserId = toUserId,
    amount = amount,
    note = note,
    groupId = groupId,
    type = type,
    status = status,
    createdAt = createdAt
)
