package com.code4galaxy.splitvise.presentation.viewmodel

import android.util.TimeUtils
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.data.repository.FirestoreGroupRepository
import com.google.firebase.firestore.auth.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupDetailsViewModel @Inject constructor(
    private val groupRepository: FirestoreGroupRepository
) : ViewModel() {

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses

    private fun loadExpenses() {
        /*viewModelScope.launch {
            repository.getExpenses().collect { list ->
                _expenses.value = list
            }
        }*/
    }

    private fun addGroup() {
        viewModelScope.launch {
            groupRepository.addGroup(
                GroupDto(
                    groupId = "1",
                    groupName = "Test",
                    createdBy = "Sid",
                    createdAt = System.currentTimeMillis(),
                    members = listOf(
                        UserDto(
                            userId = "1",
                            name = "Sid",
                            email = "si@exampl.com",
                            phone = "123456",
                            profileImage = "",
                            totalOwe = 100.0,
                            totalOwed = 50.0,
                            emptyList()
                        ),
                        UserDto(
                            userId = "2",
                            name = "Sid2",
                            email = "si2@exampl.com",
                            phone = "12322456",
                            profileImage = "",
                            totalOwe = 100.0,
                            totalOwed = 50.0,
                            emptyList()
                        ),
                    ),
                    totalBalance = 100.0,
                    groupImage = ""
                )
            )
        }

    }
}


