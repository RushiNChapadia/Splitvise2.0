package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.domain.model.ParticipantShare

data class AddExpenseFormState(
    val title: String = "",
    val amount: String = "",
    val selectedDateMillis: Long = System.currentTimeMillis(),
    val selectedPaidByUserId: String? = null,
    val selectedPeopleIds: List<String> = emptyList(),

    val isSaving: Boolean = false,

    val titleError: String? = null,
    val amountError: String? = null,
    val generalError: String? = null,
    val customShares: List<ParticipantShare>? = null
)

