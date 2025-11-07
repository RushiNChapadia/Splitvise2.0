package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.usecase.AddExpenseUseCase
import com.code4galaxy.splitvise.domain.usecase.GetExpensesFlowUseCase
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiEvent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class ExpenseViewModel @Inject constructor(
    private val getExpensesFlowUseCase: GetExpensesFlowUseCase,
    private val addExpenseUseCase: AddExpenseUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ExpenseUiState())
    val state: StateFlow<ExpenseUiState> = _state.asStateFlow()

    // UI events channel for one-shot events
    private val _events = Channel<ExpenseUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val intents = Channel<ExpenseIntent>(Channel.UNLIMITED)

    init {
        processIntents()
    }

    fun submitIntent(intent: ExpenseIntent) = intents.trySend(intent)

    private fun processIntents() {
        viewModelScope.launch {
            for (intent in intents) {
                when (intent) {
                    is ExpenseIntent.LoadExpenses -> {
                        handleLoadExpenses(intent.groupId)
                    }

                    is ExpenseIntent.AddExpense -> {
                        handleAddExpense(intent.groupId, intent.expense)
                    }

                    is ExpenseIntent.DeleteExpense -> {
                        // implement if you have delete use-case
                    }
                }
            }
        }
    }

    private fun handleLoadExpenses(groupId: String) {
        viewModelScope.launch {
            getExpensesFlowUseCase(groupId)
                .onStart {
                    _state.update { it.copy(isLoading = true, error = null) }
                }
                .collect { result ->
                    when (result) {
                        is ResultWrapper.Loading -> {
                            _state.update { it.copy(isLoading = true) }
                        }

                        is ResultWrapper.Success -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    expenses = result.data,
                                    error = null
                                )
                            }
                        }

                        is ResultWrapper.Error -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = result.throwable.message ?: "Unknown"
                                )
                            }
                        }
                    }
                }
        }
    }

    private fun handleAddExpense(groupId: String, expense: Expense) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val res = addExpenseUseCase(groupId, expense)) {
                is ResultWrapper.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(ExpenseUiEvent.ExpenseAdded)
                    _events.send(ExpenseUiEvent.ShowMessage("Expense added"))
                }

                is ResultWrapper.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = res.throwable.message ?: "Error adding"
                        )
                    }
                    _events.send(ExpenseUiEvent.ShowMessage(res.throwable.message ?: "Error"))
                }

                else -> {
                    _state.update { it.copy(isLoading = false) }
                }
            }
        }
    }
}