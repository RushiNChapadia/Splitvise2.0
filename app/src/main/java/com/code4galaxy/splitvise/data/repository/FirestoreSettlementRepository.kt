package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.datamodel.SettlementDto
import com.code4galaxy.splitvise.data.mapper.toDomain
import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Settlement
import com.code4galaxy.splitvise.domain.repository.SettlementRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreSettlementRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : SettlementRepository {

    private fun settlementsCollection() = firestore.collection("settlements")

    override suspend fun addSettlement(settlement: Settlement): ResultWrapper<Unit> {
        return try {
            val dto = settlement.toDto()

            // Generate Firestore document reference
            val ref = settlementsCollection().document()

            dto.id = ref.id
            dto.createdAt = System.currentTimeMillis()

            // Save all fields (including note and type)
            ref.set(dto).await()

            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override suspend fun getAllSettlements(): ResultWrapper<List<Settlement>> {
        return try {
            val snapshot = settlementsCollection().get().await()
            val list = snapshot.documents.mapNotNull {
                it.toObject(SettlementDto::class.java)?.toDomain()
            }
            ResultWrapper.Success(list)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }
}
