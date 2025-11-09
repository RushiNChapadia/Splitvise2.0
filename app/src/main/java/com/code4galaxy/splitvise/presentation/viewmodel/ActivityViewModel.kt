package com.code4galaxy.splitvise.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.data.repository.FirestoreActivityRepository
import com.code4galaxy.splitvise.data.repository.FirestoreGroupRepository
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.view.intent.ActivityIntent
import com.code4galaxy.splitvise.presentation.view.state.ActivityState
import com.google.firebase.auth.FirebaseAuth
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

     fun handleIntent(intent: ActivityIntent) {
          when (intent) {
               is ActivityIntent.LoadActivities -> observeActivities(intent.userId)
               is ActivityIntent.AddFriend -> addFriend(intent.userId, intent.friendName)
               is ActivityIntent.AddExpense -> addExpense(intent.userId, intent.expense)
               is ActivityIntent.CreateGroup -> createGroup(intent.userId, intent.groupName, intent.groupId)
               is ActivityIntent.SettleUp -> settleUp(intent.userId, intent.amount, intent.withUser, intent.groupId)
          }
     }

     private fun observeActivities(userId: String) {
          viewModelScope.launch {
               repository.observeUserActivities(userId).collect { result ->
                    when (result) {
                         is ResultWrapper.Loading -> _state.value = _state.value.copy(isLoading = true)
                         is ResultWrapper.Success -> _state.value = _state.value.copy(
                              isLoading = false,
                              activities = result.data,
                              message = null,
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

     private fun addFriend(userId: String, friendName: String) {
          viewModelScope.launch {
               val activity = Activities(
                    type = "FRIEND_ADDED",
                    message = "You added $friendName as a friend",
                    userId = userId,
                    createdAt = System.currentTimeMillis()
               )
               repository.addActivity(userId, activity)
          }
     }

     private fun createGroup(userId: String, groupName: String, groupId: String) {
          viewModelScope.launch {
               val activity = Activities(
                    type = "GROUP_CREATED",
                    message = "You created the group $groupName",
                    userId = userId,
                    groupId = groupId,
                    createdAt = System.currentTimeMillis()
               )
               repository.addActivity(userId, activity)
          }
     }

     private fun settleUp(userId: String, amount: Double, withUser: String, groupId: String) {
          viewModelScope.launch {
               val activity = Activities(
                    type = "SETTLE_UP",
                    message = "You settled ₹$amount with $withUser",
                    userId = userId,
                    groupId = groupId,
                    createdAt = System.currentTimeMillis()
               )
               repository.addActivity(userId, activity)
          }
     }

     private fun addExpense(userId: String, expense: ExpenseDto) {
          viewModelScope.launch {
               val activity = Activities(
                    type = "ADD_EXPENSE",
                    message = "You added '${expense.title}' of ₹${expense.amount}",
                    userId = expense.paidBy ?: userId,
                    groupId = "expense.groupId",
                    createdAt = System.currentTimeMillis()
               )
               repository.addActivity(userId, activity)
          }
     }
}
