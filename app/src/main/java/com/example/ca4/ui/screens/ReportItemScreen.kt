3+99++-++
package com.example.ca4.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.ca4.ai.GeminiAIAnalyzer
import com.example.ca4.model.Category
import com.example.ca4.model.ItemType
import com.example.ca4.model.User
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportItemScreen(
    currentUser: User?,
    categories: List<Category>,
    onSubmitReport: (
        title: String,
        description: String,
        itemType: ItemType,
        categoryId: String,
        categoryName: String,
        location: String,
        dateString: String,
        contactInfo: String,
        imageUrl: String?
    ) -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var itemType by remember { mutableStateOf(ItemType.LOST) }
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(categories.firstOrNull()) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var location by remember { mutableStateOf("") }
    val currentDateStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var dateString by remember { mutableStateOf(currentDateStr) }
    var contactInfo by remember { mutableStateOf(currentUser?.email ?: "") }
    var description by remember { mutableStateOf("") }

    var attachedFileName by remember { mutableStateOf<String?>(null) }
    var attachedFileUri by remember { mutableStateOf<String?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCameraPhotoUri by remember { mutableStateOf<Uri?>(null) }

    var isAnalyzingWithGemini by remember { mutableStateOf(false) }
    var aiDetectedTags by remember { mutableStateOf<List<String>>(emptyList()) }
    var showAttachmentSourceModal by remember { mutableStateOf(false) }

    // Multi-Permission Request Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    // Camera TakePicture Launcher with Gemini Multimodal AI Analysis
    val cameraTakePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        try {
            if (success && pendingCameraPhotoUri != null) {
                attachedFileUri = pendingCameraPhotoUri.toString()
                attachedFileName = "Camera Photo ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}.jpg"
                try {
                    val stream = context.contentResolver.openInputStream(pendingCameraPhotoUri!!)
                    val bitmap = BitmapFactory.decodeStream(stream)
                    stream?.close()
                    if (bitmap != null) {
                        capturedBitmap = bitmap

                        // Run Gemini AI Multimodal Analysis
                        isAnalyzingWithGemini = true
                        coroutineScope.launch {
                            val geminiResult = GeminiAIAnalyzer.analyzePhoto(context, bitmap, null)
                            if (geminiResult.title.isNotBlank() && geminiResult.title != "Campus Item") {
                                title = geminiResult.title
                            }
                            if (geminiResult.description.isNotBlank()) {
                                description = geminiResult.description
                            }
                            val matchedCat = categories.find { it.name.contains(geminiResult.category, ignoreCase = true) }
                            if (matchedCat != null) {
                                selectedCategory = matchedCat
                            }
                            aiDetectedTags = listOf(geminiResult.title, geminiResult.category)
                            isAnalyzingWithGemini = false
                        }
                    }
                } catch (ex: Exception) {
                    isAnalyzingWithGemini = false
                }
            }
        } catch (e: Exception) {
            isAnalyzingWithGemini = false
        }
    }

    // Gallery Image Picker Launcher with Gemini Multimodal AI Analysis
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        try {
            if (uri != null) {
                attachedFileUri = uri.toString()
                attachedFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Attached Image"

                // Run Gemini AI Multimodal Analysis
                isAnalyzingWithGemini = true
                coroutineScope.launch {
                    val geminiResult = GeminiAIAnalyzer.analyzePhoto(context, null, uri.toString())
                    if (geminiResult.title.isNotBlank() && geminiResult.title != "Campus Item") {
                        title = geminiResult.title
                    }
                    if (geminiResult.description.isNotBlank()) {
                        description = geminiResult.description
                    }
                    val matchedCat = categories.find { it.name.contains(geminiResult.category, ignoreCase = true) }
                    if (matchedCat != null) {
                        selectedCategory = matchedCat
                    }
                    aiDetectedTags = listOf(geminiResult.title, geminiResult.category)
                    isAnalyzingWithGemini = false
                }
            }
        } catch (e: Exception) {
            isAnalyzingWithGemini = false
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Scrollable Form Fields
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Create Lost or Found Report",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Type Segmented Button
            Text(
                text = "Report Type",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = itemType == ItemType.LOST,
                    onClick = { itemType = ItemType.LOST },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("I LOST an Item")
                }

                SegmentedButton(
                    selected = itemType == ItemType.FOUND,
                    onClick = { itemType = ItemType.FOUND },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("I FOUND an Item")
                }
            }

            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Item Title *") },
                placeholder = { Text("e.g. Blue HP Laptop Bag, Black Leather Wallet") },
                leadingIcon = { Icon(Icons.Default.Title, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Category Dropdown
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedCategory?.name ?: "Select Category",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category *") },
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { categoryExpanded = !categoryExpanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name) },
                            onClick = {
                                selectedCategory = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            // Location
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Campus Location *") },
                placeholder = { Text("e.g. Central Library, LPU Punjab / Block 34") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // LPU Campus Map Pinpoint Picker & Runtime Permission Request
            com.example.ca4.ui.components.CampusMapPicker(
                selectedLocationName = location,
                selectedLat = com.example.ca4.config.EnvConfig.DEFAULT_LPU_LATITUDE,
                selectedLng = com.example.ca4.config.EnvConfig.DEFAULT_LPU_LONGITUDE,
                onLocationSelected = { locName, _, _ ->
                    location = locName
                }
            )

            // Date
            OutlinedTextField(
                value = dateString,
                onValueChange = { dateString = it },
                label = { Text("Date Lost / Found *") },
                placeholder = { Text("YYYY-MM-DD") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Contact Info
            OutlinedTextField(
                value = contactInfo,
                onValueChange = { contactInfo = it },
                label = { Text("Contact Email / Phone *") },
                placeholder = { Text("e.g. student@campus.edu or +1 555-0199") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Photo Attachment Section (Images Only)
            Text(
                text = "Attach Photo (Optional)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (attachedFileName == null && capturedBitmap == null) {
                OutlinedButton(
                    onClick = {
                        val permissionsToRequest = mutableListOf(
                            Manifest.permission.CAMERA,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                            permissionsToRequest.add(Manifest.permission.READ_MEDIA_IMAGES)
                        } else {
                            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                        }
                        permissionLauncher.launch(permissionsToRequest.toTypedArray())

                        showAttachmentSourceModal = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Item Photo (Camera / Gallery)")
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (capturedBitmap != null) {
                                Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.size(48.dp)) {
                                    Image(
                                        bitmap = capturedBitmap!!.asImageBitmap(),
                                        contentDescription = "Camera Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else {
                                Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Attached File:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text(attachedFileName ?: "Photo Attached", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }

                        IconButton(onClick = {
                            attachedFileName = null
                            attachedFileUri = null
                            capturedBitmap = null
                            aiDetectedTags = emptyList()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }

            // Gemini Multimodal AI Loading Indicator
            if (isAnalyzingWithGemini) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "🤖 Gemini AI Multimodal Analyzing Photo...",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Auto-generating item title, category & visual description...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Gemini AI Result Tags Display
            if (!isAnalyzingWithGemini && aiDetectedTags.isNotEmpty()) {
                Surface(
                    color = Color(0xFF10B981).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("🤖 Gemini AI Structured Item Analysis", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF10B981))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Item Identified: ${aiDetectedTags.joinToString(" • ")}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Detailed Description *") },
                placeholder = { Text("Describe distinctive features, contents, color, brand, condition, etc.") },
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Fixed Sticky Action Bar at Bottom
        Surface(
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            title = ""
                            location = ""
                            description = ""
                            attachedFileName = null
                            attachedFileUri = null
                            capturedBitmap = null
                            aiDetectedTags = emptyList()
                            errorMessage = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset")
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (title.isBlank() || location.isBlank() || description.isBlank() || selectedCategory == null) {
                                errorMessage = "Please fill in all required fields (*)."
                            } else {
                                errorMessage = null
                                val finalPhotoUri = when {
                                    !attachedFileUri.isNullOrBlank() -> attachedFileUri
                                    capturedBitmap != null -> saveBitmapToCacheUri(context, capturedBitmap!!)
                                    else -> null
                                }
                                val aiTagsString = if (aiDetectedTags.isNotEmpty()) "\n[AI Analysis: ${aiDetectedTags.joinToString(", ")}]" else ""
                                val attachmentNameString = if (attachedFileName != null) "\n[Attachment: $attachedFileName]" else ""
                                val finalDesc = "$description$attachmentNameString$aiTagsString"

                                onSubmitReport(
                                    title.trim(),
                                    finalDesc.trim(),
                                    itemType,
                                    selectedCategory!!.id,
                                    selectedCategory!!.name,
                                    location.trim(),
                                    dateString.trim(),
                                    contactInfo.trim(),
                                    finalPhotoUri
                                )
                                onNavigateToHome()
                            }
                        },
                        modifier = Modifier.weight(2f)
                    ) {
                        Icon(Icons.Default.Publish, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish Report", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Camera vs Gallery Photo Source Modal
    if (showAttachmentSourceModal) {
        AlertDialog(
            onDismissRequest = { showAttachmentSourceModal = false },
            title = {
                Text("Select Photo Source", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Choose how to capture or select your item photo:", style = MaterialTheme.typography.bodySmall)

                    Button(
                        onClick = {
                            showAttachmentSourceModal = false
                            try {
                                val photoFile = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
                                val photoUri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    photoFile
                                )
                                pendingCameraPhotoUri = photoUri
                                cameraTakePictureLauncher.launch(photoUri)
                            } catch (e: Exception) {
                                e.printStackTrace()
                                filePickerLauncher.launch("image/*")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Capture Photo with Camera")
                    }

                    OutlinedButton(
                        onClick = {
                            showAttachmentSourceModal = false
                            try {
                                filePickerLauncher.launch("image/*")
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pick Image from Gallery")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAttachmentSourceModal = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

fun saveBitmapToCacheUri(context: Context, bitmap: Bitmap): String? {
    return try {
        val safeBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        val file = File(context.filesDir, "photo_${System.currentTimeMillis()}.jpg")
        val stream = FileOutputStream(file)
        safeBitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        stream.flush()
        stream.close()
        Uri.fromFile(file).toString()
    } catch (e: Exception) {
        null
    }
}
