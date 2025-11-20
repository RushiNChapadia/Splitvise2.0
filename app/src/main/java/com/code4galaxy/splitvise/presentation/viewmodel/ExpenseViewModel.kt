package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Expense
import com.code4galaxy.splitvise.domain.model.ParticipantShare
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import com.code4galaxy.splitvise.domain.usecase.expense.AddExpenseUseCase
import com.code4galaxy.splitvise.domain.usecase.expense.GetExpensesFlowUseCase
import com.code4galaxy.splitvise.domain.usecase.groupdetails.GetGroupDetailsUseCase
import com.code4galaxy.splitvise.presentation.view.feature.expense.SplitMethod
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

//    companion object {
//        const val SPLIT_EQUALLY = "EQUALLY"
//        const val SPLIT_PERCENTAGE = "PERCENTAGE"
//        const val SPLIT_SHARES = "SHARES"
//    }

    enum class ExpenseSplitMethod {
        EQUALLY,
        BY_PERCENTAGE,
        BY_SHARES
    }

    private val _state = MutableStateFlow(ExpenseUiState())
    val state: StateFlow<ExpenseUiState> = _state.asStateFlow()

    private val _members = MutableStateFlow<List<UserDto>>(emptyList())
    val members: StateFlow<List<UserDto>> = _members.asStateFlow()

    private val _groupName = MutableStateFlow("")
    val groupName: StateFlow<String> = _groupName

    private val _formState = MutableStateFlow(AddExpenseFormState())
    val formState: StateFlow<AddExpenseFormState> = _formState.asStateFlow()

    private val _events = Channel<ExpenseUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val intents = Channel<ExpenseIntent>(Channel.UNLIMITED)

    init {
        processIntents()
    }

    fun submitIntent(intent: ExpenseIntent) = intents.trySend(intent)

    // ---------------- INTENT HANDLING (only load used now) ----------------

    private fun processIntents() {
        viewModelScope.launch {
            for (intent in intents) {
                when (intent) {
                    is ExpenseIntent.LoadExpenses -> {
                        handleLoadExpenses(intent.groupId)
                    }
                    is ExpenseIntent.AddExpense -> {
                        // old path not used by AddExpenseScreen anymore
                    }
                    is ExpenseIntent.DeleteExpense -> {
                        // implement if you add delete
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

    // ---------------- FORM MUTATIONS ----------------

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

    fun selectAllPeople(ids: List<String>) {
        _formState.update { it.copy(selectedPeopleIds = ids) }
    }

    // ---------------- LOAD MEMBERS / GROUP NAME ----------------

    fun loadMembers(groupId: String?) {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch

            val membersList: List<UserDto> = if (!groupId.isNullOrEmpty()) {
                groupRepository.getGroupMembersv1(groupId)
            } else {
                when (val result = friendRepository.getFriends(userId)) {
                    is ResultWrapper.Success -> result.data.map {
                        UserDto(userId = it.userId, name = it.name, email = it.email)
                    }
                    else -> emptyList()
                }
            }

            _members.value = membersList.map { user ->
                if (user.userId == userId) user.copy(name = "You") else user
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

    // Helper for UI: groups expenses by month using domain use case
    fun groupExpensesByMonth(): Map<String, List<Expense>> {
        return getGroupDetailsUseCase.groupExpensesByMonth(_state.value.expenses)
    }

    // ---------------- SUBMIT EXPENSE WITH SPLIT LOGIC ----------------

    /**
     * splitMode      = one of SPLIT_EQUALLY / SPLIT_PERCENTAGE / SPLIT_SHARES
     * percentageMap  = userId -> "50" (used only when splitMode = PERCENTAGE)
     * shareMap       = userId -> "2"  (used only when splitMode = SHARES)
     */


// ^ make sure this import is present

// ...
// Put this near the top of ExpenseViewModel.kt


    // ----------------------------------------------------------------------
// REPLACE your old submitExpense(...) with this one
// ----------------------------------------------------------------------
    fun submitExpense(
        groupId: String,
        splitMethod: ExpenseSplitMethod,
        percentageMap: Map<String, String>,
        shareMap: Map<String, String>
    ) {
        viewModelScope.launch {
            val current = _formState.value
            var hasError = false

            // ---- amount ----
            val amountDouble = current.amount.toDoubleOrNull()
            if (amountDouble == null || amountDouble <= 0.0) {
                hasError = true
                _formState.update { it.copy(amountError = "Enter a valid amount") }
                _events.send(ExpenseUiEvent.ShowMessage("Enter a valid amount"))
            } else {
                _formState.update { it.copy(amountError = null) }
            }

            // ---- paidBy (MANDATORY) ----
            val paidByUserId: String? =
                current.selectedPaidByUserId?.takeIf { it.isNotBlank() }
                    ?: auth.currentUser?.uid

            if (paidByUserId.isNullOrBlank()) {
                hasError = true
                _events.send(ExpenseUiEvent.ShowMessage("Please select who paid"))
            }

            // ---- participants ----
            val selectedIds: List<String> =
                if (current.selectedPeopleIds.isEmpty()) {
                    // default: all members
                    members.value.map { it.userId }
                } else {
                    current.selectedPeopleIds
                }

            if (selectedIds.isEmpty()) {
                hasError = true
                _events.send(ExpenseUiEvent.ShowMessage("Select at least one participant"))
            }

            // stop if something is wrong
            if (hasError || amountDouble == null || paidByUserId == null) return@launch

            val amount = amountDouble
            val payer = paidByUserId

            // ---- build shares based on splitMethod ----
            val shares: List<ParticipantShare> = when (splitMethod) {
                ExpenseSplitMethod.BY_PERCENTAGE -> {
                    buildSharesByPercentage(
                        amount = amount,
                        participantIds = selectedIds,
                        percentageMap = percentageMap,
                        paidByUserId = payer
                    )
                }

                ExpenseSplitMethod.BY_SHARES -> {
                    val (list, ok) = buildSharesByRatios(
                        amount = amount,
                        participantIds = selectedIds,
                        shareMap = shareMap,
                        paidByUserId = payer
                    )
                    if (!ok) return@launch
                    list
                }


                ExpenseSplitMethod.EQUALLY -> {
                    buildSharesEqually(
                        amount = amount,
                        participantIds = selectedIds,
                        paidByUserId = payer
                    )
                }
            }

            // ---- create Expense and send to use case ----
            val expense = Expense(
                id = "",
                title = current.title.trim(),
                amount = amount,
                paidBy = payer,
                splitAmong = selectedIds,
                groupId = groupId,
                date = current.selectedDateMillis,
                shares = shares
            )

            when (val result = addExpenseUseCase(groupId, expense)) {
                is ResultWrapper.Success -> {
                    _events.send(ExpenseUiEvent.ExpenseAdded)
                    _formState.value = AddExpenseFormState() // reset form
                }

                is ResultWrapper.Error -> {
                    _events.send(
                        ExpenseUiEvent.ShowMessage(
                            result.throwable?.message ?: "Failed to add expense"
                        )
                    )
                }

                else -> Unit
            }
        }
    }


    // ---------------- SHARE HELPERS ----------------

    // Round to 2 decimals (for money)
    private fun Double.round2(): Double =
        kotlin.math.round(this * 100.0) / 100.0

    // ---------- Split EQUALLY ----------
    // Split equally between all selected participants
    private fun buildSharesEqually(
        amount: Double,
        participantIds: List<String>,
        paidByUserId: String
    ): List<ParticipantShare> {
        if (participantIds.isEmpty()) return emptyList()

        val perHeadRaw = amount / participantIds.size
        val perHead = (perHeadRaw * 100).toInt() / 100.0 // round to 2 decimals

        // Others owe +perHead, payer effectively "covers" everyone else
        val totalOthers = perHead * (participantIds.size - 1)

        return participantIds.map { id ->
            val owed = if (id == paidByUserId) {
                // amount the group owes the payer (negative)
                -totalOthers
            } else {
                perHead
            }
            ParticipantShare(
                userId = id,
                amountOwed = owed
            )
        }
    }

    // Split by percentage; percentageMap has entries like "uid" -> "25"
    private fun buildSharesByPercentage(
        amount: Double,
        participantIds: List<String>,
        percentageMap: Map<String, String>,
        paidByUserId: String
    ): List<ParticipantShare> {
        if (participantIds.isEmpty()) return emptyList()

        val percents = participantIds.associateWith { id ->
            percentageMap[id]?.toDoubleOrNull() ?: 0.0
        }

        val totalPercent = percents.values.sum().coerceAtLeast(1.0)
        val shares = mutableListOf<ParticipantShare>()
        var sumOthers = 0.0

        participantIds.forEach { id ->
            val p = percents[id] ?: 0.0
            val rawShare = amount * (p / totalPercent)
            val roundedShare = (rawShare * 100).toInt() / 100.0

            if (id == paidByUserId) {
                // payer gets negative of what everyone else owes
                // (we'll fill this after loop)
                shares.add(ParticipantShare(id, 0.0))
            } else {
                sumOthers += roundedShare
                shares.add(ParticipantShare(id, roundedShare))
            }
        }

        // Fix payer row to keep sum == 0
        val payerIndex = shares.indexOfFirst { it.userId == paidByUserId }
        if (payerIndex >= 0) {
            shares[payerIndex] = shares[payerIndex].copy(amountOwed = -sumOthers)
        }

        return shares
    }

    // Split by integer shares / ratios; shareMap has "uid" -> "2", "1" etc.
    // Split by integer shares / ratios; shareMap has "uid" -> "2", "1" etc.
    private fun buildSharesByRatios(
        amount: Double,
        participantIds: List<String>,
        shareMap: Map<String, String>,
        paidByUserId: String
    ): Pair<List<ParticipantShare>, Boolean> {

        // 1) Build a clean "shares" map.
        //    Default = 1 share if the field is empty or invalid.
        val intShares: Map<String, Int> = participantIds.associateWith { id ->
            val raw = shareMap[id]?.toIntOrNull()
            if (raw == null || raw <= 0) 1 else raw
        }

        val totalShares = intShares.values.sum()

        if (totalShares <= 0) {
            viewModelScope.launch {
                _events.send(
                    ExpenseUiEvent.ShowMessage(
                        "Enter at least 1 share for someone"
                    )
                )
            }
            return emptyList<ParticipantShare>() to false
        }

        // 2) Raw positive share for each user (their portion of the bill)
        val rawShares: Map<String, Double> = intShares.mapValues { (_, shares) ->
            (amount * shares / totalShares).round2()
        }

        // 3) Payer's own share (what they should pay themselves)
        val payerRaw = rawShares[paidByUserId] ?: 0.0

        // 4) Net representation so that sum of all shares == 0
        //    - others:  +raw     (they owe this much)
        //    - payer: -(amount - payerRaw)  (they are owed this much)
        val othersTotal = rawShares
            .filterKeys { it != paidByUserId }
            .values
            .sum()
            .round2()

        val payerNet = -othersTotal

        val list = participantIds.map { id ->
            val raw = rawShares[id] ?: 0.0
            val net = if (id == paidByUserId) payerNet else raw
            ParticipantShare(
                userId = id,
                amountOwed = net   // +ve = they owe, -ve = they are owed
            )
        }

        return list to true
    }
}


