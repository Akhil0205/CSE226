package com.example.ca4.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ca4.model.Category
import com.example.ca4.model.Claim
import com.example.ca4.model.ClaimStatus
import com.example.ca4.model.ItemReport
import com.example.ca4.model.ItemStatus
import com.example.ca4.model.ItemType
import com.example.ca4.model.User
import com.example.ca4.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val email: String,
    val fullName: String,
    val role: String,
    val phone: String,
    val passwordHash: String
) {
    fun toUser(): User = User(
        id = id,
        username = username,
        email = email,
        fullName = fullName,
        role = try { UserRole.valueOf(role) } catch (e: Exception) { UserRole.STUDENT },
        phone = phone
    )
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconName: String
) {
    fun toCategory(): Category = Category(id = id, name = name, iconName = iconName)
}

@Entity(tableName = "item_reports")
data class ItemReportEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val itemType: String,
    val categoryId: String,
    val categoryName: String,
    val location: String,
    val dateString: String,
    val status: String,
    val createdByUserId: String,
    val createdByUsername: String,
    val contactInfo: String,
    val imageUrl: String?,
    val createdAtTimestamp: Long,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
) {
    fun toItemReport(): ItemReport = ItemReport(
        id = id,
        title = title,
        description = description,
        itemType = try { ItemType.valueOf(itemType) } catch (e: Exception) { ItemType.LOST },
        categoryId = categoryId,
        categoryName = categoryName,
        location = location,
        dateString = dateString,
        status = try { ItemStatus.valueOf(status) } catch (e: Exception) { ItemStatus.ACTIVE },
        createdByUserId = createdByUserId,
        createdByUsername = createdByUsername,
        contactInfo = contactInfo,
        imageUrl = imageUrl,
        createdAtTimestamp = createdAtTimestamp
    )
}

@Entity(tableName = "claims")
data class ClaimEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val itemTitle: String,
    val claimantUserId: String,
    val claimantUsername: String,
    val claimantContact: String,
    val message: String,
    val status: String,
    val createdAtTimestamp: Long,
    val reviewedAtTimestamp: Long?
) {
    fun toClaim(): Claim = Claim(
        id = id,
        itemId = itemId,
        itemTitle = itemTitle,
        claimantUserId = claimantUserId,
        claimantUsername = claimantUsername,
        claimantContact = claimantContact,
        message = message,
        status = try { ClaimStatus.valueOf(status) } catch (e: Exception) { ClaimStatus.PENDING },
        createdAtTimestamp = createdAtTimestamp,
        reviewedAtTimestamp = reviewedAtTimestamp
    )
}
