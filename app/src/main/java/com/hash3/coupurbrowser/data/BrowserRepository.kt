package com.hash3.coupurbrowser.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class BookmarkItem(val id: String, val title: String, val url: String)
data class HistoryItem(val id: String, val title: String, val url: String, val timestamp: Long)

class BrowserRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("coupur_prefs", Context.MODE_PRIVATE)
    private var userToken: String? = prefs.run { getString("token", null) }

    suspend fun loginOrRegisterDefault(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (!userToken.isNullOrEmpty()) {
            try {
                val res = Hash3Database.session(userToken!!)
                if (res.has("user_id")) return@withContext true
            } catch (_: Exception) {}
        }
        val email = "coupur_user_${android.os.Build.SERIAL.hashCode() and 0x7FFFFFFF}@browser.local"
        val password = "CoupurSecurePass123!"
        try {
            Hash3Database.register(email, password)
        } catch (_: Exception) {}
        try {
            val loginRes = Hash3Database.login(email, password)
            userToken = loginRes.get("token").asString
            prefs.edit().putString("token", userToken).apply()
            return@withContext true
        } catch (e: Exception) {
            e.printStackTrace()
        }
        false
    }

    suspend fun getBookmarks(): List<BookmarkItem> = withContext(Dispatchers.IO) {
        val token = userToken ?: return@withContext emptyList()
        try {
            val resp = Hash3Database.list(token, "coupur_bookmarks", 100, 0)
            val records = resp.getAsJsonArray("records")
            val list = mutableListOf<BookmarkItem>()
            for (el in records) {
                val obj = el.asJsonObject
                val id = obj.get("id").asString
                val data = obj.getAsJsonObject("data")
                val title = data.get("title")?.asString ?: "Untitled"
                val url = data.get("url")?.asString ?: ""
                list.add(BookmarkItem(id, title, url))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addBookmark(title: String, url: String): Boolean = withContext(Dispatchers.IO) {
        val token = userToken ?: return@withContext false
        try {
            val json = JsonObject().apply {
                addProperty("title", title)
                addProperty("url", url)
            }
            Hash3Database.create(token, "coupur_bookmarks", json)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteBookmark(id: String): Boolean = withContext(Dispatchers.IO) {
        val token = userToken ?: return@withContext false
        try {
            Hash3Database.delete(token, "coupur_bookmarks", id)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getHistory(): List<HistoryItem> = withContext(Dispatchers.IO) {
        val token = userToken ?: return@withContext emptyList()
        try {
            val resp = Hash3Database.list(token, "coupur_history", 50, 0)
            val records = resp.getAsJsonArray("records")
            val list = mutableListOf<HistoryItem>()
            for (el in records) {
                val obj = el.asJsonObject
                val id = obj.get("id").asString
                val data = obj.getAsJsonObject("data")
                val title = data.get("title")?.asString ?: "Untitled"
                val url = data.get("url")?.asString ?: ""
                val ts = data.get("timestamp")?.asLong ?: System.currentTimeMillis()
                list.add(HistoryItem(id, title, url, ts))
            }
            list.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addHistory(title: String, url: String): Boolean = withContext(Dispatchers.IO) {
        val token = userToken ?: return@withContext false
        try {
            val json = JsonObject().apply {
                addProperty("title", title)
                addProperty("url", url)
                addProperty("timestamp", System.currentTimeMillis())
            }
            Hash3Database.create(token, "coupur_history", json)
            true
        } catch (e: Exception) {
            false
        }
    }
}
