//package com.code4galaxy.splitvise.data.repository
//
//import com.code4galaxy.splitvise.domain.model.ChatMessage
//import com.code4galaxy.splitvise.domain.model.GroupChatMessage
//import com.code4galaxy.splitvise.domain.repository.GroupChatRepository
//import com.google.firebase.database.FirebaseDatabase
//import kotlinx.coroutines.channels.awaitClose
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.callbackFlow
//import kotlinx.coroutines.tasks.await
//import javax.inject.Inject
//import javax.inject.Singleton
//
//@Singleton
//class GroupChatRepositoryImpl @Inject constructor(
//    private val realtimeDb: FirebaseDatabase
//) : GroupChatRepository {
//
//    private val chatRoot = realtimeDb.getReference("group_chats")
//
//    override suspend fun sendMessage(
//        groupId: String,
//        senderId: String,
//        text: String
//    ): Boolean {
//        return try {
//            val messageId = chatRoot.push().key ?: return false
//
//            val message = GroupChatMessage(
//                senderId = senderId,
//                text = text,
//                timestamp = System.currentTimeMillis()
//            )
//
//            chatRoot.child(groupId)
//                .child("messages")
//                .child(messageId)
//                .setValue(message)
//                .await()
//
//            true
//        } catch (e: Exception) {
//            false
//        }
//    }
//
//    override fun listenToMessages(groupId: String): Flow<List<ChatMessage>> = callbackFlow {
//        val ref = chatRoot.child(groupId).child("messages")
//
//        val listener = ref.orderByChild("timestamp")
//            .addValueEventListener(object : com.google.firebase.database.ValueEventListener {
//
//                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
//                    val list = snapshot.children.mapNotNull {
//                        it.getValue(ChatMessage::class.java)
//                    }
//                    trySend(list)
//                }
//
//                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
//                }
//            })
//
//        awaitClose {
//            ref.removeEventListener(listener)
//        }
//    }
//}


package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.domain.model.GroupChatMessage
import com.code4galaxy.splitvise.domain.repository.GroupChatRepository
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupChatRepositoryImpl @Inject constructor(
    private val realtimeDb: FirebaseDatabase
) : GroupChatRepository {

    private val chatRoot = realtimeDb.getReference("group_chats")

    override suspend fun sendMessage(
        groupId: String,
        senderId: String,
        text: String
    ): Boolean {
        return try {
            val messageId = chatRoot.child(groupId).child("messages").push().key ?: return false

            val message = GroupChatMessage(
                senderId = senderId,
                text = text,
                timestamp = System.currentTimeMillis()
            )

            chatRoot.child(groupId)
                .child("messages")
                .child(messageId)
                .setValue(message)
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }

    override fun listenToMessages(groupId: String): Flow<List<GroupChatMessage>> = callbackFlow {
        val ref = chatRoot.child(groupId).child("messages")

        val listener = ref.orderByChild("timestamp")
            .addValueEventListener(object : com.google.firebase.database.ValueEventListener {

                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val list = snapshot.children.mapNotNull {
                        it.getValue(GroupChatMessage::class.java)
                    }
                    trySend(list)
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                }
            })

        awaitClose {
            ref.removeEventListener(listener)
        }
    }
}
