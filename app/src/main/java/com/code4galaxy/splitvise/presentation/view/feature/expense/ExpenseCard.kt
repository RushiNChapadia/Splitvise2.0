package com.code4galaxy.splitvise.presentation.view.feature.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Group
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
import com.code4galaxy.splitvise.domain.Expense
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExpenseCard(expense: Expense) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(expense.date))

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
            // Circular Icon Box
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFF00E676), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = expense.title,
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Expense Details
            Column(Modifier.weight(1f)) {
                Text(expense.title, fontWeight = FontWeight.Bold)
                if (expense.notes.isNotBlank()) {
                    Text(expense.notes, color = Color.Gray)
                }
                Text("Paid by ${expense.paidBy}", color = Color.Gray)
                Text("Split among ${expense.splitAmong.size} people", color = Color.Gray)
                Text(formattedDate, color = Color.Gray, fontWeight = FontWeight.Light)
            }

            // Amount on right side
            Text(
                text = "$${String.format("%.2f", expense.amount)}",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        }
    }
}
