package com.example.ca4.model

enum class UserRole {
    STUDENT,
    STAFF,
    ADMIN
}

data class User(
    val id: String,
    val username: String,
    val email: String,
    val fullName: String,
    val role: UserRole = UserRole.STUDENT,
    val phone: String = ""
)

enum class ItemType {
    LOST,
    FOUND
}

enum class ItemStatus {
    ACTIVE,
    CLAIMED,
    RETURNED
}

data class Category(
    val id: String,
    val name: String,
    val iconName: String = "Category"
)

data class ItemReport(
    val id: String,
    val title: String,
    val description: String,
    val itemType: ItemType,
    val categoryId: String,
    val categoryName: String,
    val location: String,
    val dateString: String,
    val status: ItemStatus = ItemStatus.ACTIVE,
    val createdByUserId: String,
    val createdByUsername: String,
    val contactInfo: String,
    val imageUrl: String? = null,
    val createdAtTimestamp: Long = System.currentTimeMillis()
)

enum class ClaimStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}

data class Claim(
    val id: String,
    val itemId: String,
    val itemTitle: String,
    val claimantUserId: String,
    val claimantUsername: String,
    val claimantContact: String,
    val message: String,
    val status: ClaimStatus = ClaimStatus.PENDING,
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val reviewedAtTimestamp: Long? = null
)

data class ChatMessage(
    val id: String,
    val itemId: String,
    val claimId: String,
    val senderUserId: String,
    val senderUsername: String,
    val message: String,
    val createdAtTimestamp: Long = System.currentTimeMillis()
)

data class NotificationEvent(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val itemId: String? = null,
    val claimId: String? = null
)
