package com.code4galaxy.splitvise.data.mapper

import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.data.datamodel.ParticipantShareDto
import com.code4galaxy.splitvise.domain.model.Expense
import com.code4galaxy.splitvise.domain.model.ParticipantShare


// -------- ParticipantShare mappers --------

fun ParticipantShareDto.toDomain(): ParticipantShare =
    ParticipantShare(
        userId = userId.orEmpty(),
        amountOwed = amountOwed
    )

fun ParticipantShare.toDto(): ParticipantShareDto =
    ParticipantShareDto(
        userId = userId,
        amountOwed = amountOwed
    )

// -------- Expense mappers --------

fun ExpenseDto.toDomain(): Expense =
    Expense(
        id = expenseId.orEmpty(),
        title = title.orEmpty(),
        amount = amount ?: 0.0,
        paidBy = paidBy.orEmpty(),
        splitAmong = splitAmong ?: emptyList(),
        groupId = groupId.orEmpty(),
        date = date ?: 0L,
        shares = shares?.map { it.toDomain() } ?: emptyList()
    )

fun Expense.toDto(): ExpenseDto =
    ExpenseDto(
        expenseId =  id,
        title = title,
        amount = amount,
        paidBy = paidBy,
        splitAmong = splitAmong,
        groupId = groupId,
        date = date,
        shares = shares.map { it.toDto() }
    )
