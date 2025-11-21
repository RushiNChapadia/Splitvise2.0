package com.code4galaxy.splitvise.domain.usecase.groupdetails


import com.code4galaxy.splitvise.domain.model.Expense
import com.code4galaxy.splitvise.presentation.viewmodel.MemberBalanceUiModel
import java.text.SimpleDateFormat
import java.util.*

class GetGroupDetailsUseCase {

    fun groupExpensesByMonth(expenses: List<Expense>): Map<String, List<Expense>> {
        val grouped = linkedMapOf<String, MutableList<Expense>>()
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        expenses.forEach {
            val month = sdf.format(Date(it.date))
            grouped.getOrPut(month) { mutableListOf() }.add(it)
        }
        return grouped
    }


}
