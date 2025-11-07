package com.code4galaxy.splitvise.data.mapper

import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ExpenseCategory

fun ExpenseDto.toDomain(): Expense {
    return Expense(
        id = id ?: "",
        title = title ?: "",
        description = description ?: "",
        paidBy = paidBy ?: "",
        amount = amount ?: 0.0,
        category = category?.let { ExpenseCategory.valueOf(it) } ?: ExpenseCategory.FOOD,
        createdAt = createdAt ?: 0L
    )
}

fun Expense.toDto(): ExpenseDto {
    return ExpenseDto(
        id = if (id.isBlank()) null else id,
        title = title,
        description = description,
        paidBy = paidBy,
        amount = amount,
        category = category.name,
        createdAt = createdAt
    )
}
