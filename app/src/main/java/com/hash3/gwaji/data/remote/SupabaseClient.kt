package com.hash3.gwaji.data.remote

import com.google.gson.Gson
import com.hash3.gwaji.data.Config
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class SupabaseClient {
    private val client = OkHttpClient()
    private val gson = Gson()
    private val JSON = "application/json; charset=utf-8".toMediaType()

    private var authToken: String? = null

    fun setAuthToken(token: String?) {
        this.authToken = token
    }

    suspend fun get(path: String): String = suspendCoroutine { cont ->
        val url = "${Config.SUPABASE_URL}$path"
        val requestBuilder = Request.Builder()
            .url(url)
            .addHeader("apikey", Config.SUPABASE_ANON_KEY)
            .addHeader("Content-Type", "application/json")

        authToken?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        } ?: run {
            requestBuilder.addHeader("Authorization", "Bearer ${Config.SUPABASE_ANON_KEY}")
        }

        client.newCall(requestBuilder.build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                cont.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    cont.resume(body)
                } else {
                    cont.resumeWithException(Exception("Error ${response.code}: $body"))
                }
            }
        })
    }

    suspend fun post(path: String, jsonBody: String): String = suspendCoroutine { cont ->
        val url = "${Config.SUPABASE_URL}$path"
        val body = jsonBody.toRequestBody(JSON)
        val requestBuilder = Request.Builder()
            .url(url)
            .post(body)
            .addHeader("apikey", Config.SUPABASE_ANON_KEY)
            .addHeader("Content-Type", "application/json")

        authToken?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        } ?: run {
            requestBuilder.addHeader("Authorization", "Bearer ${Config.SUPABASE_ANON_KEY}")
        }

        client.newCall(requestBuilder.build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                cont.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                val resBody = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    cont.resume(resBody)
                } else {
                    cont.resumeWithException(Exception("Error ${response.code}: $resBody"))
                }
            }
        })
    }
}
