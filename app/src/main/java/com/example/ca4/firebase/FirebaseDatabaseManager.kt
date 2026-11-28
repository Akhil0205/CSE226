package com.example.ca4.firebase

import com.example.ca4.model.Category
import com.example.ca4.model.ChatMessage
import com.example.ca4.model.Claim
import com.example.ca4.model.ClaimStatus
import com.example.ca4.model.ItemReport
import com.example.ca4.model.ItemStatus
import com.example.ca4.model.ItemType
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class FirebaseDatabaseManager {

    private val db get() = FirebaseFirestore.getInstance()

    // --- Items Firestore Sync ---
    fun publishItemReport(item: ItemReport) {
        try {
            val map = hashMapOf(
                "id" to item.id,
                "title" to item.title,
                "description" to item.description,
                "itemType" to item.itemType.name,
                "categoryId" to item.categoryId,
                "categoryName" to item.categoryName,
                "location" to item.location,
                "dateString" to item.dateString,
                "status" to item.status.name,
                "createdByUserId" to item.createdByUserId,
                "createdByUsername" to item.createdByUsername,
                "contactInfo" to item.contactInfo,
                "createdAtTimestamp" to item.createdAtTimestamp
            )
            db.collection("items").document(item.id).set(map)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateItemStatus(itemId: String, status: ItemStatus) {
        try {
            db.collection("items").document(itemId).update("status", status.name)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deleteItemReport(itemId: String) {
        try {
            db.collection("items").document(itemId).delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Claims Firestore Sync ---
    fun submitClaim(claim: Claim) {
        try {
            val map = hashMapOf(
                "id" to claim.id,
                "itemId" to claim.itemId,
                "itemTitle" to claim.itemTitle,
                "claimantUserId" to claim.claimantUserId,
                "claimantUsername" to claim.claimantUsername,
                "claimantContact" to claim.claimantContact,
                "message" to claim.message,
                "status" to claim.status.name,
                "createdAtTimestamp" to claim.createdAtTimestamp
            )
            db.collection("claims").document(claim.id).set(map)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateClaimStatus(claimId: String, status: ClaimStatus) {
        try {
            db.collection("claims").document(claimId).update("status", status.name)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Chat Messages Firestore Sync ---
    fun sendChatMessage(msg: ChatMessage) {
        try {
            val map = hashMapOf(
                "id" to msg.id,
                "itemId" to msg.itemId,
                "claimId" to msg.claimId,
                "senderUserId" to msg.senderUserId,
                "senderUsername" to msg.senderUsername,
                "message" to msg.message,
                "createdAtTimestamp" to msg.createdAtTimestamp
            )
            db.collection("chats").document(msg.id).set(map)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Real-time Listeners ---
    fun listenToItems(onUpdate: (List<ItemReport>) -> Unit) {
        try {
            db.collection("items")
                .orderBy("createdAtTimestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, e ->
                    if (e != null || snapshot == null) return@addSnapshotListener
                    val list = snapshot.documents.mapNotNull { doc ->
                        try {
                            ItemReport(
                                id = doc.getString("id") ?: doc.id,
                                title = doc.getString("title") ?: "",
                                description = doc.getString("description") ?: "",
                                itemType = ItemType.valueOf(doc.getString("itemType") ?: ItemType.LOST.name),
                                categoryId = doc.getString("categoryId") ?: "cat_1",
                                categoryName = doc.getString("categoryName") ?: "General",
                                location = doc.getString("location") ?: "",
                                dateString = doc.getString("dateString") ?: "",
                                status = ItemStatus.valueOf(doc.getString("status") ?: ItemStatus.ACTIVE.name),
                                createdByUserId = doc.getString("createdByUserId") ?: "",
                                createdByUsername = doc.getString("createdByUsername") ?: "",
                                contactInfo = doc.getString("contactInfo") ?: "",
                                createdAtTimestamp = doc.getLong("createdAtTimestamp") ?: System.currentTimeMillis()
                            )
                        } catch (ex: Exception) {
                            null
                        }
                    }
                    if (list.isNotEmpty()) {
                        onUpdate(list)
                    }
                }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
