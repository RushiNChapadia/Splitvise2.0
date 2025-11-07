package com.code4galaxy.splitvise.presentation.viewmodel

import com.code4galaxy.splitvise.domain.ResultWrapper


interface ActivityRepository {
    fun addRepository (groupDto: ActivityDto): ResultWrapper<Unit>
}