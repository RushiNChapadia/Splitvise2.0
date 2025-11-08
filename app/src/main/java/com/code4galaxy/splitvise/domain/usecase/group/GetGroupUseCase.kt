package com.code4galaxy.splitvise.domain.usecase.group

import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import javax.inject.Inject

class GetGroupsUseCase @Inject constructor(
    private val repository: GroupRepository
) {
    suspend operator fun invoke(userId: String): ResultWrapper<List<GroupDto>> {
        return repository.getGroup(userId)
    }
}