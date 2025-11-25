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
            try {
                val members = groupRepository.getGroupMembersv1(groupId)
                _state.update { it.copy(members = members) }
            } catch (e: Exception) {
                _state.update { it.copy(error = "Failed to load group members: ${e.message}") }
            }
        }
    }

    fun scanImage(bitmap: Bitmap) {
        _state.update { it.copy(isLoading = true, capturedImage = bitmap, error = null) }
        viewModelScope.launch {
            try {
                val result = receiptService.scanReceipt(bitmap)
                _state.update { it.copy(isLoading = false, scanResult = result) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        scanResult = null,
                        error = e.message ?: "Failed to scan receipt"
                    )
                }
            }
        }
    }

    fun updateItemName(itemId: String, newName: String) {
        try {
            val currentResult = _state.value.scanResult ?: return
            val updatedItems = currentResult.items.map {
                if (it.id == itemId) it.copy(name = newName) else it
            }
            _state.update { it.copy(scanResult = currentResult.copy(items = updatedItems)) }
        } catch (e: Exception) {
            _state.update { it.copy(error = "Failed to update item name: ${e.message}") }
        }
    }

    fun updateItemPrice(itemId: String, newPrice: Double) {
        try {
            if (newPrice < 0 || newPrice > 99999.99) {
                _state.update { it.copy(error = "Price must be between $0.00 and $99,999.99") }
                return
            }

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
        } catch (e: Exception) {
            _state.update { it.copy(error = "Failed to update item price: ${e.message}") }
        }
    }

    fun toggleMemberForItem(itemId: String, userId: String) {
        try {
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
        } catch (e: Exception) {
            _state.update { it.copy(error = "Failed to update member assignment: ${e.message}") }
        }
    }

    fun calculateShares(payerId: String): List<ParticipantShare> {
        try {
            val items = _state.value.scanResult?.items
            if (items.isNullOrEmpty()) {
                _state.update { it.copy(error = "No items found to calculate shares") }
                return emptyList()
            }

            if (payerId.isBlank()) {
                _state.update { it.copy(error = "Invalid payer ID") }
                return emptyList()
            }

            val debts = mutableMapOf<String, Double>()

            items.forEach { item ->
                if (item.assignedUserIds.isNotEmpty()) {
                    if (item.price < 0) {
                        _state.update { it.copy(error = "Item '${item.name}' has invalid price") }
                        return emptyList()
                    }
                    val splitAmount = item.price / item.assignedUserIds.size
                    item.assignedUserIds.forEach { uid ->
                        debts[uid] = (debts[uid] ?: 0.0) + splitAmount
                    }
                }
            }

            if (debts.isEmpty()) {
                _state.update { it.copy(error = "No members assigned to any items") }
                return emptyList()
            }

            val shares = debts.map { (uid, amount) ->
                ParticipantShare(uid, amount)
            }.toMutableList()

            val totalOwed = shares.sumOf { it.amountOwed ?: 0.0 }
            shares.add(ParticipantShare(payerId, -totalOwed))

            return shares
        } catch (e: Exception) {
            _state.update { it.copy(error = "Failed to calculate shares: ${e.message}") }
            return emptyList()
        }
    }

    fun setError(message: String) {
        _state.update { it.copy(error = message) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}

data class ScanUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val capturedImage: Bitmap? = null,
    val scanResult: ReceiptScanResult? = null,
    val members: List<UserDto> = emptyList()
)