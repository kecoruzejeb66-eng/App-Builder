package com.hash3.mrcoupurbrowser.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.mrcoupurbrowser.data.BrowserRepository
import com.hash3.mrcoupurbrowser.data.Hash3Database
import com.hash3.mrcoupurbrowser.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val _authToken = MutableStateFlow<String?>(null)
    val authToken: StateFlow<String?> = _authToken.asStateFlow()

    private val _tabs = MutableStateFlow<List<TabItem>>(emptyList())
    val tabs: StateFlow<List<TabItem>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow("1")
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<BookmarkItem>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkItem>> = _bookmarks.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    private val _downloads = MutableStateFlow<List<DownloadItem>>(listOf(
        DownloadItem("d1", "MrCoupur_Setup.apk", "45.2 MB", "https://github.com", 1.0f),
        DownloadItem("d2", "Android15_SDK.zip", "120.4 MB", "https://developer.android.com", 1.0f)
    ))
    val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

    private val _shortcuts = MutableStateFlow<List<ShortcutItem>>(BrowserRepository.getShortcuts())
    val shortcuts: StateFlow<List<ShortcutItem>> = _shortcuts.asStateFlow()

    private val _newsFeed = MutableStateFlow<List<NewsArticle>>(BrowserRepository.getNewsFeed())
    val newsFeed: StateFlow<List<NewsArticle>> = _newsFeed.asStateFlow()

    private val _searchEngine = MutableStateFlow("Google")
    val searchEngine: StateFlow<String> = _searchEngine.asStateFlow()

    private val _isDesktopMode = MutableStateFlow(false)
    val isDesktopMode: StateFlow<Boolean> = _isDesktopMode.asStateFlow()

    private val _isIncognitoGlobal = MutableStateFlow(false)
    val isIncognitoGlobal: StateFlow<Boolean> = _isIncognitoGlobal.asStateFlow()

    private val _currentScreen = MutableStateFlow(ScreenState.NEW_TAB)
    val currentScreen: StateFlow<ScreenState> = _currentScreen.asStateFlow()

    init {
        // Load default local/managed items
        viewModelScope.launch {
            _tabs.value = BrowserRepository.loadTabs(null)
            _bookmarks.value = BrowserRepository.loadBookmarks(null)
            _history.value = BrowserRepository.loadHistory(null)
        }
    }

    fun navigateTo(screen: ScreenState) {
        _currentScreen.value = screen
    }

    fun setSearchEngine(engine: String) {
        _searchEngine.value = engine
    }

    fun toggleDesktopMode() {
        _isDesktopMode.value = !_isDesktopMode.value
    }

    fun setIncognitoGlobal(incognito: kotlin.Boolean) {
        _isIncognitoGlobal.value = incognito
    }

    fun openUrl(url: String, title: String? = null) {
        val finalUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
            when (_searchEngine.value) {
                "DuckDuckGo" -> "https://duckduckgo.com/?q=${url}"
                "Bing" -> "https://www.bing.com/search?q=${url}"
                "Brave" -> "https://search.brave.com/search?q=${url}"
                "Yahoo" -> "https://search.yahoo.com/search?p=${url}"
                else -> "https://www.google.com/search?q=${url}"
            }
        } else {
            url
        }
        val tabId = System.currentTimeMillis().toString()
        val newTab = TabItem(
            id = tabId,
            title = title ?: finalUrl,
            url = finalUrl,
            isIncognito = _isIncognitoGlobal.value,
            faviconLetter = finalUrl.take(1).uppercase()
        )
        _tabs.value = _tabs.value + newTab
        _activeTabId.value = tabId
        _currentScreen.value = ScreenState.WEBVIEW

        // Add to history
        val hist = HistoryItem(System.currentTimeMillis().toString(), newTab.title, finalUrl)
        _history.value = listOf(hist) + _history.value

        viewModelScope.launch {
            BrowserRepository.addHistoryRemote(_authToken.value, hist)
            BrowserRepository.saveTab(_authToken.value, newTab)
        }
    }

    fun closeTab(id: String) {
        val remaining = _tabs.value.filter { it.id != id }
        _tabs.value = remaining
        if (_activeTabId.value == id && remaining.isNotEmpty()) {
            _activeTabId.value = remaining.last().id
        }
        viewModelScope.launch {
            BrowserRepository.deleteTabRemote(_authToken.value, id)
        }
    }

    fun setActiveTab(id: String) {
        _activeTabId.value = id
        _currentScreen.value = ScreenState.WEBVIEW
    }

    fun addBookmark(title: String, url: String) {
        val item = BookmarkItem(System.currentTimeMillis().toString(), title, url)
        _bookmarks.value = listOf(item) + _bookmarks.value
        viewModelScope.launch {
            BrowserRepository.addBookmarkRemote(_authToken.value, item)
        }
    }

    fun addNewTabCard() {
        val tabId = System.currentTimeMillis().toString()
        val newTab = TabItem(tabId, "New tab", "", _isIncognitoGlobal.value, null, "N")
        _tabs.value = _tabs.value + newTab
        _activeTabId.value = tabId
        _currentScreen.value = ScreenState.NEW_TAB
    }
}

enum class ScreenState {
    NEW_TAB,
    TAB_SWITCHER,
    WEBVIEW,
    HISTORY,
    BOOKMARKS,
    DOWNLOADS,
    SETTINGS
}
