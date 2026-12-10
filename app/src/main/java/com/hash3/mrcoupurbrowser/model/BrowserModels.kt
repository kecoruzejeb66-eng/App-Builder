package com.hash3.mrcoupurbrowser.model

data class TabItem(
    val id: String,
    val title: String,
    val url: String,
    val isIncognito: Boolean = false,
    val groupName: String? = null,
    val faviconLetter: String = "B"
)

data class BookmarkItem(
    val id: String,
    val title: String,
    val url: String,
    val folder: String = "Mobile bookmarks"
)

data class HistoryItem(
    val id: String,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class DownloadItem(
    val id: String,
    val filename: String,
    val fileSize: String,
    val url: String,
    val progress: Float = 1.0f
)

data class ShortcutItem(
    val id: String,
    val title: String,
    val url: String,
    val iconChar: String
)

data class NewsArticle(
    val id: String,
    val title: String,
    val source: String,
    val timeAgo: String,
    val url: String,
    val imageUrl: String
)
