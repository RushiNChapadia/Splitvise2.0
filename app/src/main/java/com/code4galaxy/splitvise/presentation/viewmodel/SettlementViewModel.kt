package com.code4galaxy.splitvise.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.model.Settlement
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import com.code4galaxy.splitvise.domain.usecase.expense.AddSettlementUseCase
import com.code4galaxy.splitvise.domain.usecase.expense.GetAllSettlementsUseCase
import com.code4galaxy.splitvise.domain.usecase.expense.GetUserBalancesUseCase
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettlementViewModel @Inject constructor(
    private val addSettlementUseCase: AddSettlementUseCase,
    private val getUserBalancesUseCase: GetUserBalancesUseCase,
    private val getAllSettlementsUseCase: GetAllSettlementsUseCase,
    private val friendsRepository: FriendsRepository
) : ViewModel() {

    private val _state = MutableStateFlow<List<Settlement>>(emptyList())
    val state: StateFlow<List<Settlement>> = _state

    private val _balances = MutableStateFlow<Map<String, Double>>(emptyMap())
    val balances: StateFlow<Map<String, Double>> = _balances

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun settleFriend(friend: Friend, amount: Double, note: String) {
        viewModelScope.launch {
            try {
                val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "unknown_user"

                // Create a settlement entry for Firestore
                val settlement = Settlement(
                    fromUserId = currentUserId,
                    toUserId = friend.id,
                    amount = amount,
                    note = note,
                    groupId = null,
                    type = "friend",
                    status = "completed",
                    createdAt = System.currentTimeMillis()
                )

                Log.d("SettlementViewModel", "Adding settlement for friend: ${friend.name}")

                // Step 1️⃣ Add the settlement entry
                when (val addResult = addSettlementUseCase(settlement)) {
                    is ResultWrapper.Success -> {
                        Log.d("SettlementViewModel", "Settlement added successfully")

                        // Step 2️⃣ Update friend record to show settled
                        val updatedFriend = friend.copy(
                            amount = 0.0,
                            statusText = "Settled up"
                        )

                        when (val friendUpdate = friendsRepository.addFriend(updatedFriend)) {
                            is ResultWrapper.Success -> {
                                Log.d("SettlementViewModel", "Friend updated successfully.")
                                getAllSettlements() // refresh local data
                            }
                            is ResultWrapper.Error -> {
                                Log.e("SettlementViewModel", "Error updating friend: ${friendUpdate.throwable.message}")
                            }
                            else -> Unit
                        }
                    }

                    is ResultWrapper.Error -> {
                        Log.e("SettlementViewModel", "Error adding settlement: ${addResult.throwable.message}")
                    }

                    else -> Unit
                }

            } catch (e: Exception) {
                Log.e("SettlementViewModel", "Unexpected error during settlement: ${e.message}")
            }
        }
    }

    fun getAllSettlements() {
        viewModelScope.launch {
            when (val res = getAllSettlementsUseCase()) {
                is ResultWrapper.Success -> {
                    _state.value = res.data
                    Log.d("SettlementViewModel", "Fetched ${res.data.size} settlements from Firestore")
                }
                is ResultWrapper.Error -> {
                    Log.e("SettlementViewModel", "Error fetching settlements: ${res.throwable.message}")
                }
                else -> Unit
            }
        }
    }

    fun loadUserBalances() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch

            when (val result = getUserBalancesUseCase(userId)) {
                is ResultWrapper.Success -> {
                    _balances.value = result.data
                }
                is ResultWrapper.Error -> {
                    Log.e("SettlementViewModel", "Error: ${result.throwable.message}")
                }
                else -> Unit
            }
            _isLoading.value = false
        }
    }

    fun settleAmount(otherUserId: String, amount: Double, note: String) {
        viewModelScope.launch {
            val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch

            val settlement = Settlement(
                fromUserId = currentUserId,
                toUserId = otherUserId,
                amount = amount,
                note = note,
                type = "partial", // or "full" based on balance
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
