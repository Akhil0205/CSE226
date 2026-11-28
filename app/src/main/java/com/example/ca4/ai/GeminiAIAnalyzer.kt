package com.example.ca4.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class GeminiAnalysisResult(
    val title: String,
    val category: String,
    val description: String
)

object GeminiAIAnalyzer {

    private const val API_KEY = "AQ.Ab8RN6K41MxVj_Wj6g72f2nS30fCJ5tmamsdffKbrbJg1Hi3zw"

    // Automatically tries the next model if one is busy or experiencing high demand:
    private val MODELS = listOf(
        "gemini-3.6-flash",
        "gemini-4-hydrogen",
        "gemini-3.8-flash",
        "gemini-4-hydrogen"
    )

    // Cache to prevent duplicate API calls when tapping Scan twice on the same photo:
    private var lastPhotoKey: String? = null
    private var lastCachedResult: GeminiAnalysisResult? = null

    suspend fun analyzePhoto(
        context: Context,
        bitmap: Bitmap?,
        uriString: String?
    ): GeminiAnalysisResult = withContext(Dispatchers.IO) {
        val loadedBitmap = bitmap ?: loadBitmapFromUri(context, uriString)
        ?: return@withContext GeminiAnalysisResult(
            title = "Image Load Error",
            category = "Other Belongings",
            description = "Could not load the selected photo."
        )

        val scaledBitmap = scaleDownBitmap(loadedBitmap, maxDimension = 512)
        val base64Image = bitmapToBase64(scaledBitmap)

        if (base64Image == lastPhotoKey && lastCachedResult != null) {
            return@withContext lastCachedResult!!
        }

        val prompt = """
            Identify the lost-and-found object being held or displayed in this photo (such as a book, electronics, bottle, or accessory).
            Completely ignore any human hands, fingers, or background surfaces holding the item.
            Read any visible book titles, text, or logos on the object.
            Pick the best matching category from: Bags & Wallets, Books & Notes, Clothing & Accessories, Electronics, Keys & Cards, Other Belongings, Sports & Fitness.
            Reply ONLY with a valid JSON object using exact keys: "title", "category", "description".
        """.trimIndent()

        var lastError = "Service temporarily busy"

        for (modelName in MODELS) {
            try {
                val urlString = Uri.Builder()
                    .scheme("https")
                    .authority("generativelanguage.googleapis.com")
                    .appendEncodedPath("v1beta/models/" + modelName + ":generateContent")
                    .appendQueryParameter("key", API_KEY)
                    .build()
                    .toString()

                val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    doOutput = true
                    connectTimeout = 60000
                    readTimeout = 60000
                }

                val requestBody = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", prompt))
                                put(JSONObject().put("inline_data", JSONObject().apply {
                                    put("mime_type", "image/jpeg")
                                    put("data", base64Image)
                                }))
                            })
                        })
                    })
                    put("generationConfig", JSONObject().apply {
                        put("responseMimeType", "application/json")
                    })
                }

                connection.outputStream.use { os ->
                    os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode
                val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
                val responseText = stream.bufferedReader().use { it.readText() }

                if (responseCode !in 200..299) {
                    lastError = try {
                        JSONObject(responseText).optJSONObject("error")?.optString("message") ?: responseText
                    } catch (_: Exception) {
                        responseText
                    }
                    Log.w("GeminiAIAnalyzer", "Model \$modelName failed (responseCode): lastError")
                    Thread.sleep(2000)
                    continue // Immediately try the next model in the list!
                }

                val generatedText = JSONObject(responseText)
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                val resultJson = JSONObject(generatedText)
                val itemTitle = resultJson.optString("title", "Unknown Item").trim()
                val itemCategory = resultJson.optString("category", "Other Belongings").trim()
                val itemDesc = resultJson.optString("description", "").trim()

                val successResult = GeminiAnalysisResult(
                    title = itemTitle.ifBlank { "Unknown Item" },
                    category = itemCategory.ifBlank { "Other Belongings" },
                    description = itemDesc.ifBlank { "Identified $itemTitle." }
                )
                lastPhotoKey = base64Image
                lastCachedResult = successResult
                return@withContext successResult
            } catch (e: Exception) {
                lastError = e.localizedMessage ?: "Network timeout"
                Log.w("GeminiAIAnalyzer", "Model $modelName exception: $lastError")
                continue // Immediately try the next model in the list!
            }
        }

        GeminiAnalysisResult(
            title = "AI Error",
            category = "Other Belongings",
            description = lastError
        )
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    private fun scaleDownBitmap(bitmap: Bitmap, maxDimension: Int = 512): Bitmap {
        val softwareBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }

        val width = softwareBitmap.width
        val height = softwareBitmap.height
        if (width <= maxDimension && height <= maxDimension) return softwareBitmap

        val aspectRatio = width.toFloat() / height.toFloat()
        val targetWidth = if (width >= height) maxDimension else (maxDimension * aspectRatio).toInt().coerceAtLeast(1)
        val targetHeight = if (width >= height) (maxDimension / aspectRatio).toInt().coerceAtLeast(1) else maxDimension

        return Bitmap.createScaledBitmap(softwareBitmap, targetWidth, targetHeight, true)
    }

    private fun loadBitmapFromUri(context: Context, uriString: String?): Bitmap? {
        if (uriString.isNullOrBlank()) return null
        return try {
            context.contentResolver.openInputStream(Uri.parse(uriString))?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (e: Exception) {
            null
        }
    }
}