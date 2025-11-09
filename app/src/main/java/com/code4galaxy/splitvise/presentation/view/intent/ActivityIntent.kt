package com.code4galaxy.splitvise.presentation.view.intent

import com.code4galaxy.splitvise.data.datamodel.ExpenseDto


sealed class ActivityIntent {
    data class LoadActivities(val userId: String) : ActivityIntent()
    data class AddFriend(val userId: String, val friendName: String) : ActivityIntent()
    data class AddExpense(val userId: String, val expense: ExpenseDto) : ActivityIntent()
    data class CreateGroup(val userId: String, val groupName: String, val groupId: String) : ActivityIntent()
    data class SettleUp(val userId: String, val amount: Double, val withUser: String, val groupId: String) : ActivityIntent()
}

