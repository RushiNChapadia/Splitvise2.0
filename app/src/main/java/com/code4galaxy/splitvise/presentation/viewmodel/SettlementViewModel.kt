package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.Settlement
import com.code4galaxy.splitvise.domain.usecase.expense.AddSettlementUseCase
import com.code4galaxy.splitvise.domain.usecase.expense.GetAllSettlementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettlementViewModel @Inject constructor(
    private val addSettlementUseCase: AddSettlementUseCase,
    private val getAllSettlementsUseCase: GetAllSettlementsUseCase
) : ViewModel() {

    private val _settlements = MutableStateFlow<List<Settlement>>(emptyList())
    val settlements: StateFlow<List<Settlement>> = _settlements


    fun addSettlement(
        fromUserId: String,
        toUserId: String,
        amount: Double,
        note: String
    ) {
        val settlement = Settlement(
            fromUserId = fromUserId,
            toUserId = toUserId,
            amount = amount,
            groupId = "group_dummy",
            status = "completed"
        )

        viewModelScope.launch {
            when (val res = addSettlementUseCase(settlement)) {
                is ResultWrapper.Success -> {
                    println("✅ Settlement added successfully! Note: $note")
                    getAllSettlements()
                }
                is ResultWrapper.Error -> {
                    println("❌ Error adding settlement: ${res.throwable.message}")
                }
                else -> Unit
            }
        }
    }

    fun getAllSettlements() {
        viewModelScope.launch {
            when (val res = getAllSettlementsUseCase()) {
                is ResultWrapper.Success -> {
                    _settlements.value = res.data
                    println("📊 Total settlements fetched: ${res.data.size}")
                }
                is ResultWrapper.Error -> {
                    println("❌ Error fetching settlements: ${res.throwable.message}")
                }
                else -> Unit
            }
        }
    }
}
