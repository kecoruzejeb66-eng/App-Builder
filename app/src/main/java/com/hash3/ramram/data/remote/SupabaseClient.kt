package com.hash3.ramram.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.hash3.ramram.data.Config
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

object SupabaseClient {
    private val client = OkHttpClient()
    private val gson = Gson()
    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

    suspend fun uploadPhotoFile(file: File, remoteFileName: String): String? = withContext(Dispatchers.IO) {
        if (!Config.isConfigured()) return@withContext null
        try {
            val uploadUrl = "${Config.SUPABASE_URL}/storage/v1/object/photos/$remoteFileName"
            val requestBody = file.asRequestBody("image/*".toMediaType())

            val request = Request.Builder()
                .url(uploadUrl)
                .header("apikey", Config.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer ${Config.SUPABASE_ANON_KEY}")
                .header("x-upsert", "true")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    return@withContext "${Config.SUPABASE_URL}/storage/v1/object/public/photos/$remoteFileName"
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }

    suspend fun savePhotoMetadata(id: String, title: String, remoteUrl: String, album: String, size: Long): Boolean = withContext(Dispatchers.IO) {
        if (!Config.isConfigured()) return@withContext false
        try {
            val url = "${Config.SUPABASE_URL}/rest/v1/photos"
            val bodyJson = JsonObject().apply {
                addProperty("id", id)
                addProperty("title", title)
                addProperty("photo_url", remoteUrl)
                addProperty("album_name", album)
                addProperty("file_size", size)
            }
            val request = Request.Builder()
                .url(url)
                .header("apikey", Config.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer ${Config.SUPABASE_ANON_KEY}")
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .post(bodyJson.toString().toRequestBody(JSON_MEDIA))
                .build()

            client.newCall(request).execute().use { response ->
                return@withContext response.isSuccessful
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext false
    }
}
