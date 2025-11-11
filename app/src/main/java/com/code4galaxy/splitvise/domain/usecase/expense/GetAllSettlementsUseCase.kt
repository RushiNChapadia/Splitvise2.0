package com.code4galaxy.splitvise.domain.usecase.expense

import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Settlement
import com.code4galaxy.splitvise.domain.repository.SettlementRepository
import javax.inject.Inject

class GetAllSettlementsUseCase @Inject constructor(
    private val repository: SettlementRepository
) {
    suspend operator fun invoke(): ResultWrapper<List<Settlement>> {
        return repository.getAllSettlements()
    }
}
