package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.Settlement

interface SettlementRepository {
    suspend fun addSettlement(settlement: Settlement): ResultWrapper<Unit>
    suspend fun getAllSettlements(): ResultWrapper<List<Settlement>>
}
