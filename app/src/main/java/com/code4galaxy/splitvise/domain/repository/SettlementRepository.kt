package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Settlement

interface SettlementRepository {

    /**
     * Add a new settlement record to Firestore.
     */
    suspend fun addSettlement(settlement: Settlement): ResultWrapper<Unit>

    /**
     * Get all settlement records (for both friend and group types).
     */
    suspend fun getAllSettlements(): ResultWrapper<List<Settlement>>
}
