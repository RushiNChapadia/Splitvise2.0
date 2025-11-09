package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.presentation.viewmodel.Activities

data class ActivityState(
    val isLoading: Boolean = false,
    val activities: List<Activities> = emptyList(),
    val message: String? = null,
    val error: String? = null
)

