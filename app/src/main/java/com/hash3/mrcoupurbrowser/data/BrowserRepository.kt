package com.hash3.mrcoupurbrowser.data

import com.google.gson.JsonObject
import com.hash3.mrcoupurbrowser.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object BrowserRepository {

    suspend fun loadTabs(token: String?): List<TabItem> = withContext(Dispatchers.IO) {
        if (token.isNullOrEmpty()) return@withContext getDefaultTabs()
        try {
            val res = Hash3Database.list(token, "browser_tabs", 50, 0)
            val records = res.getAsJsonArray("records")
            if (records != null && records.size() > 0) {
                records.map { el ->
                    val obj = el.asJsonObject.getAsJsonObject("data")
                    TabItem(
                        id = el.asJsonObject.get("id").asString,
                        title = obj.get("title")?.asString ?: "New Tab",
                        url = obj.get("url")?.asString ?: "",
                        isIncognito = obj.get("isIncognito")?.asBoolean ?: false,
                        groupName = obj.get("groupName")?.takeIf { !it.isJsonNull }?.asString,
                        faviconLetter = obj.get("faviconLetter")?.asString ?: "B"
                    )
                }
            } else {
                getDefaultTabs()
            }
        } catch (e: Exception) {
            getDefaultTabs()
        }
    }

    suspend fun saveTab(token: String?, tab: TabItem) = withContext(Dispatchers.IO) {
        if (token.isNullOrEmpty()) return@withContext
        try {
            val data = JsonObject().apply {
                addProperty("title", tab.title)
                addProperty("url", tab.url)
                addProperty("isIncognito", tab.isIncognito)
                addProperty("groupName", tab.groupName ?: "")
                addProperty("faviconLetter", tab.faviconLetter)
            }
            Hash3Database.create(token, "browser_tabs", data)
        } catch (_: Exception) {}
    }

    suspend fun deleteTabRemote(token: String?, id: String) = withContext(Dispatchers.IO) {
        if (token.isNullOrEmpty()) return@withContext
        try {
            Hash3Database.delete(token, "browser_tabs", id)
        } catch (_: Exception) {}
    }

    fun getDefaultTabs(): List<TabItem> = listOf(
        TabItem("1", "Banana Comp - Crypto Staking", "https://onlyfaucet.com", false, "Research", "B"),
        TabItem("2", "AI Overview / GitHub Tokens", "https://github.com/login", false, "Research", "G"),
        TabItem("3", "Your profile - GitHub", "https://github.com/settings/profile", false, "Research", "G"),
        TabItem("4", "API keys & Endpoints", "https://duckduckgo.com/?q=api+keys", false, "Dev", "D"),
        TabItem("5", "New tab", "", false, null, "N")
    )

    suspend fun loadBookmarks(token: String?): List<BookmarkItem> = withContext(Dispatchers.IO) {
        val defaults = listOf(
            BookmarkItem("b1", "GitHub", "https://github.com", "Mobile bookmarks"),
            BookmarkItem("b2", "DuckDuckGo", "https://duckduckgo.com", "Mobile bookmarks"),
            BookmarkItem("b3", "Bing Search", "https://bing.com", "Mobile bookmarks"),
            BookmarkItem("b4", "OnlyFaucet", "https://onlyfaucet.com", "Mobile bookmarks")
        )
        if (token.isNullOrEmpty()) return@withContext defaults
        try {
            val res = Hash3Database.list(token, "browser_bookmarks", 50, 0)
            val records = res.getAsJsonArray("records")
            if (records != null && records.size() > 0) {
                records.map { el ->
                    val obj = el.asJsonObject.getAsJsonObject("data")
                    BookmarkItem(
                        id = el.asJsonObject.get("id").asString,
                        title = obj.get("title").asString,
                        url = obj.get("url").asString,
                        folder = obj.get("folder")?.asString ?: "Mobile bookmarks"
                    )
                }
            } else defaults
        } catch (e: Exception) {
            defaults
        }
    }

    suspend fun addBookmarkRemote(token: String?, item: BookmarkItem) = withContext(Dispatchers.IO) {
        if (token.isNullOrEmpty()) return@withContext
        try {
            val data = JsonObject().apply {
                addProperty("title", item.title)
                addProperty("url", item.url)
                addProperty("folder", item.folder)
            }
            Hash3Database.create(token, "browser_bookmarks", data)
        } catch (_: Exception) {}
    }

    suspend fun loadHistory(token: String?): List<HistoryItem> = withContext(Dispatchers.IO) {
        val defaults = listOf(
            HistoryItem("h1", "Google Search - Jetpack Compose", "https://www.google.com/search?q=Jetpack+Compose"),
            HistoryItem("h2", "GitHub Explore", "https://github.com/explore"),
            HistoryItem("h3", "DuckDuckGo Privacy", "https://duckduckgo.com")
        )
        if (token.isNullOrEmpty()) return@withContext defaults
        try {
            val res = Hash3Database.list(token, "browser_history", 50, 0)
            val records = res.getAsJsonArray("records")
            if (records != null && records.size() > 0) {
                records.map { el ->
                    val obj = el.asJsonObject.getAsJsonObject("data")
                    HistoryItem(
                        id = el.asJsonObject.get("id").asString,
                        title = obj.get("title").asString,
                        url = obj.get("url").asString,
                        timestamp = obj.get("timestamp")?.asLong ?: System.currentTimeMillis()
                    )
                }
            } else defaults
        } catch (e: Exception) {
            defaults
        }
    }

    suspend fun addHistoryRemote(token: String?, item: HistoryItem) = withContext(Dispatchers.IO) {
        if (token.isNullOrEmpty()) return@withContext
        try {
            val data = JsonObject().apply {
                addProperty("title", item.title)
                addProperty("url", item.url)
                addProperty("timestamp", item.timestamp)
            }
            Hash3Database.create(token, "browser_history", data)
        } catch (_: Exception) {}
    }

    fun getShortcuts(): List<ShortcutItem> = listOf(
        ShortcutItem("s1", "GitHub", "https://github.com", "G"),
        ShortcutItem("s2", "Appetize", "https://appetize.io", "A"),
        ShortcutItem("s3", "Faucet", "https://onlyfaucet.com", "F"),
        ShortcutItem("s4", "Home", "https://www.google.com", "H")
    )

    fun getNewsFeed(): List<NewsArticle> = listOf(
        NewsArticle(
            "n1",
            "Blue Eye Samurai: Season 2 | Official Trailer | Netflix",
            "Netflix · YouTube",
            "1d",
            "https://www.youtube.com/results?search_query=Blue+Eye+Samurai+Season+2",
            "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?q=80&w=600&auto=format&fit=crop"
        ),
        NewsArticle(
            "n2",
            "Android 15 Developer Preview: What's New in Material You & Gemini Nano",
            "9to5Google",
            "3h",
            "https://9to5google.com",
            "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?q=80&w=600&auto=format&fit=crop"
        )
    )
}
