package com.code4galaxy.splitvise.domain.usecase.expense

import android.util.Log
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.BalanceBreakdown
import com.code4galaxy.splitvise.domain.model.Expense
import com.code4galaxy.splitvise.domain.model.Settlement
import com.code4galaxy.splitvise.domain.model.UserBalanceDetail
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import com.code4galaxy.splitvise.domain.repository.SettlementRepository
import javax.inject.Inject
import kotlin.math.abs

private val TAG = GetUserBalancesUseCase::class.simpleName
class GetUserBalancesUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val settlementRepository: SettlementRepository,
    private val groupRepository: GroupRepository
) {
    suspend operator fun invoke(userId: String): ResultWrapper<Map<String, Double>> {
        return try {
            val expensesResult = expenseRepository.getAllUserExpenses(userId)
            val settlementsResult = settlementRepository.getAllSettlements()

            if (expensesResult !is ResultWrapper.Success || settlementsResult !is ResultWrapper.Success) {
                return ResultWrapper.Error(Exception("Failed to fetch data"))
            }

            val expenses = expensesResult.data
            // Filter out "final" type settlements
            val settlements = settlementsResult.data.filter { it.type != "final" }

            // Calculate net balances
            val balances = calculateNetBalances(userId, expenses, settlements)

            ResultWrapper.Success(balances)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    suspend fun invokeWithDetails(userId: String): ResultWrapper<Map<String, UserBalanceDetail>> {
        return try {
            val expensesResult = expenseRepository.getAllUserExpenses(userId)
            val settlementsResult = settlementRepository.getAllSettlements()

            if (expensesResult !is ResultWrapper.Success || settlementsResult !is ResultWrapper.Success) {
                return ResultWrapper.Error(Exception("Failed to fetch data"))
            }

            val expenses = expensesResult.data
            // Filter out "final" type settlements
            val settlements = settlementsResult.data.filter { it.type != "final" }

            // Fetch group names
            val groupIds = expenses.map { it.groupId }.distinct()
            val groupNames = mutableMapOf<String, String>()
            groupIds.forEach { groupId ->
                when (val result = groupRepository.getGroupById(groupId)) {
                    is ResultWrapper.Success -> {
                        groupNames[groupId] = result.data?.groupName ?: groupId
                    }
                    else -> {
                        groupNames[groupId] = groupId
                    }
                }
            }

            // Calculate detailed balances
            val balanceDetails = calculateDetailedBalances(userId, expenses, settlements, groupNames)

            ResultWrapper.Success(balanceDetails)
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
                val amount = share.amountOwed ?: 0.0   // <-- change here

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

    private fun calculateDetailedBalances(
        currentUserId: String,
        expenses: List<Expense>,
        settlements: List<Settlement>,
        groupNames: Map<String, String>
    ): Map<String, UserBalanceDetail> {
        val userDetails = mutableMapOf<String, MutableMap<String, Double>>()

        // Calculate balances per group per user
        Log.d(TAG, "calculateDetailedBalances: $expenses")
        expenses.forEach { expense ->
            val payer = expense.paidBy.trim()
            val groupId = expense.groupId

            expense.shares.forEach { share ->
                val userId = share.userId.trim()
                val amount = share.amountOwed ?: 0.0

                if (payer == currentUserId && userId != currentUserId) {
                    // They owe you in this group
                    addToGroupBalance(userDetails, userId, groupId, amount)
                }
                if (userId == currentUserId && payer != currentUserId) {
                    // You owe them in this group
                    addToGroupBalance(userDetails, payer, groupId, -amount)
                }
            }
        }

        // Apply settlements per group
        Log.d(TAG, "calculateDetailedBalances: $settlements")
        settlements.forEach { settlement ->
            val from = settlement.fromUserId
            val to = settlement.toUserId
            val amt = settlement.amount
            val groupId = settlement.groupId ?: "unknown"

            when {
                from == currentUserId && to != currentUserId -> {
                    addToGroupBalance(userDetails, to, groupId, amt)
                }
                to == currentUserId && from != currentUserId -> {
                    addToGroupBalance(userDetails, from, groupId, -amt)
                }
            }
        }

        // Convert to UserBalanceDetail objects
        val res =  userDetails.mapValues { (userId, groupBalances) ->
            val breakdowns = groupBalances
                .filter { abs(it.value) >= 0.01 }
                .map { (groupId, amount) ->
                    BalanceBreakdown(
                        groupId = groupId,
                        groupName = groupNames[groupId] ?: groupId,
                        amount = amount
                    )
                }

            UserBalanceDetail(
                userId = userId,
                totalBalance = breakdowns.sumOf { it.amount },
                breakdowns = breakdowns
            )
        }.filter { abs(it.value.totalBalance) >= 0.01 }

        Log.d(TAG, "calculateDetailedBalances result: $res")
        return res
    }

    private fun addToGroupBalance(
        userDetails: MutableMap<String, MutableMap<String, Double>>,
        userId: String,
        groupId: String,
        amount: Double
    ) {
        val userGroups = userDetails.getOrPut(userId) { mutableMapOf() }
        userGroups[groupId] = (userGroups[groupId] ?: 0.0) + amount
    }
}