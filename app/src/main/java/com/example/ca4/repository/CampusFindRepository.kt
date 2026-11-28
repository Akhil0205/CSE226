package com.example.ca4.repository

import android.content.Context
import com.example.ca4.data.DatabaseHelper
import com.example.ca4.model.Category
import com.example.ca4.model.Claim
import com.example.ca4.model.ClaimStatus
import com.example.ca4.model.ItemReport
import com.example.ca4.model.ItemStatus
import com.example.ca4.model.ItemType
import com.example.ca4.model.User
import com.example.ca4.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class CampusFindRepository(context: Context) {

    private val dbHelper = DatabaseHelper(context)
    private val prefs = context.getSharedPreferences("campusfind_prefs", Context.MODE_PRIVATE)

    private val firebaseAuth = com.example.ca4.firebase.FirebaseAuthManager()
    private val firebaseDb = com.example.ca4.firebase.FirebaseDatabaseManager()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _items = MutableStateFlow<List<ItemReport>>(emptyList())
    val items: StateFlow<List<ItemReport>> = _items.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _claims = MutableStateFlow<List<Claim>>(emptyList())
    val claims: StateFlow<List<Claim>> = _claims.asStateFlow()

    private val _notifications = MutableStateFlow<List<com.example.ca4.model.NotificationEvent>>(
        listOf(
            com.example.ca4.model.NotificationEvent(
                id = "notif_1",
                title = "New Claim Received 🔔",
                message = "Aashirwad Singh submitted a claim for 'Blue HP Laptop Bag'. Tap to review.",
                timestamp = System.currentTimeMillis() - 3600000 * 2,
                isRead = false,
                itemId = "item_1",
                claimId = "claim_1"
            ),
            com.example.ca4.model.NotificationEvent(
                id = "notif_2",
                title = "Campus Event Announcement 📣",
                message = "Annual Campus Lost & Found Clearing Drive at Central Student Center on Friday 4:00 PM!",
                timestamp = System.currentTimeMillis() - 86400000 * 1,
                isRead = false
            ),
            com.example.ca4.model.NotificationEvent(
                id = "notif_3",
                title = "Item Return Confirmation ✅",
                message = "Your reported item 'Keys' was confirmed returned and marked completed.",
                timestamp = System.currentTimeMillis() - 86400000 * 2,
                isRead = true
            )
        )
    )
    val notifications: StateFlow<List<com.example.ca4.model.NotificationEvent>> = _notifications.asStateFlow()

    init {
        // Load active session from SharedPreferences if available
        val savedUserId = prefs.getString("ACTIVE_USER_ID", null)
        val allUsers = dbHelper.getAllUsers()
        if (savedUserId != null) {
            _currentUser.value = allUsers.find { it.id == savedUserId }
        } else {
            // Require login before browsing
            _currentUser.value = null
        }
        refreshData()
    }

    private fun saveSession(user: User?) {
        _currentUser.value = user
        prefs.edit().putString("ACTIVE_USER_ID", user?.id).apply()
    }

    fun refreshData() {
        _items.value = dbHelper.getAllItemReports()
        _categories.value = dbHelper.getAllCategories()
        _claims.value = dbHelper.getAllClaims()
    }

    // --- Authentication ---
    fun login(credential: String, pass: String): Boolean {
        val user = dbHelper.authenticateUser(credential, pass)
        if (user != null) {
            saveSession(user)
            return true
        }
        return false
    }

    fun register(username: String, email: String, fullName: String, role: UserRole, phone: String, pass: String): Boolean {
        val newUser = User(
            id = "user_" + UUID.randomUUID().toString().take(8),
            username = username,
            email = email,
            fullName = fullName,
            role = role,
            phone = phone
        )
        val success = dbHelper.createUser(newUser, pass)
        if (success) {
            saveSession(newUser)
        }
        return success
    }

    fun loginWithGoogle(googleEmail: String, googleName: String): Boolean {
        val cleanEmail = if (googleEmail.isBlank()) "google.student@campus.edu" else googleEmail.trim().lowercase()
        val displayName = if (googleName.isBlank()) "Google Student User" else googleName.trim()
        val allUsers = dbHelper.getAllUsers()
        var user = allUsers.find { it.email.lowercase() == cleanEmail }
        if (user == null) {
            val baseName = cleanEmail.substringBefore("@").replace("[^a-zA-Z0-9]".toRegex(), "_")
            var uniqueUsername = baseName
            var counter = 1
            while (allUsers.any { it.username.equals(uniqueUsername, ignoreCase = true) }) {
                uniqueUsername = "${baseName}_$counter"
                counter++
            }
            val newUser = User(
                id = "user_g_" + UUID.randomUUID().toString().take(6),
                username = uniqueUsername,
                email = cleanEmail,
                fullName = displayName,
                role = UserRole.STUDENT,
                phone = ""
            )
            dbHelper.createUser(newUser, "google_oauth_secure_pass")
            user = dbHelper.getAllUsers().find { it.email.lowercase() == cleanEmail } ?: newUser
        }
        saveSession(user)
        return true
    }

    fun logout() {
        saveSession(null)
    }

    fun quickSwitchUser(role: UserRole) {
        val users = dbHelper.getAllUsers()
        val target = users.find { it.role == role }
        if (target != null) {
            saveSession(target)
        }
    }

    // --- Categories ---
    fun addCategory(name: String, iconName: String = "Category"): Boolean {
        val cat = Category(
            id = "cat_" + UUID.randomUUID().toString().take(6),
            name = name,
            iconName = iconName
        )
        val res = dbHelper.addCategory(cat)
        if (res) refreshData()
        return res
    }

    fun deleteCategory(id: String): Boolean {
        val res = dbHelper.deleteCategory(id)
        if (res) refreshData()
        return res
    }

    // --- Items ---
    fun createItemReport(
        title: String,
        description: String,
        itemType: ItemType,
        categoryId: String,
        categoryName: String,
        location: String,
        dateString: String,
        contactInfo: String,
        imageUrl: String? = null
    ): Boolean {
        val user = _currentUser.value ?: return false
        val newItem = ItemReport(
            id = "item_" + UUID.randomUUID().toString().take(8),
            title = title,
            description = description,
            itemType = itemType,
            categoryId = categoryId,
            categoryName = categoryName,
            location = location,
            dateString = dateString,
            status = ItemStatus.ACTIVE,
            createdByUserId = user.id,
            createdByUsername = user.username,
            contactInfo = contactInfo,
            imageUrl = imageUrl
        )
        val res = dbHelper.insertItemReport(newItem)
        if (res) {
            firebaseDb.publishItemReport(newItem)
            refreshData()
        }
        return res
    }

    fun updateItemStatus(itemId: String, status: ItemStatus): Boolean {
        val res = dbHelper.updateItemStatus(itemId, status)
        if (res) {
            firebaseDb.updateItemStatus(itemId, status)
            refreshData()
        }
        return res
    }

    fun deleteItem(itemId: String): Boolean {
        val res = dbHelper.deleteItemReport(itemId)
        if (res) {
            firebaseDb.deleteItemReport(itemId)
            refreshData()
        }
        return res
    }

    // --- Claims ---
    fun submitClaim(itemId: String, itemTitle: String, contact: String, message: String): Boolean {
        val user = _currentUser.value ?: return false
        val claim = Claim(
            id = "claim_" + UUID.randomUUID().toString().take(8),
            itemId = itemId,
            itemTitle = itemTitle,
            claimantUserId = user.id,
            claimantUsername = user.username,
            claimantContact = contact,
            message = message,
            status = ClaimStatus.PENDING
        )
        val res = dbHelper.insertClaim(claim)
        if (res) {
            dbHelper.updateItemStatus(itemId, ItemStatus.CLAIMED)
            firebaseDb.submitClaim(claim)
            firebaseDb.updateItemStatus(itemId, ItemStatus.CLAIMED)
            refreshData()
        }
        return res
    }

    fun reviewClaim(claimId: String, itemId: String, newStatus: ClaimStatus): Boolean {
        val res = dbHelper.updateClaimStatus(claimId, newStatus)
        if (res) {
            if (newStatus == ClaimStatus.ACCEPTED) {
                dbHelper.updateItemStatus(itemId, ItemStatus.RETURNED)
                firebaseDb.updateItemStatus(itemId, ItemStatus.RETURNED)
            } else if (newStatus == ClaimStatus.REJECTED) {
                dbHelper.updateItemStatus(itemId, ItemStatus.ACTIVE)
                firebaseDb.updateItemStatus(itemId, ItemStatus.ACTIVE)
            }
            firebaseDb.updateClaimStatus(claimId, newStatus)
            refreshData()
        }
        return res
    }

    // --- Chat Operations ---
    fun getChatMessages(claimId: String): List<com.example.ca4.model.ChatMessage> {
        return dbHelper.getChatMessagesForClaim(claimId)
    }

    fun sendChatMessage(itemId: String, claimId: String, text: String): Boolean {
        val user = _currentUser.value ?: return false
        val msg = com.example.ca4.model.ChatMessage(
            id = "msg_" + UUID.randomUUID().toString().take(8),
            itemId = itemId,
            claimId = claimId,
            senderUserId = user.id,
            senderUsername = user.username,
            message = text
        )
        val res = dbHelper.insertChatMessage(msg)
        if (res) {
            firebaseDb.sendChatMessage(msg)
            addNotification(
                title = "New Return Chat Message 💬",
                message = "@${user.username}: $text",
                itemId = itemId,
                claimId = claimId
            )
        }
        return res
    }

    // --- Notification Operations ---
    fun markNotificationRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }

    fun markAllNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun addNotification(title: String, message: String, itemId: String? = null, claimId: String? = null) {
        val newNotif = com.example.ca4.model.NotificationEvent(
            id = "notif_" + UUID.randomUUID().toString().take(6),
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            isRead = false,
            itemId = itemId,
            claimId = claimId
        )
        _notifications.value = listOf(newNotif) + _notifications.value

        // Post to Android System Notification Panel / Status Bar
        com.example.ca4.notifications.SystemNotificationHelper.sendSystemNotification(
            context = dbHelper.context,
            title = title,
            message = message
        )
    }
}
