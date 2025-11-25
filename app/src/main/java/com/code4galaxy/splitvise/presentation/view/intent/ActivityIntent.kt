package com.code4galaxy.splitvise.presentation.view.intent

import com.code4galaxy.splitvise.data.datamodel.ExpenseDto


sealed class ActivityIntent {
    data class LoadActivities(val userId: String) : ActivityIntent()
    data class FilterByType(val type: String): ActivityIntent()
    object ClearFilter: ActivityIntent()
}

