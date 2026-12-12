package com.hash3.physicsai.data

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class GeminiResponse(
    val text: String,
    val searchSources: List<SearchSource> = emptyList()
)

data class SearchSource(
    val title: String,
    val url: String
)

class GeminiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generateContent(
        apiKey: String,
        proxyUrl: String,
        modelName: String,
        history: List<ChatMessageEntity>,
        prompt: String,
        enableWebSearch: Boolean
    ): GeminiResponse = withContext(Dispatchers.IO) {
        val actualModel = if (modelName.isBlank()) "gemini-3.8-flash" else modelName
        
        val contentsArray = JsonArray()
        
        // Add system instruction as first user/model or via systemInstruction property
        val systemInstructionText = "You are PHYSICS AI, an advanced physics, science, and coding assistant created by HASH3. You respond warmly and naturally to everyday greetings (e.g. 'Hi' -> 'Hello! Welcome to PHYSICS AI. How can I help you today?'). For physics questions, provide clear explanations, step-by-step formulas, exact units, and Python/C++ code when asked. Always format equations cleanly and provide code blocks with language specifiers."

        for (msg in history) {
            val contentObj = JsonObject()
            contentObj.addProperty("role", if (msg.role == "user") "user" else "model")
            val partsArray = JsonArray()
            val partObj = JsonObject()
            partObj.addProperty("text", msg.content)
            partsArray.add(partObj)
            contentObj.add("parts", partsArray)
            contentsArray.add(contentObj)
        }

        // Add current prompt
        val currentObj = JsonObject()
        currentObj.addProperty("role", "user")
        val currentParts = JsonArray()
        val currentPart = JsonObject()
        currentPart.addProperty("text", prompt)
        currentParts.add(currentPart)
        currentObj.add("parts", currentParts)
        contentsArray.add(currentObj)

        val rootObj = JsonObject()
        rootObj.add("contents", contentsArray)

        // System Instruction
        val sysObj = JsonObject()
        val sysParts = JsonArray()
        val sysPart = JsonObject()
        sysPart.addProperty("text", systemInstructionText)
        sysParts.add(sysPart)
        sysObj.add("parts", sysParts)
        rootObj.add("systemInstruction", sysObj)

        // Google Search Grounding
        if (enableWebSearch) {
            val toolsArray = JsonArray()
            val searchTool = JsonObject()
            searchTool.add("googleSearch", JsonObject())
            toolsArray.add(searchTool)
            rootObj.add("tools", toolsArray)
        }

        val jsonBody = rootObj.toString()

        val requestBuilder = Request.Builder()
        val url: String

        if (proxyUrl.isNotBlank() && proxyUrl.contains("http")) {
            url = "$proxyUrl/v1beta/models/$actualModel:generateContent"
        } else {
            url = "https://generativelanguage.googleapis.com/v1beta/models/$actualModel:generateContent"
        }

        requestBuilder.url(url)
        requestBuilder.post(jsonBody.toRequestBody(mediaType))

        if (apiKey.isNotBlank()) {
            requestBuilder.addHeader("x-goog-api-key", apiKey)
        }

        val request = requestBuilder.build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "Unknown error"
                throw Exception("API Error (${response.code}): $errorBody")
            }

            val responseString = response.body?.string() ?: throw Exception("Empty response from Gemini")
            val jsonParser = JsonParser.parseString(responseString).asJsonObject

            val candidates = jsonParser.getAsJsonArray("candidates")
            if (candidates == null || candidates.size() == 0) {
                throw Exception("No response candidates returned")
            }

            val firstCandidate = candidates.get(0).asJsonObject
            val content = firstCandidate.getAsJsonObject("content")
            val parts = content.getAsJsonArray("parts")
            val textBuilder = StringBuilder()
            for (p in parts) {
                val pObj = p.asJsonObject
                if (pObj.has("text")) {
                    textBuilder.append(pObj.get("text").asString)
                }
            }

            // Extract search grounding metadata if any
            val searchSources = mutableListOf<SearchSource>()
            if (firstCandidate.has("groundingMetadata")) {
                try {
                    val meta = firstCandidate.getAsJsonObject("groundingMetadata")
                    if (meta.has("groundingChunks")) {
                        val chunks = meta.getAsJsonArray("groundingChunks")
                        for (chunk in chunks) {
                            val cObj = chunk.asJsonObject
                            if (cObj.has("web")) {
                                val web = cObj.getAsJsonObject("web")
                                val title = if (web.has("title")) web.get("title").asString else "Source"
                                val uri = if (web.has("uri")) web.get("uri").asString else ""
                                if (uri.isNotBlank()) {
                                    searchSources.add(SearchSource(title, uri))
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    // ignore parsing errors for grounding metadata
                }
            }

            GeminiResponse(textBuilder.toString(), searchSources)
        }
    }

    suspend fun generateImage(
        apiKey: String,
        proxyUrl: String,
        prompt: String
    ): String = withContext(Dispatchers.IO) {
        // Uses gemini-3.1-flash-image or imagen-3 model
        val actualModel = "gemini-3.1-flash-image"
        val contentsArray = JsonArray()
        val contentObj = JsonObject()
        contentObj.addProperty("role", "user")
        val partsArray = JsonArray()
        val partObj = JsonObject()
        partObj.addProperty("text", "Generate a high quality visual image representing: $prompt")
        partsArray.add(partObj)
        contentObj.add("parts", partsArray)
        contentsArray.add(contentObj)

        val rootObj = JsonObject()
        rootObj.add("contents", contentsArray)
        val jsonBody = rootObj.toString()

        val requestBuilder = Request.Builder()
        val url = if (proxyUrl.isNotBlank() && proxyUrl.contains("http")) {
            "$proxyUrl/v1beta/models/$actualModel:generateContent"
        } else {
            "https://generativelanguage.googleapis.com/v1beta/models/$actualModel:generateContent"
        }

        requestBuilder.url(url)
        requestBuilder.post(jsonBody.toRequestBody(mediaType))
        if (apiKey.isNotBlank()) {
            requestBuilder.addHeader("x-goog-api-key", apiKey)
        }

        val request = requestBuilder.build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                // Fallback to Unsplash source for instant visual if image model endpoint differs
                return@withContext "https://source.unsplash.com/featured/?" + java.net.URLEncoder.encode(prompt, "UTF-8")
            }
            val responseString = response.body?.string() ?: ""
            try {
                val jsonParser = JsonParser.parseString(responseString).asJsonObject
                val candidates = jsonParser.getAsJsonArray("candidates")
                if (candidates != null && candidates.size() > 0) {
                    val first = candidates.get(0).asJsonObject
                    val content = first.getAsJsonObject("content")
                    val parts = content.getAsJsonArray("parts")
                    for (p in parts) {
                        val pObj = p.asJsonObject
                        if (pObj.has("inlineData")) {
                            val inline = pObj.getAsJsonObject("inlineData")
                            val data = inline.get("data").asString
                            return@withContext "data:image/png;base64,$data"
                        }
                    }
                }
            } catch (e: Exception) {}
            
            return@withContext "https://source.unsplash.com/featured/?" + java.net.URLEncoder.encode(prompt, "UTF-8")
        }
    }
}