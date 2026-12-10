package com.hash3.coupurbrowser.ui

import android.app.Application
import android.webkit.WebView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.coupurbrowser.data.BookmarkItem
import com.hash3.coupurbrowser.data.BrowserRepository
import com.hash3.coupurbrowser.data.HistoryItem
import kotlinx.coroutines.launch

data class BrowserTab(
    val id: Int,
    var title: String,
    var url: String,
    var webView: WebView? = null,
    var isLoading: Boolean = false,
    var progress: Int = 0,
    var canGoBack: Boolean = false,
    var canGoForward: Boolean = false
)

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BrowserRepository(application)

    val tabs = mutableStateListOf<BrowserTab>()
    var activeTabId by mutableStateOf(1)
        private set
    var nextTabId = 1

    var bookmarks = mutableStateListOf<BookmarkItem>()
        private set
    var history = mutableStateListOf<HistoryItem>()
        private set

    var isDarkMode by mutableStateOf(false)
    var showBookmarksBar by mutableStateOf(true)
    var defaultSearchEngine by mutableStateOf("https://html.duckduckgo.com/html/?q=")
    var homepageUrl by mutableStateOf("https://www.google.com")

    // Dialogs / Drawers
    var showBookmarksDrawer by mutableStateOf(false)
    var showHistoryDrawer by mutableStateOf(false)
    var showDownloadsModal by mutableStateOf(false)
    var showSettingsDialog by mutableStateOf(false)
    var showNewTabPage by mutableStateOf(false)

    init {
        viewModelScope.launch {
            repository.loginOrRegisterDefault(application)
            refreshData()
        }
        newTab(homepageUrl)
    }

    fun refreshData() {
        viewModelScope.launch {
            bookmarks.clear()
            bookmarks.addAll(repository.getBookmarks())
            history.clear()
            history.addAll(repository.getHistory())
        }
    }

    fun newTab(url: String = homepageUrl) {
        val id = nextTabId++
        val title = if (url == homepageUrl) "New Tab" else url
        tabs.add(BrowserTab(id = id, title = title, url = url))
        activeTabId = id
        showNewTabPage = (url == homepageUrl)
    }

    fun closeTab(id: Int) {
        val index = tabs.indexOfFirst { it.id == id }
        if (index != -1) {
            tabs[index].webView?.destroy()
            tabs.removeAt(index)
            if (tabs.isEmpty()) {
                newTab(homepageUrl)
            } else if (activeTabId == id) {
                activeTabId = tabs.last().id
                showNewTabPage = (tabs.last().url == homepageUrl)
            }
        }
    }

    fun selectTab(id: Int) {
        activeTabId = id
        val tab = tabs.find { it.id == id }
        showNewTabPage = (tab?.url == homepageUrl || tab?.url.isNullOrEmpty())
    }

    fun loadUrlInActiveTab(input: String) {
        val formattedUrl = formatInputToUrl(input)
        val tab = tabs.find { it.id == activeTabId } ?: return
        tab.url = formattedUrl
        tab.title = formattedUrl
        showNewTabPage = false
        tab.webView?.loadUrl(formattedUrl)
        recordHistory(formattedUrl, formattedUrl)
    }

    fun formatInputToUrl(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return homepageUrl
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }
        if (trimmed.contains(".") && !trimmed.contains(" ")) {
            return "https://$trimmed"
        }
        return defaultSearchEngine + android.net.Uri.encode(trimmed)
    }

    fun addBookmarkCurrent(title: String, url: String) {
        viewModelScope.launch {
            repository.addBookmark(title, url)
            refreshData()
        }
    }

    fun removeBookmark(id: String) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
            refreshData()
        }
    }

    fun recordHistory(title: String, url: String) {
        if (url.startsWith("http")) {
            viewModelScope.launch {
                repository.addHistory(title, url)
                refreshData()
            }
        }
    }
}
