package com.example.ca4.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ca4.model.UserRole
import com.example.ca4.ui.screens.AdminScreen
import com.example.ca4.ui.screens.AuthDialog
import com.example.ca4.ui.screens.DashboardScreen
import com.example.ca4.ui.screens.HomeScreen
import com.example.ca4.ui.screens.ItemDetailDialog
import com.example.ca4.ui.screens.ReportItemScreen
import com.example.ca4.ui.screens.SubmitClaimDialog
import com.example.ca4.ui.viewmodel.CampusFindViewModel

enum class NavScreen {
    HOME,
    REPORT,
    DASHBOARD,
    ADMIN
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFindApp(
    viewModel: CampusFindViewModel = viewModel()
) {
    var showSplash by remember { mutableStateOf(true) }

    if (showSplash) {
        com.example.ca4.ui.screens.SplashScreen(
            onSplashFinished = { showSplash = false }
        )
        return
    }

    val currentUser by viewModel.currentUser.collectAsState()
    val allItems by viewModel.repository.items.collectAsState()
    val filteredItems by viewModel.filteredItems.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val claims by viewModel.claims.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedItemTypeFilter by viewModel.selectedItemTypeFilter.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()
    val selectedStatusFilter by viewModel.selectedStatusFilter.collectAsState()

    val selectedItemForDetail by viewModel.selectedItemForDetail.collectAsState()
    val showSubmitClaimDialog by viewModel.showSubmitClaimDialog.collectAsState()
    val activeChatClaim by viewModel.activeChatClaim.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val showNotificationDialog by viewModel.showNotificationDialog.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    var currentScreen by remember { mutableStateOf(NavScreen.HOME) }
    var showAuthModal by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (currentUser == null) {
        com.example.ca4.ui.screens.AuthenticationScreen(
            onLogin = { cred, pass -> viewModel.login(cred, pass) },
            onRegister = { u, e, f, r, p, pass -> viewModel.register(u, e, f, r, p, pass) },
            onGoogleSignIn = { email, name ->
                if (email.isBlank()) {
                    viewModel.triggerNativeGoogleSignIn()
                } else {
                    viewModel.loginWithGoogle(email, name)
                }
            }
        )
        return
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "CampusFind",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Lost & Found Portal",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    actions = {
                        val unreadNotifCount = remember(notifications) { notifications.count { !it.isRead } }

                        IconButton(onClick = { viewModel.openNotificationDialog() }) {
                            androidx.compose.material3.BadgedBox(
                                badge = {
                                    if (unreadNotifCount > 0) {
                                        androidx.compose.material3.Badge {
                                            Text(unreadNotifCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Notifications,
                                    contentDescription = "Notifications"
                                )
                            }
                        }

                        IconButton(onClick = { viewModel.logout() }) {
                            Icon(Icons.Default.Logout, contentDescription = "Log Out")
                        }
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentScreen == NavScreen.HOME,
                    onClick = { currentScreen = NavScreen.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Explore") }
                )

                NavigationBarItem(
                    selected = currentScreen == NavScreen.REPORT,
                    onClick = { currentScreen = NavScreen.REPORT },
                    icon = { Icon(Icons.Default.PostAdd, contentDescription = "Report Item") },
                    label = { Text("Report") }
                )

                NavigationBarItem(
                    selected = currentScreen == NavScreen.DASHBOARD,
                    onClick = { currentScreen = NavScreen.DASHBOARD },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") }
                )

                if (currentUser?.role == UserRole.ADMIN) {
                    NavigationBarItem(
                        selected = currentScreen == NavScreen.ADMIN,
                        onClick = { currentScreen = NavScreen.ADMIN },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin") },
                        label = { Text("Admin") }
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentScreen != NavScreen.REPORT) {
                FloatingActionButton(
                    onClick = { currentScreen = NavScreen.REPORT },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Report Item")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                if (targetState.ordinal > initialState.ordinal) {
                    (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> -width } + fadeOut()
                    )
                } else {
                    (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> width } + fadeOut()
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { targetScreen ->
            when (targetScreen) {
                NavScreen.HOME -> HomeScreen(
                    items = filteredItems,
                    categories = categories,
                    searchQuery = searchQuery,
                    selectedItemType = selectedItemTypeFilter,
                    selectedCategoryId = selectedCategoryId,
                    selectedStatus = selectedStatusFilter,
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    onItemTypeSelect = { viewModel.setItemTypeFilter(it) },
                    onCategorySelect = { viewModel.setCategoryFilter(it) },
                    onStatusSelect = { viewModel.setStatusFilter(it) },
                    onItemClick = { item -> viewModel.selectItemForDetail(item) }
                )

                NavScreen.REPORT -> ReportItemScreen(
                    currentUser = currentUser,
                    categories = categories,
                    onSubmitReport = { title, desc, type, catId, catName, loc, date, contact, imageUrl ->
                        viewModel.createReport(title, desc, type, catId, catName, loc, date, contact, imageUrl)
                    },
                    onNavigateToHome = { currentScreen = NavScreen.HOME }
                )

                NavScreen.DASHBOARD -> DashboardScreen(
                    currentUser = currentUser,
                    allItems = allItems,
                    allClaims = claims,
                    onItemClick = { item -> viewModel.selectItemForDetail(item) },
                    onOpenChat = { claim -> viewModel.openChat(claim) }
                )

                NavScreen.ADMIN -> AdminScreen(
                    currentUser = currentUser,
                    items = allItems,
                    categories = categories,
                    claims = claims,
                    onAddCategory = { name -> viewModel.addCategory(name) },
                    onDeleteCategory = { id -> viewModel.deleteCategory(id) },
                    onDeleteItem = { itemId -> viewModel.deleteItem(itemId) }
                )
            }
        }

        // Item Detail Dialog
        selectedItemForDetail?.let { item ->
            val itemClaims = claims.filter { it.itemId == item.id }
            ItemDetailDialog(
                item = item,
                currentUser = currentUser,
                itemClaims = itemClaims,
                onDismiss = { viewModel.selectItemForDetail(null) },
                onOpenSubmitClaim = { viewModel.openSubmitClaimDialog(item) },
                onOpenChat = { claim -> viewModel.openChat(claim) },
                onReviewClaim = { claimId, newStatus -> viewModel.reviewClaim(claimId, item.id, newStatus) },
                onMarkReturned = { viewModel.updateItemStatus(item.id, com.example.ca4.model.ItemStatus.RETURNED) },
                onDeleteItem = { viewModel.deleteItem(item.id) }
            )
        }

        // Submit Claim Dialog
        showSubmitClaimDialog?.let { item ->
            SubmitClaimDialog(
                item = item,
                currentUser = currentUser,
                onDismiss = { viewModel.closeSubmitClaimDialog() },
                onSubmitClaim = { contact, msg -> viewModel.submitClaim(item.id, item.title, contact, msg) }
            )
        }

        // Real-Time Chat Dialog
        activeChatClaim?.let { claim ->
            val chatMessages by viewModel.activeChatMessages.collectAsState()
            val associatedItem = allItems.find { it.id == claim.itemId }
            com.example.ca4.ui.screens.ChatDialog(
                claim = claim,
                item = associatedItem,
                messages = chatMessages,
                currentUser = currentUser,
                onDismiss = { viewModel.closeChat() },
                onSendMessage = { text -> viewModel.sendChatMessage(text) },
                onMarkReturned = {
                    viewModel.updateItemStatus(claim.itemId, com.example.ca4.model.ItemStatus.RETURNED)
                    viewModel.reviewClaim(claim.id, claim.itemId, com.example.ca4.model.ClaimStatus.ACCEPTED)
                    viewModel.closeChat()
                }
            )
        }

        // Auth Dialog
        if (showAuthModal) {
            AuthDialog(
                onDismiss = { showAuthModal = false },
                onLogin = { cred, pass -> viewModel.login(cred, pass) },
                onRegister = { u, e, f, r, p, pass -> viewModel.register(u, e, f, r, p, pass) },
                onQuickLogin = { role -> viewModel.quickSwitchUser(role) }
            )
        }

        // Notification Center Dialog
        if (showNotificationDialog) {
            com.example.ca4.ui.screens.NotificationDialog(
                notifications = notifications,
                onDismiss = { viewModel.closeNotificationDialog() },
                onMarkRead = { id -> viewModel.markNotificationRead(id) },
                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                onNotificationClick = { event ->
                    if (event.itemId != null) {
                        val targetItem = allItems.find { it.id == event.itemId }
                        if (targetItem != null) viewModel.selectItemForDetail(targetItem)
                    }
                    viewModel.closeNotificationDialog()
                }
            )
        }
    }
}
