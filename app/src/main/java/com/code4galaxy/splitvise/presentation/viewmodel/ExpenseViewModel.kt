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
import com.code4galaxy.splitvise.domain.usecase.groupdetails.GetGroupDetailsUseCase
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.state.AddExpenseFormState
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
    private val getGroupDetailsUseCase: GetGroupDetailsUseCase,
    private val friendRepository: FriendsRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    // List screen state
    private val _state = MutableStateFlow(ExpenseUiState())
    val state: StateFlow<ExpenseUiState> = _state.asStateFlow()

    // Members for AddExpense screen
    private val _members = MutableStateFlow<List<UserDto>>(emptyList())
    val members: StateFlow<List<UserDto>> = _members.asStateFlow()

    private val _groupName = MutableStateFlow("")
    val groupName: StateFlow<String> = _groupName

    // Add Expense form state
    private val _formState = MutableStateFlow(AddExpenseFormState())
    val formState: StateFlow<AddExpenseFormState> = _formState.asStateFlow()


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
                    is ExpenseIntent.LoadExpenses -> handleLoadExpenses(intent.groupId)


                    // Validation & input building are done via formState + submitExpense().
                    is ExpenseIntent.AddExpense -> {
                        // no-op here; AddExpenseScreen calls submitExpense(groupId) directly
                    }

                    is ExpenseIntent.DeleteExpense -> {
                        // implement if you add delete support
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


    fun submitExpense(groupId: String) {
        viewModelScope.launch {
            val currentUserId = auth.currentUser?.uid
            if (currentUserId == null) {
                _events.send(ExpenseUiEvent.ShowMessage("User not logged in"))
                return@launch
            }

            val form = _formState.value

            // validation
            if (form.title.isBlank()) {
                _formState.update { it.copy(titleError = "Please enter a title") }
                _events.send(ExpenseUiEvent.ShowMessage("Please enter a title"))
                return@launch
            }

            val totalAmount = form.amount.toDoubleOrNull()
            if (totalAmount == null || totalAmount <= 0) {
                _formState.update { it.copy(amountError = "Enter a valid amount") }
                _events.send(ExpenseUiEvent.ShowMessage("Enter a valid amount"))
                return@launch
            }

            if (form.selectedPeopleIds.isEmpty()) {
                _events.send(ExpenseUiEvent.ShowMessage("Please select at least one member"))
                return@launch
            }

            val paidBy = form.selectedPaidByUserId
            if (paidBy.isNullOrBlank()) {
                _events.send(ExpenseUiEvent.ShowMessage("Select who paid"))
                return@launch
            }

            // You cannot create an expense only for yourself
            if (form.selectedPeopleIds.size == 1 &&
                form.selectedPeopleIds.contains(currentUserId) &&
                paidBy == currentUserId
            ) {
                _events.send(
                    ExpenseUiEvent.ShowMessage(
                        "You cannot create an expense only for yourself"
                    )
                )
                return@launch
            }

            // --- Build shares + Expense ---
            try {
                val splitAmount = totalAmount / form.selectedPeopleIds.size

                val shares = form.selectedPeopleIds.map { userId ->
                    ParticipantShare(
                        userId = userId,
                        amountOwed = splitAmount,
                        status = if (userId == paidBy) "SETTLED" else "PENDING"
                    )
                }

                val expense = Expense(
                    title = form.title.trim(),
                    amount = totalAmount,
                    paidBy = paidBy,
                    splitAmong = form.selectedPeopleIds,
                    groupId = groupId,
                    shares = shares,
                    date = form.selectedDateMillis
                )

                _state.update { it.copy(isLoading = true, error = null) }

                when (val res = addExpenseUseCase(groupId, expense)) {
                    is ResultWrapper.Success -> {
                        _state.update { it.copy(isLoading = false) }
                        _events.send(ExpenseUiEvent.ExpenseAdded)
                        _events.send(ExpenseUiEvent.ShowMessage("Expense added successfully"))
                        // Reset form if you want
                        _formState.value = AddExpenseFormState()
                    }

                    is ResultWrapper.Error -> {
                        _state.update { it.copy(isLoading = false, error = res.throwable.message) }
                        _events.send(
                            ExpenseUiEvent.ShowMessage(
                                "Error: ${res.throwable.message}"
                            )
                        )
                    }

                    else -> Unit
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
                _events.send(ExpenseUiEvent.ShowMessage("Invalid input"))
            }
        }
    }

    // MEMBERS LOADING

    fun loadMembers(groupId: String?) {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch

            val membersList: List<UserDto> = if (!groupId.isNullOrEmpty()) {
                // From group
                groupRepository.getGroupMembersv1(groupId)
            } else {
                // From friends (fallback)
                when (val result = friendRepository.getFriends(userId)) {
                    is ResultWrapper.Success -> result.data.map {
                        UserDto(userId = it.userId, name = it.name, email = it.email)
                    }
                    else -> emptyList()
                }
            }

            // Make sure "You" label appears for current user if present
            val adjusted = membersList.map { user ->
                if (user.userId == userId) user.copy(name = "You") else user
            }

            _members.value = adjusted


            _formState.update {
                it.copy(
                    selectedPaidByUserId = userId,
                    selectedPeopleIds = if (adjusted.isNotEmpty()) listOf(userId) else emptyList()
                )
            }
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



    fun groupExpensesByMonth(): Map<String, List<Expense>> {
        return getGroupDetailsUseCase.groupExpensesByMonth(_state.value.expenses)
    }

    // Form field updaters

    fun onTitleChange(newTitle: String) {
        _formState.update { it.copy(title = newTitle, titleError = null) }
    }

    fun onAmountChange(newAmount: String) {
        _formState.update { it.copy(amount = newAmount, amountError = null) }
    }

    fun onDateChange(newMillis: Long) {
        _formState.update { it.copy(selectedDateMillis = newMillis) }
    }

    fun onPaidByChange(userId: String) {
        _formState.update { it.copy(selectedPaidByUserId = userId) }
    }

    fun onTogglePerson(userId: String) {
        _formState.update { state ->
            val current = state.selectedPeopleIds.toMutableList()
            if (current.contains(userId)) current.remove(userId) else current.add(userId)
            state.copy(selectedPeopleIds = current)
        }
    }

    fun selectAllPeople(userIds: List<String>) {
        _formState.update { it.copy(selectedPeopleIds = userIds) }
    }
}
