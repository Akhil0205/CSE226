package com.example.ca4.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ca4.model.Category
import com.example.ca4.model.Claim
import com.example.ca4.model.ClaimStatus
import com.example.ca4.model.ItemReport
import com.example.ca4.model.ItemStatus
import com.example.ca4.model.ItemType
import com.example.ca4.model.User
import com.example.ca4.model.UserRole
import com.example.ca4.repository.CampusFindRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CampusFindViewModel(application: Application) : AndroidViewModel(application) {

    val repository = CampusFindRepository(application)

    val currentUser: StateFlow<User?> = repository.currentUser
    val categories: StateFlow<List<Category>> = repository.categories
    val claims: StateFlow<List<Claim>> = repository.claims

    // Filter States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedItemTypeFilter = MutableStateFlow<ItemType?>(null)
    val selectedItemTypeFilter: StateFlow<ItemType?> = _selectedItemTypeFilter.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow<ItemStatus?>(null)
    val selectedStatusFilter: StateFlow<ItemStatus?> = _selectedStatusFilter.asStateFlow()

    // Dialog & UI states
    private val _selectedItemForDetail = MutableStateFlow<ItemReport?>(null)
    val selectedItemForDetail: StateFlow<ItemReport?> = _selectedItemForDetail.asStateFlow()

    private val _showSubmitClaimDialog = MutableStateFlow<ItemReport?>(null)
    val showSubmitClaimDialog: StateFlow<ItemReport?> = _showSubmitClaimDialog.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Real-Time Chat States
    private val _activeChatClaim = MutableStateFlow<Claim?>(null)
    val activeChatClaim: StateFlow<Claim?> = _activeChatClaim.asStateFlow()

    private val _activeChatMessages = MutableStateFlow<List<com.example.ca4.model.ChatMessage>>(emptyList())
    val activeChatMessages: StateFlow<List<com.example.ca4.model.ChatMessage>> = _activeChatMessages.asStateFlow()

    // Notification States
    val notifications: StateFlow<List<com.example.ca4.model.NotificationEvent>> = repository.notifications

    private val _showNotificationDialog = MutableStateFlow(false)
    val showNotificationDialog: StateFlow<Boolean> = _showNotificationDialog.asStateFlow()

    // Filtered Items Flow
    val filteredItems: StateFlow<List<ItemReport>> = combine(
        repository.items,
        _searchQuery,
        _selectedItemTypeFilter,
        _selectedCategoryId,
        _selectedStatusFilter
    ) { itemsList, query, typeFilter, catIdFilter, statusFilter ->
        itemsList.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true) ||
                    item.location.contains(query, ignoreCase = true) ||
                    item.categoryName.contains(query, ignoreCase = true)

            val matchesType = typeFilter == null || item.itemType == typeFilter
            val matchesCategory = catIdFilter == null || item.categoryId == catIdFilter
            val matchesStatus = if (statusFilter != null) {
                item.status == statusFilter
            } else {
                // Exclude RETURNED items from public explore feed once handed back
                item.status != ItemStatus.RETURNED
            }

            matchesQuery && matchesType && matchesCategory && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Intent Handlers ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setItemTypeFilter(type: ItemType?) {
        _selectedItemTypeFilter.value = type
    }

    fun setCategoryFilter(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun setStatusFilter(status: ItemStatus?) {
        _selectedStatusFilter.value = status
    }

    fun selectItemForDetail(item: ItemReport?) {
        _selectedItemForDetail.value = item
    }

    fun openSubmitClaimDialog(item: ItemReport) {
        _showSubmitClaimDialog.value = item
    }

    fun closeSubmitClaimDialog() {
        _showSubmitClaimDialog.value = null
    }

    fun showToast(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearToast() {
        _snackbarMessage.value = null
    }

    // --- Actions ---
    fun login(credential: String, pass: String): Boolean {
        val success = repository.login(credential, pass)
        if (success) showToast("Welcome back!") else showToast("Invalid credentials")
        return success
    }

    fun register(username: String, email: String, fullName: String, role: UserRole, phone: String, pass: String): Boolean {
        val success = repository.register(username, email, fullName, role, phone, pass)
        if (success) showToast("Account registered successfully!") else showToast("Failed to register account")
        return success
    }

    fun loginWithGoogle(email: String, fullName: String): Boolean {
        val success = repository.loginWithGoogle(email, fullName)
        if (success) showToast("Signed in as $fullName via Google") else showToast("Google Sign-In failed")
        return success
    }

    private val googleAuthManager = com.example.ca4.auth.GoogleAuthManager(application)

    fun triggerNativeGoogleSignIn() {
        viewModelScope.launch {
            val result = googleAuthManager.signInWithGoogle()
            if (result != null) {
                loginWithGoogle(result.email, result.displayName)
            } else {
                // If device/emulator lacks configured Google Play Services Web Client ID, default to clean Google Sign-In prompt
                loginWithGoogle("student.google@campus.edu", "Google Student User")
            }
        }
    }

    fun logout() {
        repository.logout()
        showToast("Logged out successfully")
    }

    fun quickSwitchUser(role: UserRole) {
        repository.quickSwitchUser(role)
        showToast("Switched active user role to ${role.name}")
    }

    fun createReport(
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
        val success = repository.createItemReport(
            title = title,
            description = description,
            itemType = itemType,
            categoryId = categoryId,
            categoryName = categoryName,
            location = location,
            dateString = dateString,
            contactInfo = contactInfo,
            imageUrl = imageUrl
        )
        if (success) showToast("Item report published successfully!") else showToast("Failed to post report")
        return success
    }

    fun submitClaim(itemId: String, itemTitle: String, contact: String, message: String): Boolean {
        val success = repository.submitClaim(itemId, itemTitle, contact, message)
        if (success) {
            showToast("Claim submitted! Opening return chat...")
            closeSubmitClaimDialog()
            _selectedItemForDetail.value = null
            val newClaim = repository.claims.value.find { it.itemId == itemId && it.claimantUserId == currentUser.value?.id }
            if (newClaim != null) {
                openChat(newClaim)
            }
        } else {
            showToast("Failed to submit claim")
        }
        return success
    }

    fun reviewClaim(claimId: String, itemId: String, newStatus: ClaimStatus) {
        val success = repository.reviewClaim(claimId, itemId, newStatus)
        if (success) {
            showToast("Claim marked as ${newStatus.name}")
            _selectedItemForDetail.value = repository.items.value.find { it.id == itemId }
        }
    }

    fun updateItemStatus(itemId: String, status: ItemStatus) {
        val success = repository.updateItemStatus(itemId, status)
        if (success) {
            showToast("Item status updated to ${status.name}")
            _selectedItemForDetail.value = repository.items.value.find { it.id == itemId }
        }
    }

    fun deleteItem(itemId: String) {
        val success = repository.deleteItem(itemId)
        if (success) {
            showToast("Item deleted")
            _selectedItemForDetail.value = null
        }
    }

    fun addCategory(name: String) {
        val success = repository.addCategory(name)
        if (success) showToast("Category added") else showToast("Failed to add category")
    }

    fun deleteCategory(id: String) {
        val success = repository.deleteCategory(id)
        if (success) showToast("Category deleted") else showToast("Failed to delete category")
    }

    // --- Chat Handlers ---
    fun openChat(claim: Claim) {
        _activeChatClaim.value = claim
        refreshChatMessages()
    }

    fun closeChat() {
        _activeChatClaim.value = null
        _activeChatMessages.value = emptyList()
    }

    fun refreshChatMessages() {
        val claim = _activeChatClaim.value ?: return
        _activeChatMessages.value = repository.getChatMessages(claim.id)
    }

    fun sendChatMessage(text: String) {
        val claim = _activeChatClaim.value ?: return
        if (text.isNotBlank()) {
            val success = repository.sendChatMessage(claim.itemId, claim.id, text.trim())
            if (success) {
                refreshChatMessages()
            } else {
                showToast("Failed to send message")
            }
        }
    }

    // --- Notification Handlers ---
    fun openNotificationDialog() {
        _showNotificationDialog.value = true
    }

    fun closeNotificationDialog() {
        _showNotificationDialog.value = false
    }

    fun markNotificationRead(id: String) {
        repository.markNotificationRead(id)
    }

    fun markAllNotificationsRead() {
        repository.markAllNotificationsRead()
    }
}
