package com.hash3.hash3robotclicker.ui.tabs

import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.gson.JsonObject
import com.hash3.hash3robotclicker.data.Hash3Database
import com.hash3.hash3robotclicker.data.RecordItem
import com.hash3.hash3robotclicker.data.parseRecords
import com.hash3.hash3robotclicker.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun BrowserTab(token: String) {
    var tabsList by remember { mutableStateOf<List<RecordItem>>(emptyList()) }
    var activeUrl by remember { mutableStateOf("https://faucetpay.io") }
    var searchInput by remember { mutableStateOf("https://faucetpay.io") }
    val scope = rememberCoroutineScope()

    fun loadTabs() {
        scope.launch {
            try {
                val res = Hash3Database.list(token, "browser_tabs")
                tabsList = parseRecords(res)
                if (tabsList.isNotEmpty() && activeUrl.isBlank()) {
                    val firstUrl = tabsList[0].data.get("url")?.asString
                    if (!firstUrl.isNullOrBlank()) {
                        activeUrl = firstUrl
                    }
                }
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(Unit) {
        loadTabs()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search or enter URL (e.g. FaucetPay.io)", color = TextGray) },
                singleLine = true
            )
            IconButton(onClick = {
                var target = searchInput
                if (!target.startsWith("http://") && !target.startsWith("https://")) {
                    target = "https://$target"
                }
                activeUrl = target
                scope.launch {
                    val payload = JsonObject().apply { addProperty("url", target) }
                    Hash3Database.create(token, "browser_tabs", payload)
                    loadTabs()
                }
            }) {
                Icon(Icons.Default.Search, contentDescription = "Go", tint = CyanHighlight)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabsList) { record ->
                val url = if (record.data.has("url") && !record.data.get("url").isJsonNull) record.data.get("url").asString else "https://"
                Button(
                    onClick = { activeUrl = url },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkCard)
                ) {
                    Text(url.replace("https://", ""), color = TextWhite, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        webViewClient = WebViewClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        loadUrl(activeUrl)
                    }
                },
                update = { webView ->
                    if (webView.url != activeUrl) {
                        webView.loadUrl(activeUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
