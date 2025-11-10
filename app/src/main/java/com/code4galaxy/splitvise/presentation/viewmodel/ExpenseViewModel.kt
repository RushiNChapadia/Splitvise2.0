package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ParticipantShare
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import com.code4galaxy.splitvise.domain.usecase.expense.AddExpenseUseCase
import com.code4galaxy.splitvise.domain.usecase.expense.GetExpensesFlowUseCase
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiEvent
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiState
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val getExpensesFlowUseCase: GetExpensesFlowUseCase,
    private val addExpenseUseCase: AddExpenseUseCase,
    private val groupRepository: GroupRepository,
    private val friendRepository: FriendsRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _state = MutableStateFlow(ExpenseUiState())
    val state: StateFlow<ExpenseUiState> = _state.asStateFlow()
    private val _members = MutableStateFlow<List<UserDto>>(emptyList())
    val members: StateFlow<List<UserDto>> = _members.asStateFlow()
    private val _groupName = MutableStateFlow("")
    val groupName: StateFlow<String> = _groupName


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
                        handleAddExpense(intent.expenseInput)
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
    private fun handleAddExpense(input: ExpenseInputUiModel) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                // Split the amount equally among all selected participants
                val splitAmount = input.amount / input.selectedPeople.size

                val shares = input.selectedPeople.map {
                    ParticipantShare(
                        userId = it,
                        amountOwed = splitAmount,
                        status = if (it == input.paidBy) "SETTLED" else "PENDING"
                    )
                }

                val expense = Expense(
                    title = input.title,
                    amount = input.amount,
                    paidBy = input.paidBy,
                    splitAmong = input.selectedPeople,
                    groupId = input.groupId,
                    shares = shares,
                    date =input.date
                )

                when (val res = addExpenseUseCase(input.groupId, expense)) {
                    is ResultWrapper.Success -> {
                        _state.update { it.copy(isLoading = false) }
                        _events.send(ExpenseUiEvent.ExpenseAdded)
                        _events.send(ExpenseUiEvent.ShowMessage("Expense added successfully"))
                    }

                    is ResultWrapper.Error -> {
                        _state.update { it.copy(isLoading = false, error = res.throwable.message) }
                        _events.send(ExpenseUiEvent.ShowMessage("Error: ${res.throwable.message}"))
                    }

                    else -> {}
                }

            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
                _events.send(ExpenseUiEvent.ShowMessage("Invalid input"))
            }
        }
    }

    fun loadMembers(groupId: String?) {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch

            val membersList = if (!groupId.isNullOrEmpty()) {

                groupRepository.getGroupMembers(groupId)
            } else {

                when (val result = friendRepository.getFriends(userId)) {
                    is ResultWrapper.Success -> {
                        result.data.map { friend ->
                            UserDto(
                                userId = friend.userId,
                                name = friend.name,
                                email = friend.email
                            )
                        }
                    }
                    else -> emptyList()
                }
            }

            _members.value = membersList
        }
    }

    fun loadGroupName(groupId: String) {
        viewModelScope.launch {
            val result = groupRepository.getGroupById(groupId)
            if (result is ResultWrapper.Success && result.data != null) {
                _groupName.value = result.data.groupName
            } else {
                _groupName.value = "Group"
            }
        }
    }


}