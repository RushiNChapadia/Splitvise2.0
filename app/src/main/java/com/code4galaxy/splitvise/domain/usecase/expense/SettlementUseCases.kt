package com.code4galaxy.splitvise.domain.usecase.expense


import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.Settlement
import com.code4galaxy.splitvise.domain.repository.SettlementRepository
import javax.inject.Inject

class AddSettlementUseCase @Inject constructor(
    private val repo: SettlementRepository
) {
    suspend operator fun invoke(settlement: Settlement): ResultWrapper<Unit> =
        repo.addSettlement(settlement)
}

class GetAllSettlementsUseCase @Inject constructor(
    private val repo: SettlementRepository
) {
    suspend operator fun invoke(): ResultWrapper<List<Settlement>> =
        repo.getAllSettlements()
}
