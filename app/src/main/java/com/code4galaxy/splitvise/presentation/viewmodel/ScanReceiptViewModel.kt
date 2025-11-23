package com.code4galaxy.splitvise.presentation.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.data.repository.GeminiReceiptService
import com.code4galaxy.splitvise.domain.model.ParticipantShare
import com.code4galaxy.splitvise.domain.model.ReceiptScanResult
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanReceiptViewModel @Inject constructor(
    private val receiptService: GeminiReceiptService,
    private val groupRepository: GroupRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ScanUiState())
    val state = _state.asStateFlow()

    fun loadMembers(groupId: String) {
        viewModelScope.launch {
            val members = groupRepository.getGroupMembersv1(groupId)
            _state.update { it.copy(members = members) }
        }
    }

    fun scanImage(bitmap: Bitmap) {
        _state.update { it.copy(isLoading = true, capturedImage = bitmap) }
        viewModelScope.launch {
            try {
                val result = receiptService.scanReceipt(bitmap)
                _state.update { it.copy(isLoading = false, scanResult = result) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun updateItemName(itemId: String, newName: String) {
        val currentResult = _state.value.scanResult ?: return
        val updatedItems = currentResult.items.map {
            if (it.id == itemId) it.copy(name = newName) else it
        }
        _state.update { it.copy(scanResult = currentResult.copy(items = updatedItems)) }
    }

    fun updateItemPrice(itemId: String, newPrice: Double) {
        val currentResult = _state.value.scanResult ?: return
        val updatedItems = currentResult.items.map {
            if (it.id == itemId) it.copy(price = newPrice) else it
        }

        // Auto-recalculate Total based on new item prices
        val newTotal = updatedItems.sumOf { it.price }

        _state.update {
            it.copy(scanResult = currentResult.copy(
                items = updatedItems,
                totalAmount = newTotal
            ))
        }
    }

    fun toggleMemberForItem(itemId: String, userId: String) {
        val currentResult = _state.value.scanResult ?: return
        val updatedItems = currentResult.items.map { item ->
            if (item.id == itemId) {
                val newAssignees = if (item.assignedUserIds.contains(userId)) {
                    item.assignedUserIds - userId
                } else {
                    item.assignedUserIds + userId
                }
                item.copy(assignedUserIds = newAssignees)
            } else item
        }
        _state.update { it.copy(scanResult = currentResult.copy(items = updatedItems)) }
    }

    fun calculateShares(payerId: String): List<ParticipantShare> {
        val items = _state.value.scanResult?.items ?: return emptyList()
        val debts = mutableMapOf<String, Double>()

        items.forEach { item ->
            if (item.assignedUserIds.isNotEmpty()) {
                val splitAmount = item.price / item.assignedUserIds.size
                item.assignedUserIds.forEach { uid ->
                    debts[uid] = (debts[uid] ?: 0.0) + splitAmount
                }
            }
        }

        val shares = debts.map { (uid, amount) ->
            ParticipantShare(uid, amount)
        }.toMutableList()

        val totalOwed = shares.sumOf { it.amountOwed ?: 0.0 }
        shares.add(ParticipantShare(payerId, -totalOwed))

        return shares
    }
}

data class ScanUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val capturedImage: Bitmap? = null,
    val scanResult: ReceiptScanResult? = null,
    val members: List<UserDto> = emptyList()
)