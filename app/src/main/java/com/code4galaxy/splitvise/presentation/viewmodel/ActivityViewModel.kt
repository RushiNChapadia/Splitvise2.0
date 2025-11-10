package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.data.repository.FirestoreActivityRepository
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.view.intent.ActivityIntent
import com.code4galaxy.splitvise.presentation.view.state.ActivityState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActivityViewModel @Inject constructor(
     private val repository: FirestoreActivityRepository
) : ViewModel() {

     private val _state = MutableStateFlow(ActivityState())
     val state: StateFlow<ActivityState> = _state

     fun handleIntent(intent: ActivityIntent, currentUserId: String) {
          when (intent) {
               is ActivityIntent.LoadActivities -> observeUserActivities(intent.userId)
               is ActivityIntent.AddExpense -> addExpense(intent.userId, intent.expense)
              is ActivityIntent.AddFriend -> TODO()
              is ActivityIntent.CreateGroup -> TODO()
              is ActivityIntent.SettleUp -> TODO()
          }
     }

     private fun observeUserActivities(userId: String) {
          viewModelScope.launch {
               repository.observeUserActivities(userId).collect { result ->
                    when (result) {
                         is ResultWrapper.Loading -> _state.value = _state.value.copy(isLoading = true)
                         is ResultWrapper.Success -> _state.value = _state.value.copy(
                              isLoading = false,
                              activities = result.data,
                              error = null
                         )
                         is ResultWrapper.Error -> _state.value = _state.value.copy(
                              isLoading = false,
                              error = result.throwable.message
                         )
                    }
               }
          }
     }

     fun observeGroupActivities(groupId: String) {
          viewModelScope.launch {
               repository.observeGroupActivities(groupId).collect { result ->
                    when (result) {
                         is ResultWrapper.Loading -> _state.value = _state.value.copy(isLoading = true)
                         is ResultWrapper.Success -> _state.value = _state.value.copy(
                              isLoading = false,
                              activities = result.data,
                              error = null
                         )
                         is ResultWrapper.Error -> _state.value = _state.value.copy(
                              isLoading = false,
                              error = result.throwable.message
                         )
                    }
               }
          }
     }

     private fun addExpense(userId: String, expense: ExpenseDto) {
          viewModelScope.launch {
               val activity = Activities(
                    type = "ADD_EXPENSE",
                    message = "You added '${expense.title}' of ₹${expense.amount}",
                    userId = expense.paidBy ?: userId,
                    groupId = expense.groupId?:"",
                    createdAt = System.currentTimeMillis()
               )
               repository.addActivity(userId, activity)
          }
     }
}
