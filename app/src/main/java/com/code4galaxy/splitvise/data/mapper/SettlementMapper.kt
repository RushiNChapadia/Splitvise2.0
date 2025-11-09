package com.code4galaxy.splitvise.data.mapper

import com.code4galaxy.splitvise.data.datamodel.SettlementDto
import com.code4galaxy.splitvise.domain.Settlement

fun SettlementDto.toDomain(): Settlement = Settlement(
    id = id ?: "",
    fromUserId = fromUserId ?: "",
    toUserId = toUserId ?: "",
    amount = amount ?: 0.0,
    groupId = groupId,
    createdAt = createdAt ?: 0L,
    status = status ?: "dummy"
)

fun Settlement.toDto(): SettlementDto = SettlementDto(
    id = if (id.isBlank()) null else id,
    fromUserId = fromUserId,
    toUserId = toUserId,
    amount = amount,
    groupId = groupId,
    createdAt = createdAt,
    status = status
)
