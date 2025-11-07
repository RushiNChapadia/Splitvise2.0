package com.code4galaxy.splitvise.domain.usecase.group

import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import javax.inject.Inject

class DeleteGroupUseCase @Inject constructor(
    private val repository: GroupRepository
) {
    suspend operator fun invoke(groupId: String): ResultWrapper<Unit> {
        return repository.deleteGroup(groupId)
    }
}