package com.code4galaxy.splitvise.data.mapper

import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.data.datamodel.ParticipantShareDto
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ParticipantShare

fun ExpenseDto.toDomain(): Expense {
    return Expense(
        expenseId = expenseId ?: "",
        title = title ?: "",
        amount = amount ?: 0.0,
        paidBy = paidBy ?: "",
        splitAmong = splitAmong ?: emptyList(),
        date = date ?: System.currentTimeMillis(),
        notes = notes ?: "",
        groupId = groupId ?: "",
        shares = shares?.map {
            ParticipantShare(
                userId = it.userId ?: "",
                amountOwed = it.amountOwed ?: 0.0,
                status = it.status ?: "PENDING"
            )
        } ?: emptyList()
    )
}

fun Expense.toDto(): ExpenseDto {
    return ExpenseDto(
        expenseId = if (expenseId.isBlank()) null else expenseId,
        title = title,
        amount = amount,
        paidBy = paidBy,
        splitAmong = splitAmong,
        date = date,
        notes = notes,
        groupId = groupId,
        shares = shares.map {
            ParticipantShareDto(
                userId = it.userId,
                amountOwed = it.amountOwed,
                status = it.status
            )
        }
    )
}
