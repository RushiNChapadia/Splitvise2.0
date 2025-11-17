package com.code4galaxy.splitvise.domain.model
import androidx.compose.ui.graphics.Color
import com.code4galaxy.splitvise.presentation.view.theme.OweRed
import com.code4galaxy.splitvise.presentation.view.theme.OwedGreen

data class Friend(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val imageUrl: String = "",
    val statusText: String = "settled up",
    val amount: Double = 0.00,
    val userId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    var userRef: String = ""
) {
    fun getStatusColor(): Color {
        return when {
            amount > 0 -> OwedGreen
            amount < 0 -> OweRed
            else -> Color.Gray
        }
    }
}

