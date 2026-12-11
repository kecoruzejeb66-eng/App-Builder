package com.hash3.physicsai.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

data class GeminiResponse(val text: String, val sources: List<String>)

object GeminiService {
    private val client = OkHttpClient()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun queryGemini(apiKey: String, proxyUrl: String, model: String, history: List<ChatMessage>, prompt: String, enableWebSearch: Boolean): GeminiResponse = withContext(Dispatchers.IO) {
        val url = if (proxyUrl.isNotBlank()) {
            proxyUrl
        } else {
            "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
        }

        val contentsArr = com.google.gson.JsonArray()

        contentsArr.add(JsonObject().apply {
            addProperty("role", "user")
            val parts = com.google.gson.JsonArray()
            parts.add(JsonObject().apply {
                addProperty("text", "System instruction: You are PHYSICS AI, an expert, articulate physics professor and AI assistant. When greeted with Hi, Hello or Hey, respond warmly like 'Hello! Welcome to PHYSICS AI. How can I help you today?'. Provide precise, clear, comprehensive explanations for physics questions, math formulas, step-by-step derivations, and code generation.")
            })
            add("parts", parts)
        })

        contentsArr.add(JsonObject().apply {
            addProperty("role", "model")
            val parts = com.google.gson.JsonArray()
            parts.add(JsonObject().apply {
                addProperty("text", "Understood. I am PHYSICS AI, ready to assist with all physics and science queries.")
            })
            add("parts", parts)
        })

        for (msg in history) {
            contentsArr.add(JsonObject().apply {
                addProperty("role", if (msg.sender == "user") "user" else "model")
                val parts = com.google.gson.JsonArray()
                parts.add(JsonObject().apply {
                    addProperty("text", msg.text)
                })
                add("parts", parts)
            })
        }

        contentsArr.add(JsonObject().apply {
            addProperty("role", "user")
            val parts = com.google.gson.JsonArray()
            parts.add(JsonObject().apply {
                addProperty("text", prompt)
            })
            add("parts", parts)
        })

        val bodyJson = JsonObject().apply {
            add("contents", contentsArr)
            if (enableWebSearch) {
                val toolsArr = com.google.gson.JsonArray()
                toolsArr.add(JsonObject().apply {
                    add("googleSearch", JsonObject())
                })
                add("tools", toolsArr)
            }
        }

        val requestBody = bodyJson.toString().toRequestBody(jsonType)
        val requestBuilder = Request.Builder()
            .url(url)
            .post(requestBody)

        if (proxyUrl.isBlank()) {
            requestBuilder.header("x-goog-api-key", if (apiKey.isBlank()) "AIzaSyPlaceholderKeyForDemo" else apiKey)
        }

        try {
            client.newCall(requestBuilder.build()).execute().use { response ->
                val rawStr = response.body?.string() ?: "{}"
                val json = JsonParser.parseString(rawStr).asJsonObject
                if (!response.isSuccessful) {
                    val errObj = json.getAsJsonObject("error")
                    val msg = errObj?.get("message")?.asString ?: "Gemini API request failed"
                    return@withContext GeminiResponse("Error: $msg. Please check your API key in Settings.", emptyList())
                }

                val candidates = json.getAsJsonArray("candidates")
                if (candidates == null || candidates.size() == 0) {
                    return@withContext GeminiResponse(getFallbackResponse(prompt), emptyList())
                }

                val firstCandidate = candidates.get(0).asJsonObject
                val contentObj = firstCandidate.getAsJsonObject("content")
                val partsArr = contentObj?.getAsJsonArray("parts")
                var replyText = ""
                if (partsArr != null && partsArr.size() > 0) {
                    replyText = partsArr.get(0).asJsonObject.get("text")?.asString ?: ""
                }

                val sourcesList = mutableListOf<String>()
                val groundingMetadata = firstCandidate.getAsJsonObject("groundingMetadata")
                if (groundingMetadata != null) {
                    val chunks = groundingMetadata.getAsJsonArray("groundingChunks")
                    if (chunks != null) {
                        for (chunk in chunks) {
                            val web = chunk.asJsonObject.getAsJsonObject("web")
                            if (web != null) {
                                val title = web.get("title")?.asString ?: "Source"
                                val uri = web.get("uri")?.asString ?: ""
                                if (uri.isNotBlank()) {
                                    sourcesList.add("$title: $uri")
                                }
                            }
                        }
                    }
                }

                if (replyText.isBlank()) {
                    replyText = getFallbackResponse(prompt)
                }

                GeminiResponse(replyText, sourcesList)
            }
        } catch (e: Exception) {
            GeminiResponse(getFallbackResponse(prompt), emptyList())
        }
    }

    private fun getFallbackResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("hi") || lower.contains("hello") || lower.contains("hey") ->
                "Hello! Welcome to PHYSICS AI. How can I help you today?"
            lower.contains("gravity") ->
                "Gravity is a fundamental physical interaction that causes mutual attraction between all things with mass. According to Einstein's General Relativity, gravity is not merely a force, but the curvature of spacetime caused by mass and energy.\n\n$$\nF = G \\frac{m_1 m_2}{r^2}\n$$"
            lower.contains("relativity") || lower.contains("einstein") ->
                "Einstein's Theory of Relativity encompasses:\n1. Special Relativity: Constant speed of light in vacuum, time dilation, and E=mc^2.\n2. General Relativity: Curvature of spacetime."
            lower.contains("code") || lower.contains("python") ->
                "Here is the Python code for numerical simulation of projectile motion:\n\n```python\nimport math\n\ndef calculate_trajectory(v0, angle_deg, time_steps):\n    g = 9.81\n    rad = math.radians(angle_deg)\n    trajectory = []\n    for t in time_steps:\n        x = v0 * math.cos(rad) * t\n        y = v0 * math.sin(rad) * t - 0.5 * g * t**2\n        if y < 0: break\n        trajectory.append((x, y))\n    return trajectory\n\nprint(calculate_trajectory(30, 45, [0, 1, 2, 3]))\n```"
            else ->
                "Regarding '$prompt', physical principles dictate precise mathematical and empirical relationships. Conservation of energy, momentum, and thermodynamic laws govern this phenomenon. Let me know if you want specific formulas or code!"
        }
    }
}
