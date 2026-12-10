package com.hash3.decembermining2026.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.io.IOException

object Hash3Database {
    private val client = OkHttpClient()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    private suspend fun call(method: String, action: String, token: String? = null, collection: String? = null, id: String? = null, body: JsonObject? = null, limit: Int = 50, offset: Int = 0): JsonObject = withContext(Dispatchers.IO) {
        var url = Hash3Config.BASE_URL + "?action=" + action
        if (collection != null) url += "&collection=" + URLEncoder.encode(collection, "UTF-8")
        if (id != null) url += "&id=" + URLEncoder.encode(id, "UTF-8")
        if (method == "GET") url += "&limit=" + limit + "&offset=" + offset
        val builder = Request.Builder().url(url)
        if (token != null) builder.header("Authorization", "Bearer " + token)
        val requestBody = (body ?: JsonObject()).toString().toRequestBody(jsonType)
        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post(requestBody)
            "PATCH" -> builder.patch(requestBody)
            "DELETE" -> builder.delete()
            else -> throw IOException("Unsupported request")
        }
        client.newCall(builder.build()).execute().use { response ->
            val payload = JsonParser.parseString(response.body?.string() ?: "{}").asJsonObject
            if (!response.isSuccessful) throw IOException(payload.get("error")?.asString ?: "Request failed")
            payload
        }
    }

    suspend fun login(email: String, password: String): JsonObject = call("POST", "login", body = JsonObject().apply { addProperty("email", email); addProperty("password", password) })
    suspend fun register(email: String, password: String): JsonObject = call("POST", "signup", body = JsonObject().apply { addProperty("email", email); addProperty("password", password) })
    suspend fun resetPassword(email: String): JsonObject = call("POST", "password_reset", body = JsonObject().apply { addProperty("email", email) })
    suspend fun session(token: String): JsonObject = call("POST", "session", token)
    suspend fun logout(token: String): JsonObject = call("POST", "logout", token)
    suspend fun list(token: String, collection: String, limit: Int = 50, offset: Int = 0): JsonObject = call("GET", "records", token, collection, limit = limit, offset = offset)
    suspend fun get(token: String, collection: String, id: String): JsonObject = call("GET", "records", token, collection, id)
    suspend fun create(token: String, collection: String, data: JsonObject): JsonObject = call("POST", "records", token, collection, body = JsonObject().apply { add("data", data) })
    suspend fun update(token: String, collection: String, id: String, data: JsonObject): JsonObject = call("PATCH", "records", token, collection, id, JsonObject().apply { add("data", data) })
    suspend fun delete(token: String, collection: String, id: String): JsonObject = call("DELETE", "records", token, collection, id)
}
