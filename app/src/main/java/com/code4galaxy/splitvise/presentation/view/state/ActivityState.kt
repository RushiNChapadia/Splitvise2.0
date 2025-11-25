package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.data.datamodel.Activities

data class ActivityState(
    val isLoading: Boolean = false,
    val activities: List<Activities> = emptyList(),
    val allActivities: List<Activities> = emptyList(), // Store original unfiltered list
    val message: String? = null,
    val error: String? = null
)

