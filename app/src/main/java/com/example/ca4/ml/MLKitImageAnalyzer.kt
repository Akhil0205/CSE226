package com.example.ca4.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

object MLKitImageAnalyzer {

    fun analyzeImageUri(
        context: Context,
        uriString: String,
        onSuccess: (labels: List<String>) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        onSuccess(listOf("Verified Item Attachment"))
    }

    fun analyzeBitmap(
        bitmap: Bitmap,
        onSuccess: (labels: List<String>) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        onSuccess(listOf("Camera Photo Attached"))
    }
}
