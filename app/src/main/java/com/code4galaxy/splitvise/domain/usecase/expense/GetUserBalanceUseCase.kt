package com.code4galaxy.splitvise.domain.usecase.expense

import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Settlement
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import com.code4galaxy.splitvise.domain.repository.SettlementRepository
import javax.inject.Inject

class GetUserBalancesUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val settlementRepository: SettlementRepository
) {
    suspend operator fun invoke(userId: String): ResultWrapper<Map<String, Double>> {
        return try {
            val expensesResult = expenseRepository.getAllUserExpenses(userId)
            val settlementsResult = settlementRepository.getAllSettlements()

            if (expensesResult !is ResultWrapper.Success || settlementsResult !is ResultWrapper.Success) {
                return ResultWrapper.Error(Exception("Failed to fetch data"))
            }

            val expenses = expensesResult.data
            val settlements = settlementsResult.data

            // Calculate net balances
            val balances = calculateNetBalances(userId, expenses, settlements)

            ResultWrapper.Success(balances)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    private fun calculateNetBalances(
        currentUserId: String,
        expenses: List<Expense>,
        settlements: List<Settlement>
    ): Map<String, Double> {
        val balances = mutableMapOf<String, Double>()

        // Add expense balances
        expenses.forEach { expense ->
            val payer = expense.paidBy.trim()
            expense.shares.forEach { share ->
                val userId = share.userId.trim()
                val amount = share.amountOwed

                if (payer == currentUserId && userId != currentUserId) {
                    // Others owe me
                    balances[userId] = (balances[userId] ?: 0.0) + amount
                }
                if (userId == currentUserId && payer != currentUserId) {
                    // I owe others
                    balances[payer] = (balances[payer] ?: 0.0) - amount
                }
            }
        }

        // Subtract settlements
        settlements.forEach { settlement ->
            when {
                settlement.fromUserId == currentUserId -> {
                    // I paid someone
                    balances[settlement.toUserId] =
                        (balances[settlement.toUserId] ?: 0.0) - settlement.amount
                }
                settlement.toUserId == currentUserId -> {
                    // Someone paid me
                    balances[settlement.fromUserId] =
                        (balances[settlement.fromUserId] ?: 0.0) + settlement.amount
                }
            }
        }

        return balances.filter { it.value != 0.0 }
    }
}