package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.domain.ResultWrapper

interface GroupRepository {
    fun addGroup(groupDto: GroupDto): ResultWrapper<Unit>
}