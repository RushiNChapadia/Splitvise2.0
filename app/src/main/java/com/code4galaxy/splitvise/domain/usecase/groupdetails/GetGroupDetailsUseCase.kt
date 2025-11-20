package com.code4galaxy.splitvise.domain.usecase.groupdetails


import com.code4galaxy.splitvise.domain.model.Expense
import com.code4galaxy.splitvise.presentation.viewmodel.MemberBalanceUiModel
import java.text.SimpleDateFormat
import java.util.*

class GetGroupDetailsUseCase {

    fun sortExpensesByDate(expenses: List<Expense>): List<Expense> {
        return expenses.sortedByDescending { it.date }
    }

    fun groupExpensesByMonth(expenses: List<Expense>): Map<String, List<Expense>> {
        val grouped = linkedMapOf<String, MutableList<Expense>>()
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        expenses.forEach {
            val month = sdf.format(Date(it.date))
            grouped.getOrPut(month) { mutableListOf() }.add(it)
        }
        return grouped
    }

    fun calculateMemberBalances(
        expenses: List<Expense>,
        currentUserId: String,
        members: List<String>
    ): List<MemberBalanceUiModel> {
        val me = currentUserId.trim()
        val balances = mutableMapOf<String, Double>()

        expenses.forEach { expense ->
            val payer = expense.paidBy.trim()
            expense.shares.forEach { share ->
                val userId = share.userId.trim()
                val amount = share.amountOwed ?: 0.0
                if (userId.isBlank()) return@forEach

                if (payer == me && userId != me) {
                    balances[userId] = (balances[userId] ?: 0.0) + amount
                }
                if (userId == me && payer != me) {
                    balances[payer] = (balances[payer] ?: 0.0) - amount
                }
            }
        }

        return balances
            .filter { (userId, amt) -> userId != me && amt != 0.0 }
            .map { (userId, amt) ->
                MemberBalanceUiModel(userName = userId, userId = userId, amount = amt)
            }
    }
}
