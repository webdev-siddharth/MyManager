package com.core2studio.mymanager.data.storage

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Calls the Cloudflare Worker that removes Cloudinary assets using the API
 * secret. The app only sends its Firebase ID token and asset IDs; all signing
 * happens server-side.
 */
class CloudCleanupClient(private val baseUrl: String) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun deleteUserAssets(idToken: String): Result<Int> =
        post("/delete-user-assets", idToken, null)

    suspend fun deleteAssets(idToken: String, publicIds: List<String>): Result<Int> {
        if (publicIds.isEmpty()) return Result.success(0)
        val body = JSONObject().put("publicIds", JSONArray(publicIds))
        return post("/delete-assets", idToken, body)
    }

    private suspend fun post(
        path: String,
        idToken: String,
        body: JSONObject?
    ): Result<Int> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Cleanup service is not configured")
            )
        }

        try {
            val request = Request.Builder()
                .url(baseUrl.trimEnd('/') + path)
                .header("Authorization", "Bearer $idToken")
                .post((body?.toString() ?: "{}").toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        RuntimeException("Cleanup failed: ${response.code} $responseBody")
                    )
                }
                val deleted = JSONObject(responseBody).optInt("deleted", 0)
                Result.success(deleted)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Cleanup request failed", e)
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "CloudCleanupClient"
    }
}
