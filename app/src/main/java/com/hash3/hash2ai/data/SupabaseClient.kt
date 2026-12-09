package com.hash3.hash2ai.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class SupabaseClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    suspend fun restGet(path: String, token: String? = null): String? = withContext(Dispatchers.IO) {
        try {
            val url = "${Config.SUPABASE_URL}/rest/v1/$path"
            val builder = Request.Builder()
                .url(url)
                .header("apikey", Config.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer ${token ?: Config.SUPABASE_ANON_KEY}")

            val request = builder.get().build()
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                return@withContext response.body?.string()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }

    suspend fun restPost(path: String, jsonBody: String, token: String? = null): String? = withContext(Dispatchers.IO) {
        try {
            val url = "${Config.SUPABASE_URL}/rest/v1/$path"
            val body = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
            val builder = Request.Builder()
                .url(url)
                .header("apikey", Config.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer ${token ?: Config.SUPABASE_ANON_KEY}")
                .header("Prefer", "return=representation")

            val request = builder.post(body).build()
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                return@withContext response.body?.string()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }
}