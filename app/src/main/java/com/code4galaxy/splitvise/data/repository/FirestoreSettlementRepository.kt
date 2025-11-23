package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.SettlementDto
import com.code4galaxy.splitvise.data.mapper.toDomain
import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Settlement
import com.code4galaxy.splitvise.domain.repository.SettlementRepository
import com.code4galaxy.splitvise.domain.usecase.UserPreferencesManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreSettlementRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val activityRepo: FirestoreActivityRepository,
    private val userPrefs: UserPreferencesManager
) : SettlementRepository {

    private fun settlementsCollection() = firestore.collection("settlements")

    override suspend fun addSettlement(settlement: Settlement): ResultWrapper<Unit> {
        return try {
            val dto = settlement.toDto()
            val ref = settlementsCollection().document()

            dto.id = ref.id
            dto.createdAt = System.currentTimeMillis()
            ref.set(dto).await()
            // Take only final settlement activity.
            if (dto.type == "final") {
                addSettlementActivity(dto)
            }

            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    private suspend fun addSettlementActivity(dto: SettlementDto) {
        val currentUserId = userPrefs.getUserId().first()
        val currency = userPrefs.getCurrency().first()

        // Get payer name
        val fromUserDoc = firestore.collection("users")
            .document(dto.fromUserId ?: "")
            .get()
            .await()
        val fromUserName = fromUserDoc.getString("name")

        // Get receiver name
        val toUserDoc = firestore.collection("users")
            .document(dto.toUserId ?: "")
            .get()
            .await()
        val toUserName = toUserDoc.getString("name")

        // Activity for payer  // you paid
        val payerActivity = Activities(
            type = "SETTLEMENT_ADDED",
            paidBy = fromUserName?:"fromUserName",
            paidByUserId = dto.fromUserId ?: "paidByUserId",
            paidTo = toUserName?:"toUserName",
            paidToUserId = dto.toUserId ?: "paidToUserId",
            amount = dto.amount ?: 0.0,
            message = dto.groups?.joinToString(", ")?:"",
            currency = currency,
            userId = dto.fromUserId ?: "",
            groupId = dto.groupId ?: "",
            createdAt = System.currentTimeMillis()
        )
        activityRepo.addActivity(dto.fromUserId ?: "userId", payerActivity)

        // Activity for receiver
        val receiverActivity = Activities(
            type = "SETTLEMENT_ADDED",
            paidBy = fromUserName?:"fromUserName",
            paidByUserId = dto.fromUserId ?: "paidByUserId",
            paidTo = toUserName?:"toUserName",
            paidToUserId = dto.toUserId ?: "paidToUserId",
            amount = dto.amount ?: 0.0,
            message = dto.groups?.joinToString(", ")?:"",
            currency = currency,
            userId = dto.toUserId ?: "",
            groupId = dto.groupId ?: "",
            createdAt = System.currentTimeMillis()
        )
        activityRepo.addActivity(dto.toUserId ?: "userId", receiverActivity)

        // For the payer
//        val payerActivity = Activities(
//            type = "SETTLEMENT_ADDED",
//            message = "You paid to ${toUserName ?: "someone"} of $currency ${dto.amount}",
//            userId = dto.fromUserId ?: "userId",
//            groupId = dto.groupId ?: "groupId",
//            createdAt = System.currentTimeMillis()
//        )
//        activityRepo.addActivity(dto.fromUserId ?: "userId", payerActivity)
//
//        // For the receiver
//        val receiverActivity = Activities(
//            type = "SETTLEMENT_ADDED",
//            message = "${fromUserName ?: "Someone"} paid you $currency ${dto.amount}",
//            userId = dto.toUserId ?: "userId",
//            groupId = dto.groupId ?: "groupId",
//            createdAt = System.currentTimeMillis()
//        )
//        activityRepo.addActivity(dto.toUserId ?: "userId", receiverActivity)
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
