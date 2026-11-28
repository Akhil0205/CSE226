package com.example.ca4.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ca4.model.ItemStatus
import com.example.ca4.model.ItemType
import com.example.ca4.model.User
import com.example.ca4.model.UserRole
import com.example.ca4.ui.theme.StatusAcceptedBg
import com.example.ca4.ui.theme.StatusAcceptedText
import com.example.ca4.ui.theme.StatusFoundBg
import com.example.ca4.ui.theme.StatusFoundText
import com.example.ca4.ui.theme.StatusLostBg
import com.example.ca4.ui.theme.StatusLostText
import com.example.ca4.ui.theme.StatusPendingBg
import com.example.ca4.ui.theme.StatusPendingText
import com.example.ca4.ui.theme.StatusReturnedBg
import com.example.ca4.ui.theme.StatusReturnedText

@Composable
fun ItemTypeBadge(type: ItemType, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when (type) {
        ItemType.LOST -> Triple(StatusLostBg, StatusLostText, "LOST")
        ItemType.FOUND -> Triple(StatusFoundBg, StatusFoundText, "FOUND")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ItemStatusBadge(status: ItemStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when (status) {
        ItemStatus.ACTIVE -> Triple(StatusPendingBg, StatusPendingText, "ACTIVE")
        ItemStatus.CLAIMED -> Triple(StatusAcceptedBg, StatusAcceptedText, "CLAIMED")
        ItemStatus.RETURNED -> Triple(StatusReturnedBg, StatusReturnedText, "RETURNED")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun UserRoleBadge(role: UserRole) {
    val (bgColor, textColor) = when (role) {
        UserRole.ADMIN -> Pair(StatusLostBg, StatusLostText)
        UserRole.STAFF -> Pair(StatusAcceptedBg, StatusAcceptedText)
        UserRole.STUDENT -> Pair(StatusFoundBg, StatusFoundText)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = role.name,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun QuickRoleBar(
    currentUser: User?,
    onSwitchRole: (UserRole) -> Unit,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (currentUser?.role == UserRole.ADMIN) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = currentUser?.fullName ?: "Guest User",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (currentUser != null) {
                        UserRoleBadge(role = currentUser.role)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = currentUser?.role == UserRole.STUDENT,
                    onClick = { onSwitchRole(UserRole.STUDENT) },
                    label = { Text("Student", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = currentUser?.role == UserRole.ADMIN,
                    onClick = { onSwitchRole(UserRole.ADMIN) },
                    label = { Text("Admin", fontSize = 11.sp) }
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.padding(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.padding(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
