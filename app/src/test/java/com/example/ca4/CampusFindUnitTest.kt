package com.example.ca4

import com.example.ca4.model.Category
import com.example.ca4.model.Claim
import com.example.ca4.model.ClaimStatus
import com.example.ca4.model.ItemReport
import com.example.ca4.model.ItemStatus
import com.example.ca4.model.ItemType
import com.example.ca4.model.User
import com.example.ca4.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusFindUnitTest {

    @Test
    fun testItemReportStatusTransitions() {
        val initialItem = ItemReport(
            id = "item_101",
            title = "Lost Keys",
            description = "Keys with blue ribbon",
            itemType = ItemType.LOST,
            categoryId = "cat_3",
            categoryName = "Keys & Cards",
            location = "Library",
            dateString = "2026-11-18",
            status = ItemStatus.ACTIVE,
            createdByUserId = "user_1",
            createdByUsername = "testuser",
            contactInfo = "test@campus.edu"
        )

        assertEquals(ItemStatus.ACTIVE, initialItem.status)

        val claimedItem = initialItem.copy(status = ItemStatus.CLAIMED)
        assertEquals(ItemStatus.CLAIMED, claimedItem.status)

        val returnedItem = claimedItem.copy(status = ItemStatus.RETURNED)
        assertEquals(ItemStatus.RETURNED, returnedItem.status)
    }

    @Test
    fun testClaimStatusValidation() {
        val claim = Claim(
            id = "claim_01",
            itemId = "item_101",
            itemTitle = "Lost Keys",
            claimantUserId = "user_2",
            claimantUsername = "claimantUser",
            claimantContact = "claimant@campus.edu",
            message = "These are my house keys",
            status = ClaimStatus.PENDING
        )

        assertEquals(ClaimStatus.PENDING, claim.status)

        val acceptedClaim = claim.copy(status = ClaimStatus.ACCEPTED)
        assertEquals(ClaimStatus.ACCEPTED, acceptedClaim.status)
    }

    @Test
    fun testUserRolePermissions() {
        val student = User(id = "1", username = "student", email = "s@c.edu", fullName = "Student User", role = UserRole.STUDENT)
        val admin = User(id = "2", username = "admin", email = "a@c.edu", fullName = "Admin User", role = UserRole.ADMIN)

        assertFalse(student.role == UserRole.ADMIN)
        assertTrue(admin.role == UserRole.ADMIN)
    }

    @Test
    fun testSearchFilterLogic() {
        val items = listOf(
            ItemReport(
                id = "1",
                title = "HP Laptop Bag",
                description = "Blue backpack",
                itemType = ItemType.FOUND,
                categoryId = "cat_4",
                categoryName = "Bags",
                location = "Library",
                dateString = "2026-11-18",
                status = ItemStatus.ACTIVE,
                createdByUserId = "u1",
                createdByUsername = "user1",
                contactInfo = "info"
            ),
            ItemReport(
                id = "2",
                title = "iPhone 14",
                description = "Black phone",
                itemType = ItemType.LOST,
                categoryId = "cat_1",
                categoryName = "Electronics",
                location = "Cafeteria",
                dateString = "2026-11-18",
                status = ItemStatus.ACTIVE,
                createdByUserId = "u2",
                createdByUsername = "user2",
                contactInfo = "info"
            )
        )

        val searchResult = items.filter { it.title.contains("Laptop", ignoreCase = true) }
        assertEquals(1, searchResult.size)
        assertEquals("HP Laptop Bag", searchResult.first().title)

        val typeResult = items.filter { it.itemType == ItemType.LOST }
        assertEquals(1, typeResult.size)
        assertEquals("iPhone 14", typeResult.first().title)
    }
}
