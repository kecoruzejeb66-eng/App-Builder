package com.hash3.coupurbrowser.ui

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserApp(
    viewModel: BrowserViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
)
{
    val context = LocalContext.current
    var omniboxText by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }

    val activeTab = viewModel.tabs.find { it.id == viewModel.activeTabId }

    LaunchedEffect(viewModel.activeTabId, activeTab?.url) {
        omniboxText = activeTab?.url ?: ""
    }

    // Handle hardware back button for active webview navigation history
    BackHandler(enabled = activeTab?.webView?.canGoBack() == true) {
        activeTab?.webView?.goBack()
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                // Tab Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(6.dp))
                    for (tab in viewModel.tabs) {
                        val isActive = tab.id == viewModel.activeTabId
                        Surface(
                            modifier = Modifier
                                .height(36.dp)
                                .widthIn(min = 120.dp, max = 200.dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .clickable { viewModel.selectTab(tab.id) },
                            color = if (isActive) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = if (isActive) 4.dp else 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = tab.title.ifEmpty { "New Tab" },
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { viewModel.closeTab(tab.id) },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close Tab", modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    IconButton(onClick = { viewModel.newTab() }) {
                        Icon(Icons.Default.Add, contentDescription = "New Tab")
                    }
                }

                // Navigation Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { activeTab?.webView?.let { if (it.canGoBack()) it.goBack() } },
                        enabled = activeTab?.canGoBack == true
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    IconButton(
                        onClick = { activeTab?.webView?.let { if (it.canGoForward()) it.goForward() } },
                        enabled = activeTab?.canGoForward == true
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Forward")
                    }
                    IconButton(onClick = { activeTab?.webView?.reload() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload")
                    }
                    IconButton(onClick = { viewModel.loadUrlInActiveTab(viewModel.homepageUrl) }) {
                        Icon(Icons.Default.Home, contentDescription = "Home")
                    }

                    // Omnibox
                    OutlinedTextField(
                        value = omniboxText,
                        onValueChange = { omniboxText = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = if (omniboxText.startsWith("https")) Icons.Default.Lock else Icons.Default.Search,
                                contentDescription = "Security",
                                tint = if (omniboxText.startsWith("https")) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = {
                                if (activeTab != null) {
                                    viewModel.addBookmarkCurrent(activeTab.title, activeTab.url)
                                }
                            }) {
                                Icon(Icons.Default.StarBorder, contentDescription = "Bookmark")
                            }
                        },
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                            onDone = {
                                viewModel.loadUrlInActiveTab(omniboxText)
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    )

                    // Menu
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("New Tab") },
                                onClick = { showMenu = false; viewModel.newTab() },
                                leadingIcon = { Icon(Icons.Default.Add, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Bookmarks") },
                                onClick = { showMenu = false; viewModel.showBookmarksDrawer = true },
                                leadingIcon = { Icon(Icons.Default.Bookmark, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("History") },
                                onClick = { showMenu = false; viewModel.showHistoryDrawer = true },
                                leadingIcon = { Icon(Icons.Default.History, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Downloads") },
                                onClick = { showMenu = false; viewModel.showDownloadsModal = true },
                                leadingIcon = { Icon(Icons.Default.Download, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                onClick = { showMenu = false; viewModel.showSettingsDialog = true },
                                leadingIcon = { Icon(Icons.Default.Settings, null) }
                            )
                        }
                    }
                }

                // Optional Bookmarks Bar
                if (viewModel.showBookmarksBar && viewModel.bookmarks.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.width(8.dp))
                        for (bm in viewModel.bookmarks) {
                            AssistChip(
                                onClick = { viewModel.loadUrlInActiveTab(bm.url) },
                                label = { Text(bm.title, maxLines = 1) },
                                leadingIcon = { Icon(Icons.Default.Language, null, modifier = Modifier.size(14.dp)) },
                                modifier = Modifier.height(26.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                    }
                }

                // Chrome-style animated loading progress line flowing from left to right
                if (activeTab?.isLoading == true) {
                    LinearProgressIndicator(
                        progress = { activeTab.progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                } else {
                    Spacer(modifier = Modifier.height(3.dp))
                }
            }
        }
    ) { paddingVals ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
        ) {
            if (viewModel.showNewTabPage || activeTab?.url == viewModel.homepageUrl) {
                NewTabPage(
                    onSearch = { query ->
                        viewModel.loadUrlInActiveTab(query)
                    },
                    onQuickShortcut = { url ->
                        viewModel.loadUrlInActiveTab(url)
                    }
                )
            } else {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    return false
                                }
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    if (url != null && url != "about:blank") {
                                        val pageTitle = view?.title ?: url
                                        activeTab?.title = pageTitle
                                        activeTab?.url = url
                                        activeTab?.canGoBack = canGoBack()
                                        activeTab?.canGoForward = canGoForward()
                                        viewModel.recordHistory(pageTitle, url)
                                    }
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    activeTab?.progress = newProgress
                                    activeTab?.isLoading = newProgress < 100
                                    activeTab?.canGoBack = canGoBack()
                                    activeTab?.canGoForward = canGoForward()
                                }
                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    if (title != null) {
                                        activeTab?.title = title
                                    }
                                }
                            }
                            activeTab?.webView = this
                            loadUrl(activeTab?.url ?: viewModel.homepageUrl)
                        }
                    },
                    update = { webView ->
                        if (activeTab != null && webView.url != activeTab.url) {
                            webView.loadUrl(activeTab.url)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bookmarks Drawer
            if (viewModel.showBookmarksDrawer) {
                ModalDrawerSheet(modifier = Modifier.align(Alignment.CenterEnd).width(320.dp)) {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Bookmarks", style = MaterialTheme.typography.titleLarge)
                            IconButton(onClick = { viewModel.showBookmarksDrawer = false }) {
                                Icon(Icons.Default.Close, null)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(viewModel.bookmarks) { bm ->
                                ListItem(
                                    headlineContent = { Text(bm.title, maxLines = 1) },
                                    supportingContent = { Text(bm.url, maxLines = 1) },
                                    leadingContent = { Icon(Icons.Default.Bookmark, null) },
                                    trailingContent = {
                                        IconButton(onClick = { viewModel.removeBookmark(bm.id) }) {
                                            Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        viewModel.loadUrlInActiveTab(bm.url)
                                        viewModel.showBookmarksDrawer = false
                                    }
                                )
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }

            // History Drawer
            if (viewModel.showHistoryDrawer) {
                ModalDrawerSheet(modifier = Modifier.align(Alignment.CenterEnd).width(320.dp)) {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Browsing History", style = MaterialTheme.typography.titleLarge)
                            IconButton(onClick = { viewModel.showHistoryDrawer = false }) {
                                Icon(Icons.Default.Close, null)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(viewModel.history) { hist ->
                                ListItem(
                                    headlineContent = { Text(hist.title, maxLines = 1) },
                                    supportingContent = { Text(hist.url, maxLines = 1) },
                                    leadingContent = { Icon(Icons.Default.History, null) },
                                    modifier = Modifier.clickable {
                                        viewModel.loadUrlInActiveTab(hist.url)
                                        viewModel.showHistoryDrawer = false
                                    }
                                )
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }

            // Downloads Modal
            if (viewModel.showDownloadsModal) {
                AlertDialog(
                    onDismissRequest = { viewModel.showDownloadsModal = false },
                    title = { Text("Download Manager") },
                    text = { Text("No active downloads. Files downloaded from web pages will appear here.") },
                    confirmButton = {
                        TextButton(onClick = { viewModel.showDownloadsModal = false }) {
                            Text("Close")
                        }
                    }
                )
            }

            // Settings Dialog
            if (viewModel.showSettingsDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.showSettingsDialog = false },
                    title = { Text("Browser Settings") },
                    text = {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Show Bookmarks Bar")
                                Switch(
                                    checked = viewModel.showBookmarksBar,
                                    onCheckedChange = { viewModel.showBookmarksBar = it }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = viewModel.homepageUrl,
                                onValueChange = { viewModel.homepageUrl = it },
                                label = { Text("Homepage URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.showSettingsDialog = false }) {
                            Text("Save")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun NewTabPage(
    onSearch: (String) -> Unit,
    onQuickShortcut: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Coupur Browser",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search Google or type a URL") },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                onDone = { if (query.isNotBlank()) onSearch(query) }
            )
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            ShortcutTile(title = "Google", icon = Icons.Default.Public, url = "https://www.google.com", onClick = onQuickShortcut)
            Spacer(modifier = Modifier.width(16.dp))
            ShortcutTile(title = "Wikipedia", icon = Icons.Default.MenuBook, url = "https://www.wikipedia.org", onClick = onQuickShortcut)
            Spacer(modifier = Modifier.width(16.dp))
            ShortcutTile(title = "GitHub", icon = Icons.Default.Code, url = "https://github.com", onClick = onQuickShortcut)
        }
    }
}

@Composable
fun ShortcutTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    url: String,
    onClick: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .size(90.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick(url) },
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.bodySmall)
        }
    }
}
