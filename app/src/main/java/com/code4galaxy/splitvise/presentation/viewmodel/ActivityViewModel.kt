package com.code4galaxy.splitvise.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.data.repository.FirestoreActivityRepository
import com.code4galaxy.splitvise.data.repository.FirestoreGroupRepository
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActivityViewModel @Inject constructor(
     private val activityRepository: FirestoreActivityRepository
) : ViewModel() {

     val activitiesState = MutableStateFlow<ResultWrapper<List<Activities>>>(ResultWrapper.Loading)

     fun observeActivities(userId: String) {
          viewModelScope.launch {
               // First add dummy data
//               activityRepository.addDummyActivities(userId)

               // Then observe Firestore
               activityRepository.observeUserActivities(userId).collect { result ->
                    activitiesState.value = result
                    Log.d("observe activities",result.toString())
               }
          }
     }
}
