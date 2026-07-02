package com.example.skillswaps.ImageBackend

import android.content.ContentResolver
import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Handles image upload to Cloudinary and saving the URL to Firestore.
 * Optimized: reuses OkHttpClient instance, merged duplicate upload methods into one.
 */
class ImageHandler {

    companion object {
        private const val TAG = "ImageHandler"
        private const val CLOUD_NAME = "dlsw9mhhq"
        private const val UPLOAD_PRESET = "SkillSwap"

        // Reuse a single OkHttpClient instance
        private val client: OkHttpClient by lazy { OkHttpClient() }
    }

    /**
     * Uploads an image to Cloudinary and updates the imageUrl field in the specified Firestore collection.
     *
     * @param uri            The image Uri to upload.
     * @param documentId     The Firestore document ID to update.
     * @param contentResolver The content resolver for reading the image bytes.
     * @param collection     The Firestore collection to update (defaults to "data").
     * @param onSuccess      Called on successful upload and Firestore update.
     * @param onFailure      Called with an error message on failure.
     */
    suspend fun uploadImageToCloudinaryAndSave(
        uri: Uri,
        documentId: String,
        contentResolver: ContentResolver,
        collection: String = "data",
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        // Build the Cloudinary upload URL
        val url = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"

        // Read all bytes from the Uri
        val imageBytes: ByteArray? = try {
            contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read image bytes: ${e.localizedMessage}", e)
            withContext(Dispatchers.Main) {
                onFailure("Failed to read image data: ${e.localizedMessage}")
            }
            return
        }

        if (imageBytes == null) {
            Log.e(TAG, "ImageByteArray was null after reading Uri")
            withContext(Dispatchers.Main) {
                onFailure("Could not load image data")
            }
            return
        }

        // Build a multipart/form-data request body
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                name = "file",
                filename = "upload.jpg",
                body = imageBytes.toRequestBody("image/*".toMediaTypeOrNull())
            )
            .addFormDataPart("upload_preset", UPLOAD_PRESET)
            .build()

        // Perform the HTTP request on the IO dispatcher
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (!response.isSuccessful || responseBody == null) {
                    Log.e(TAG, "Cloudinary upload failed: HTTP ${response.code}, message=${response.message}")
                    withContext(Dispatchers.Main) {
                        onFailure("Cloudinary upload failed: ${response.message}")
                    }
                    return@withContext
                }

                // Parse the returned JSON for "secure_url"
                val imageUrl = Regex("\"secure_url\":\"(.*?)\"")
                    .find(responseBody)
                    ?.groupValues
                    ?.get(1)

                if (imageUrl.isNullOrEmpty()) {
                    Log.e(TAG, "Could not extract secure_url from Cloudinary response: $responseBody")
                    withContext(Dispatchers.Main) {
                        onFailure("Failed to parse image URL from Cloudinary")
                    }
                    return@withContext
                }

                Log.d(TAG, "Cloudinary upload succeeded: $imageUrl")

                // Update Firestore
                try {
                    FirebaseFirestore.getInstance()
                        .collection(collection)
                        .document(documentId)
                        .update("imageUrl", imageUrl)
                        .await()

                    Log.d(TAG, "Firestore update succeeded: $collection/$documentId ← imageUrl=$imageUrl")

                    withContext(Dispatchers.Main) {
                        onSuccess()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Firestore update failed: ${e.localizedMessage}", e)
                    withContext(Dispatchers.Main) {
                        onFailure("Failed to save image URL in Firestore: ${e.localizedMessage}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Network/API error during Cloudinary upload: ${e.localizedMessage}", e)
                withContext(Dispatchers.Main) {
                    onFailure("Network error: ${e.localizedMessage}")
                }
            }
        }
    }

    // ─── Backward-compatible wrappers ─────────────────────

    /**
     * Upload for user profile images (collection = "data").
     */
    suspend fun uploadImageToCloudinaryAndSaveToFirestore(
        uri: Uri,
        userId: String,
        contentResolver: ContentResolver,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) = uploadImageToCloudinaryAndSave(uri, userId, contentResolver, "data", onSuccess, onFailure)

    /**
     * Upload for community post images (collection = "communityPosts").
     */
    suspend fun uploadImageToCloudinaryAndSaveToFirestore2(
        uri: Uri,
        userId: String,
        contentResolver: ContentResolver,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) = uploadImageToCloudinaryAndSave(uri, userId, contentResolver, "communityPosts", onSuccess, onFailure)
}
