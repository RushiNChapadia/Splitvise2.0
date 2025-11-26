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
import com.code4galaxy.splitvise.domain.usecase.expense.DeleteExpenseUseCase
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
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val groupRepository: GroupRepository,
    private val getGroupDetailsUseCase: GetGroupDetailsUseCase,
    private val friendRepository: FriendsRepository,
    private val auth: FirebaseAuth
) : ViewModel() {


    enum class ExpenseSplitMethod {
        EQUALLY,
        BY_PERCENTAGE,
        BY_SHARES,
        ITEMIZED
    }

    private val _state = MutableStateFlow(ExpenseUiState())
    val state: StateFlow<ExpenseUiState> = _state.asStateFlow()

    private val _members = MutableStateFlow<List<UserDto>>(emptyList())
    val members: StateFlow<List<UserDto>> = _members.asStateFlow()

    private val _groupName = MutableStateFlow("")
    val groupName: StateFlow<String> = _groupName

    private val _formState = MutableStateFlow(AddExpenseFormState())
    val formState: StateFlow<AddExpenseFormState> = _formState.asStateFlow()

    // Split configuration persisted across Add Expense flow
    private val _splitMethod = MutableStateFlow(ExpenseSplitMethod.EQUALLY)
    val splitMethod: StateFlow<ExpenseSplitMethod> = _splitMethod.asStateFlow()

    private val _percentageMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val percentageMap: StateFlow<Map<String, String>> = _percentageMap.asStateFlow()

    private val _shareMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val shareMap: StateFlow<Map<String, String>> = _shareMap.asStateFlow()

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
                        // old path not used by AddExpenseScreen anymore
                    }
                    is ExpenseIntent.DeleteExpense -> {
                        deleteExpense(intent.groupId, intent.expenseId)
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

    // Optional: set Google Place types captured from a Places result to drive auto-category
    fun onPlaceTypesChange(placeTypes: List<String>) {
        val category = autoCategoryFromPlaceTypes(placeTypes)
        _formState.update { it.copy(placeTypes = placeTypes, category = category) }
    }

    fun setCategory(category: String?) {
        _formState.update { it.copy(category = category) }
    }

    // -------- Editing support --------
    private var editingExpenseId: String? = null
    private var editingGroupId: String? = null

    fun startEditing(groupId: String, expenseId: String) {
        val exp = _state.value.expenses.firstOrNull { it.id == expenseId } ?: return
        editingExpenseId = expenseId
        editingGroupId = groupId
        _formState.update {
            it.copy(
                title = exp.title,
                amount = if (exp.amount == 0.0) "" else "%.2f".format(exp.amount),
                selectedDateMillis = exp.date,
                selectedPaidByUserId = exp.paidBy,
                selectedPeopleIds = exp.splitAmong,
                placeId = exp.placeId,
                placeName = exp.placeName,
                category = exp.category
            )
        }
    }

    fun deleteExpense(groupId: String, expenseId: String) {
        viewModelScope.launch {
            when (val r = deleteExpenseUseCase(groupId, expenseId)) {
                is ResultWrapper.Success -> {
                    // Optimistically update local state so UI reflects deletion immediately
                    _state.update { st ->
                        st.copy(expenses = st.expenses.filterNot { it.id == expenseId })
                    }
                    _events.send(ExpenseUiEvent.ExpenseDeleted)
                }
                is ResultWrapper.Error -> _events.send(
                    ExpenseUiEvent.ShowMessage(r.throwable?.message ?: "Failed to delete")
                )
                else -> Unit
            }
        }
    }

    fun onPlaceSelected(placeId: String, placeName: String, placeTypes: List<String>) {
        val category = autoCategoryFromPlaceTypes(placeTypes)
        _formState.update {
            it.copy(
                placeId = placeId,
                placeName = placeName,
                placeTypes = placeTypes,
                category = category ?: it.category
            )
        }
    }

    fun clearPlace() {
        _formState.update { it.copy(placeId = null, placeName = null, placeTypes = emptyList()) }
    }

    // Map Google Places types to our app categories
    private fun autoCategoryFromPlaceTypes(types: List<String>): String? {
        if (types.isEmpty()) return null
        val lower = types.map { it.lowercase() }
        return when {
            // Food & drinks
            lower.any { it in setOf("restaurant", "cafe", "meal_takeaway", "meal_delivery", "food") } -> "Food"
            lower.any { it in setOf("bar") } -> "Alcohol"
            lower.any { it in setOf("bakery") } -> "Coffee"
            // Entertainment
            lower.any { it in setOf("movie_theater", "cinema", "amusement_park", "bowling_alley") } -> "Entertainment"
            // Fuel
            lower.any { it in setOf("gas_station") } -> "Fuel"
            // Travel / Stay
            lower.any { it in setOf("lodging", "hotel", "motel") } -> "Travel / Stay"
            lower.any { it in setOf("airport") } -> "Travel"
            // Transit / Ride / Parking
            lower.any { it in setOf("taxi_stand") } -> "Ride"
            lower.any { it in setOf("bus_station", "subway_station", "train_station", "transit_station") } -> "Transit"
            lower.any { it in setOf("parking") } -> "Parking"
            // Shopping
            lower.any { it in setOf("shopping_mall", "clothing_store", "department_store", "electronics_store") } -> "Shopping"
            lower.any { it in setOf("hardware_store") } -> "Home"
            lower.any { it in setOf("pet_store") } -> "Pets"
            // Groceries
            lower.any { it in setOf("supermarket", "grocery_or_supermarket") } -> "Groceries"
            // Health
            lower.any { it in setOf("pharmacy", "drugstore") } -> "Health"
            else -> null
        }
    }

    fun setSplitMethod(method: ExpenseSplitMethod) {
        _splitMethod.value = method
    }

    fun updatePercentage(userId: String, value: String) {
        _percentageMap.update { current ->
            val next = current.toMutableMap()
            next[userId] = value
            next
        }
    }

    fun updateShare(userId: String, value: String) {
        _shareMap.update { current ->
            val next = current.toMutableMap()
            next[userId] = value
            next
        }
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

            // Ensure split maps have keys for current members (preserve existing values)
            _percentageMap.update { current ->
                _members.value.associate { member ->
                    member.userId to (current[member.userId] ?: "")
                }
            }
            _shareMap.update { current ->
                _members.value.associate { member ->
                    member.userId to (current[member.userId] ?: "")
                }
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



    fun submitExpense(
        groupId: String,
        splitMethod: ExpenseSplitMethod,
        percentageMap: Map<String, String>,
        shareMap: Map<String, String>
    ) {
        viewModelScope.launch {
            val current = _formState.value
            var hasError = false


            val title = current.title.trim()

            when {
                title.isBlank() -> {
                    hasError = true
                    _formState.update { it.copy(titleError = "Title is required") }
                    _events.send(ExpenseUiEvent.ShowMessage("Please enter a title"))
                }

                title.length > 25 -> {
                    hasError = true
                    _formState.update { it.copy(titleError = "Max 25 characters allowed") }
                    _events.send(ExpenseUiEvent.ShowMessage("Title cannot exceed 25 characters"))
                }

                // NEW: block titles that are just numbers
                title.all { it.isDigit() } -> {
                    hasError = true
                    _formState.update { it.copy(titleError = "Title cannot be only numbers") }
                    _events.send(ExpenseUiEvent.ShowMessage("Title must contain letters"))
                }
                else -> {
                    _formState.update { it.copy(titleError = null) }
                }
            }


            val amountDouble = current.amount.toDoubleOrNull()
            if (amountDouble == null || amountDouble <= 0.0) {
                hasError = true
                _formState.update { it.copy(amountError = "Enter a valid amount") }
                _events.send(ExpenseUiEvent.ShowMessage("Enter a valid amount"))
            } else if (amountDouble > 100_000.0) {          // NEW
                hasError = true
                _formState.update { it.copy(amountError = "Amount cannot exceed 100,000") }
                _events.send(ExpenseUiEvent.ShowMessage("Amount cannot exceed 100,000"))
            } else {
                _formState.update { it.copy(amountError = null) }
            }


            // Require explicit selection of "Paid by" – no silent default to current user
            val paidByUserId: String? =
                current.selectedPaidByUserId?.takeIf { it.isNotBlank() }

            if (paidByUserId.isNullOrBlank()) {
                hasError = true
                _events.send(ExpenseUiEvent.ShowMessage("Please select who paid"))
            }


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

            // for BY_PERCENTAGE, total must be exactly 100%
            if (splitMethod == ExpenseSplitMethod.BY_PERCENTAGE) {
                val totalPercent = selectedIds.sumOf { id ->
                    percentageMap[id]?.toIntOrNull() ?: 0
                }

                if (totalPercent != 100) {
                    hasError = true
                    _events.send(
                        ExpenseUiEvent.ShowMessage(
                            "Percentages must add up to 100% before saving"
                        )
                    )
                }
            }


            if (hasError || amountDouble == null || paidByUserId == null) return@launch

            val amount = amountDouble
            val payer = paidByUserId


            val shares: List<ParticipantShare> = when (splitMethod) {
                ExpenseSplitMethod.BY_PERCENTAGE -> {

                    val selectedIds: List<String> =
                        if (current.selectedPeopleIds.isEmpty()) {
                            members.value.map { it.userId }
                        } else {
                            current.selectedPeopleIds
                        }

                    val invalidUser = selectedIds.firstOrNull { id ->
                        val v = percentageMap[id]?.toIntOrNull()
                        v != null && v > 100
                    }

                    if (invalidUser != null) {
                        _events.send(
                            ExpenseUiEvent.ShowMessage(
                                "Percentage for each person cannot exceed 100%"
                            )
                        )
                    }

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

                ExpenseSplitMethod.ITEMIZED -> _formState.value.customShares ?: emptyList()
            }


            val expense = Expense(
                id = "",
                title = current.title.trim(),
                amount = amount,
                paidBy = payer,
                splitAmong = selectedIds,
                groupId = groupId,
                date = current.selectedDateMillis,
                category = current.category ?: autoCategoryFromPlaceTypes(current.placeTypes),
                placeId = current.placeId,
                placeName = current.placeName,
                shares = shares
            )

            // If we are editing, delete the old one first (simple approach)
            val existingId = editingExpenseId
            val existingGroup = editingGroupId
            if (!existingId.isNullOrBlank() && !existingGroup.isNullOrBlank()) {
                deleteExpenseUseCase(existingGroup, existingId)
                editingExpenseId = null
                editingGroupId = null
            }

            when (val result = addExpenseUseCase(groupId, expense)) {
                is ResultWrapper.Success -> {
                    _events.send(ExpenseUiEvent.ExpenseAdded)
                    _formState.value = AddExpenseFormState() // reset form
                }

                is ResultWrapper.Error -> {
                    _events.send(
                        ExpenseUiEvent.ShowMessage(
                            result.throwable.message ?: "Failed to add expense"
                        )
                    )
                }

                else -> Unit
            }
        }
    }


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

    // Split by percentage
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

                shares.add(ParticipantShare(id, 0.0))
            } else {
                sumOthers += roundedShare
                shares.add(ParticipantShare(id, roundedShare))
            }
        }


        val payerIndex = shares.indexOfFirst { it.userId == paidByUserId }
        if (payerIndex >= 0) {
            shares[payerIndex] = shares[payerIndex].copy(amountOwed = -sumOthers)
        }

        return shares
    }


    private fun buildSharesByRatios(
        amount: Double,
        participantIds: List<String>,
        shareMap: Map<String, String>,
        paidByUserId: String
    ): Pair<List<ParticipantShare>, Boolean> {


        val sharesPerUser: Map<String, Int> = participantIds.associateWith { id ->
            shareMap[id]?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        }


        val totalShares = sharesPerUser.values.sum()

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

        // 3) Raw positive share that each participant *should pay*
        val rawShares: Map<String, Double> = participantIds.associateWith { id ->
            val s = sharesPerUser[id] ?: 0
            if (s == 0) 0.0 else amount * s / totalShares
        }

        // 4) Payer’s own share (what they should pay themselves)
        val payerRaw = rawShares[paidByUserId] ?: 0.0

        // 5) Net representation:
        //    - Others:  +raw (they owe this much)
        //    - Payer: -(amount - payerRaw)  (they are owed this much)
        val payerNet = -(amount - payerRaw)

        val list = participantIds.map { id ->
            val raw = rawShares[id] ?: 0.0
            val net = if (id == paidByUserId) payerNet else raw
            ParticipantShare(
                userId = id,
                amountOwed = net   // positive = owes, negative = is owed
            )
        }

        return list to true
    }

    fun applyScannedData(title: String, amount: Double, shares: List<ParticipantShare>) {
        _formState.update {
            it.copy(
                title = title,
                amount = amount.toString(),
                amountError = null,
                customShares = shares,
                selectedPeopleIds = shares.map { share -> share.userId }
            )
        }
        _splitMethod.value = ExpenseSplitMethod.ITEMIZED
    }
}


