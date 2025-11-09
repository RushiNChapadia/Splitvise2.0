package com.code4galaxy.splitvise.ui.theme.screens.ExpenseScreens

import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight

import com.code4galaxy.splitvise.data.datamodel.dummyExpenses
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.presentation.view.feature.expense.ExpenseCard
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.theme.Teal
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(
    groupId: String = "Group Name",
    onAddExpense: () -> Unit,
    onBack: () -> Unit,
    viewModel: ExpenseViewModel = hiltViewModel()
) {

    // import androidx.compose.runtime.getValue

    val state by viewModel.state.collectAsState()
    val groupName by viewModel.groupName.collectAsState()

    // Load expenses for the given group
    LaunchedEffect(groupId) {
        viewModel.loadGroupName(groupId)
        viewModel.submitIntent(ExpenseIntent.LoadExpenses(groupId))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupName, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Teal),
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddExpense() },
                containerColor = Teal
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense", tint = Color.White)
            }
        }
    ) { padding ->

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Teal)
                }
            }

            state.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Error: ${state.error}",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            state.expenses.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No expenses yet. Add one!",
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    items(state.expenses) { expense ->
                        ExpenseCard(expense)
                    }
                }
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun GroupDetailsPreview() {
    GroupDetailsScreen(groupId = "Goa Trip", {}, {})
}