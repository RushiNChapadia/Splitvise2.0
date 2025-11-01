package com.code4galaxy.splitvise.model.repository

import com.code4galaxy.splitvise.model.datamodel.Expense
import com.code4galaxy.splitvise.model.datamodel.ExpenseCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GroupRepository {
    private val expenses = listOf(
        Expense("Flight Tickets", "you and Sam", "You", 2350.0, ExpenseCategory.FLIGHT),
        Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", 104.90, ExpenseCategory.FOOD),
        Expense("Supermarket Haul", "everyone", "Jane", 97.75, ExpenseCategory.SHOPPING),
        Expense("Movie Night", "you and Sam", "You", 40.00, ExpenseCategory.MOVIE)
    )

    fun getExpenses(): Flow<List<Expense>> = flow {
        emit(expenses)
    }
}