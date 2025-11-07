package com.code4galaxy.splitvise.domain.usecase.group

import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import javax.inject.Inject

class GetGroupByIdUseCase @Inject constructor(
    private val repository: GroupRepository
) {
    suspend operator fun invoke(groupId: String): ResultWrapper<GroupDto?> {
        return repository.getGroupById(groupId)
    }
}