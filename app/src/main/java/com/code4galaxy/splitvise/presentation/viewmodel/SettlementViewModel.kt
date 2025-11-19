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


private val TAG = SettlementViewModel::class.simpleName
@HiltViewModel
class SettlementViewModel @Inject constructor(
    private val addSettlementUseCase: AddSettlementUseCase,
    private val getUserBalancesUseCase: GetUserBalancesUseCase,
    private val userRepository: UserRepository
) : ViewModel() {
    
    init {
        Log.d(TAG, "Creation: SMH")
    }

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
                    Log.d(TAG, "loadUserBalances: ${detailsResult.data}")
                }
                is ResultWrapper.Error -> {
                    Log.e("SettlementViewModel", "Error loading details: ${detailsResult.throwable.message}")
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
}