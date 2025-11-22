package com.code4galaxy.splitvise.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Settlement
import com.code4galaxy.splitvise.domain.model.UserBalanceDetail
import com.code4galaxy.splitvise.domain.repository.UserRepository
import com.code4galaxy.splitvise.domain.usecase.expense.AddSettlementUseCase
import com.code4galaxy.splitvise.domain.usecase.expense.GetUserBalancesUseCase
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs


@HiltViewModel
class SettlementViewModel @Inject constructor(
    private val addSettlementUseCase: AddSettlementUseCase,
    private val getUserBalancesUseCase: GetUserBalancesUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow<List<Settlement>>(emptyList())
    val state: StateFlow<List<Settlement>> = _state

    private val _balances = MutableStateFlow<Map<String, Double>>(emptyMap())
    val balances: StateFlow<Map<String, Double>> = _balances

    private val _balanceDetails = MutableStateFlow<Map<String, UserBalanceDetail>>(emptyMap())
    val balanceDetails: StateFlow<Map<String, UserBalanceDetail>> = _balanceDetails

    private val _userNames = MutableStateFlow<Map<String, String>>(emptyMap())
    val userNames: StateFlow<Map<String, String>> = _userNames

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadUserBalances() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch

            // Load basic balances
            when (val result = getUserBalancesUseCase(userId)) {
                is ResultWrapper.Success -> {
                    _balances.value = result.data
                    // Fetch names for all users in balances
                    fetchUserNames(result.data.keys.toList())
                    Log.d("SettlementViewModel", "loadUserBalances: ${result.data}")
                }

                is ResultWrapper.Error -> {
                    Log.e("SettlementViewModel", "Error: ${result.throwable.message}")
                }

                else -> Unit
            }

            // Load detailed balances with breakdowns
            when (val detailsResult = getUserBalancesUseCase.invokeWithDetails(userId)) {
                is ResultWrapper.Success -> {
                    _balanceDetails.value = detailsResult.data
                }

                else -> Unit
            }

            _isLoading.value = false
        }
    }

    private suspend fun fetchUserNames(userIds: List<String>) {
        val names = mutableMapOf<String, String>()
        userIds.forEach { userId ->
            when (val result = userRepository.getUser(userId)) {
                is ResultWrapper.Success -> {
                    names[userId] = result.data.name ?: userId
                }

                else -> {
                    names[userId] = userId // Fallback to ID
                }
            }
        }
        _userNames.value = names
    }

    @Deprecated("Use settleAmountByGroups instead")
    fun settleAmount(otherUserId: String, amount: Double, note: String) {
        viewModelScope.launch {
            val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            val currentBalance = _balances.value[otherUserId] ?: 0.0

            // Determine direction based on current balance
            val (fromUser, toUser) = if (currentBalance < 0) {
                // You owe them - you pay
                currentUserId to otherUserId
            } else {
                // They owe you - they pay you
                otherUserId to currentUserId
            }

            val settlement = Settlement(
                fromUserId = fromUser,
                toUserId = toUser,
                amount = amount,
                note = note,
                groupId = null,
                type = "partial",
                status = "completed",
                createdAt = System.currentTimeMillis()
            )

            when (addSettlementUseCase(settlement)) {
                is ResultWrapper.Success -> {
                    loadUserBalances() // Refresh
                }

                is ResultWrapper.Error -> {
                    Log.e("SettlementViewModel", "Settlement failed")
                }

                else -> Unit
            }
        }
    }

    /**
     * Settle debts by specific groups
     * Creates a settlement for each selected group with the appropriate amount
     * Settles offset groups when selected amount exceeds offset amount
     */
    fun settleAmountByGroups(
        userId: String,
        selectedGroupIds: List<String>,
        userBalanceDetail: UserBalanceDetail,
        note: String
    ) {
        viewModelScope.launch {
            val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch

            // Store group names for summary
            val settledGroupNames = mutableListOf<String>()
            val allSettlements = mutableListOf<Settlement>()

            // Settle the selected groups
            selectedGroupIds.forEach { groupId ->
                val breakdown = userBalanceDetail.breakdowns.find { it.groupId == groupId }
                if (breakdown != null) {
                    settledGroupNames.add(breakdown.groupName)
                    val amount = abs(breakdown.amount)

                    val (fromUser, toUser) = if (breakdown.amount < 0) {
                        currentUserId to userId
                    } else {
                        userId to currentUserId
                    }

                    val settlement = Settlement(
                        fromUserId = fromUser,
                        toUserId = toUser,
                        amount = amount,
                        note = note,
                        groupId = groupId,
                        type = "partial",
                        status = "completed",
                        createdAt = System.currentTimeMillis()
                    )

                    allSettlements.add(settlement)

                    // Save individual settlement
                    when (addSettlementUseCase(settlement)) {
                        is ResultWrapper.Error -> {
                            Log.e("SettlementViewModel", "Failed to settle group: ${breakdown.groupName}")
                        }
                        else -> Unit
                    }
                }
            }

            // Calculate selected amount and offset
            val allBreakdowns = userBalanceDetail.breakdowns
            val selectedBreakdownsSign = selectedGroupIds.mapNotNull { id ->
                allBreakdowns.find { it.groupId == id }?.amount
            }.firstOrNull()

            var offsetAmount = 0.0

            if (selectedBreakdownsSign != null) {
                val selectedTotal = selectedGroupIds.mapNotNull { id ->
                    allBreakdowns.find { it.groupId == id }?.amount
                }.sumOf { abs(it) }

                val offsetGroups = if (selectedBreakdownsSign < 0) {
                    allBreakdowns.filter { it.amount > 0 }
                } else {
                    allBreakdowns.filter { it.amount < 0 }
                }

                offsetAmount = offsetGroups.sumOf { abs(it.amount) }

                // Settle offsets if selected >= offset
                if (selectedTotal >= offsetAmount && offsetAmount > 0) {
                    offsetGroups.forEach { breakdown ->
                        settledGroupNames.add(breakdown.groupName)
                        val amount = abs(breakdown.amount)

                        val (fromUser, toUser) = if (breakdown.amount < 0) {
                            currentUserId to userId
                        } else {
                            userId to currentUserId
                        }

                        val settlement = Settlement(
                            fromUserId = fromUser,
                            toUserId = toUser,
                            amount = amount,
                            note = "Auto-offset: $note",
                            groupId = breakdown.groupId,
                            type = "partial",
                            status = "completed",
                            createdAt = System.currentTimeMillis()
                        )

                        allSettlements.add(settlement)

                        // Save individual offset settlement
                        when (addSettlementUseCase(settlement)) {
                            is ResultWrapper.Error -> {
                                Log.e("SettlementViewModel", "Failed to settle offset: ${breakdown.groupName}")
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // Create final summary settlement with ACTUAL payment amount (after offset)
            if (allSettlements.isNotEmpty()) {
                // Calculate the selected total
                val settleableSelected = selectedGroupIds.mapNotNull { id ->
                    allBreakdowns.find { it.groupId == id }?.amount
                }.sumOf { abs(it) }

                // Calculate actual payment amount (same logic as PaymentScreen)
                val willApplyOffset = settleableSelected >= offsetAmount && offsetAmount > 0 && selectedGroupIds.isNotEmpty()
                val actualPaymentAmount = if (willApplyOffset) {
                    settleableSelected - offsetAmount
                } else {
                    settleableSelected
                }

                val firstSettlement = allSettlements.first()

                val finalSettlement = Settlement(
                    fromUserId = firstSettlement.fromUserId,
                    toUserId = firstSettlement.toUserId,
                    amount = actualPaymentAmount, // Use actual payment amount, not total of all settlements
                    note = note,
                    groupId = null, // No specific group for summary
                    groups = settledGroupNames.distinct(), // All settled group names
                    type = "final", // Mark as final summary
                    status = "completed",
                    createdAt = System.currentTimeMillis()
                )

                when (addSettlementUseCase(finalSettlement)) {
                    is ResultWrapper.Error -> {
                        Log.e("SettlementViewModel", "Failed to save final settlement summary")
                    }
                    else -> {
                        Log.d("SettlementViewModel", "Final settlement saved: $$actualPaymentAmount for groups: $settledGroupNames")
                    }
                }
            }

            loadUserBalances()
        }
    }
}