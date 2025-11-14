package com.code4galaxy.splitvise.domain.usecase.expense

import android.util.Log
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Settlement
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import com.code4galaxy.splitvise.domain.repository.SettlementRepository
import javax.inject.Inject
import kotlin.math.abs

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
                    balances[userId] = (balances[userId] ?: 0.0) + amount
                    Log.d("SettlementCalc", "They owe me: $userId owes $amount")
                }
                if (userId == currentUserId && payer != currentUserId) {
                    balances[payer] = (balances[payer] ?: 0.0) - amount
                    Log.d("SettlementCalc", "I owe them: I owe $payer $amount")
                }
            }
        }

        // Apply settlements - they reduce the owed amount
        settlements.forEach { settlement ->
            val from = settlement.fromUserId
            val to = settlement.toUserId
            val amt = settlement.amount

            Log.d("SettlementCalc", "Settlement: from=$from to=$to amount=$amt")

            when {
                from == currentUserId && to != currentUserId -> {
                    Log.d("SettlementCalc", "I paid $to: $amt")
                    balances[to] = (balances[to] ?: 0.0) + amt
                }
                to == currentUserId && from != currentUserId -> {
                    Log.d("SettlementCalc", "They paid me $from: $amt")
                    balances[from] = (balances[from] ?: 0.0) - amt
                }
            }
        }
        Log.d("SettlementCalc", "After settlements: $balances")
        return balances.filter { abs(it.value) >= 0.01 }
    }
}