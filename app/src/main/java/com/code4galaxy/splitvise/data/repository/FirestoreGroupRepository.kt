package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import com.google.firebase.firestore.FirebaseFirestore
import jakarta.inject.Inject

class FirestoreGroupRepository @Inject constructor(
    val firestore: FirebaseFirestore
): GroupRepository {


    override fun addGroup(groupDto: GroupDto): ResultWrapper<Unit> {
        return try {
            val groupRef = firestore.collection("group").document(groupDto.groupId)
            groupRef.set(groupDto).addOnSuccessListener {

            }.addOnFailureListener {

            }
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }
}