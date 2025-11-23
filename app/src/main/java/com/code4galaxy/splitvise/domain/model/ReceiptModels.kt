package com.code4galaxy.splitvise.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ReceiptItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val price: Double,
    val assignedUserIds: List<String> = emptyList()
) : Parcelable

@Parcelize
data class ReceiptScanResult(
    val items: List<ReceiptItem> = emptyList(),
    val totalAmount: Double? = null,
    val merchantName: String? = null
) : Parcelable