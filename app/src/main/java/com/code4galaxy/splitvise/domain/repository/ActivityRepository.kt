package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.data.datamodel.ActivityDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.viewmodel.Activities
import kotlinx.coroutines.flow.Flow

interface ActivityRepository {
    suspend fun observeUserActivities (userId: String): Flow<ResultWrapper<List<Activities>>>
    suspend fun addActivity(userId: String, activity: Activities): ResultWrapper<Unit>
}