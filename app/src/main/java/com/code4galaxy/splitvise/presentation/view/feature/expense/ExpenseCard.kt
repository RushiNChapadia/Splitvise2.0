package com.code4galaxy.splitvise.ui.theme.screens.ExpenseScreens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.code4galaxy.splitvise.data.datamodel.Expense
import com.code4galaxy.splitvise.data.datamodel.ExpenseCategory
import com.code4galaxy.splitvise.presentation.view.theme.Blue
import com.code4galaxy.splitvise.presentation.view.theme.Green
import com.code4galaxy.splitvise.presentation.view.theme.Orange
import com.code4galaxy.splitvise.presentation.view.theme.Purple40


@Composable
fun ExpenseCard(expense: Expense) {
    val (icon, iconColor) = when (expense.category) {
        ExpenseCategory.FLIGHT -> Icons.Default.Flight to Blue
        ExpenseCategory.FOOD -> Icons.Default.Restaurant to Orange
        ExpenseCategory.SHOPPING -> Icons.Default.ShoppingCart to Green
        ExpenseCategory.MOVIE -> Icons.Default.Movie to Purple40
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = expense.title, tint = Color.White)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(Modifier.weight(1f)) {
                Text(expense.title, fontWeight = FontWeight.Bold)
                Text(expense.description, color = Color.Gray)
                Text("Paid by ${expense.paidBy}", color = Color.Gray)
            }

            Text(
                text = "$${String.format("%.2f", expense.amount)}",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
