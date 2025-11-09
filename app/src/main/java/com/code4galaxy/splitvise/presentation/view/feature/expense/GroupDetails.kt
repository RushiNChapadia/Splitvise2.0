package com.code4galaxy.splitvise.ui.theme.screens.ExpenseScreens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.lazy.items
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.presentation.view.feature.expense.ExpenseCard
import com.code4galaxy.splitvise.presentation.view.theme.Teal


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(groupId: String = "Group Name", onAddExpense: () -> Unit,onBack: () -> Unit

) {val dummyExpenses = listOf(
    Expense(
        expenseId = "1",
        title = "Dinner",
        amount = 60.0,
        paidBy = "You",
        splitAmong = listOf("You", "Alex", "Sarah"),
        notes = "Dinner at BBQ",
        groupId = "GoaTrip"
    ),
    Expense(
        expenseId = "2",
        title = "Cab Ride",
        amount = 30.0,
        paidBy = "Alex",
        splitAmong = listOf("You", "Alex"),
        notes = "Airport pickup",
        groupId = "GoaTrip"
    )
)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupId, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Teal
                ),
                actions = {
                    IconButton(onClick = {  }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {  onAddExpense() },
                containerColor = Teal
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(dummyExpenses) { expense ->
                ExpenseCard(expense)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun GroupDetailsPreview() {
    GroupDetailsScreen(groupId = "Goa Trip", {}, {})
}