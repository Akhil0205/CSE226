package com.example.ca4.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ca4.model.ItemReport
import com.example.ca4.model.ItemType
import com.example.ca4.model.User

@Composable
fun SubmitClaimDialog(
    item: ItemReport,
    currentUser: User?,
    onDismiss: () -> Unit,
    onSubmitClaim: (contact: String, message: String) -> Unit
) {
    var contact by remember { mutableStateOf(currentUser?.email ?: "") }
    var message by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val isFoundReport = item.itemType == ItemType.FOUND

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isFoundReport) "Submit Claim Request" else "Respond to Lost Item Report",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isFoundReport) "Claiming found item: \"${item.title}\"" else "I have found this lost item: \"${item.title}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text("Your Contact Info *") },
                    placeholder = { Text("Email address or Phone number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(if (isFoundReport) "Proof of Ownership / Details *" else "Where you found it / Match details *") },
                    placeholder = {
                        Text(
                            if (isFoundReport)
                                "Describe unique markings, contents, or features proving this found item belongs to you."
                            else
                                "Describe where & when you found this item, its current location, or condition so the owner can verify."
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (contact.isBlank() || message.isBlank()) {
                        errorMsg = "Please fill in all fields."
                    } else {
                        errorMsg = null
                        onSubmitClaim(contact.trim(), message.trim())
                    }
                }
            ) {
                Text(if (isFoundReport) "Submit Ownership Claim" else "Send Found Response & Open Chat")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
