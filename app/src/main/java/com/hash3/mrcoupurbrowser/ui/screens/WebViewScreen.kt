package com.hash3.mrcoupurbrowser.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.hash3.mrcoupurbrowser.ui.BrowserViewModel
import com.hash3.mrcoupurbrowser.ui.ScreenState
import com.hash3.mrcoupurbrowser.ui.theme.*

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(
    viewModel: BrowserViewModel,
    onOpenMenu: () -> Unit
) {
    val tabs by viewModel.tabs.collectAsState()
    val activeTabId by viewModel.activeTabId.collectAsState()
    val isDesktopMode by viewModel.isDesktopMode.collectAsState()

    val activeTab = tabs.find { it.id == activeTabId } ?: tabs.firstOrNull()
    val currentUrl = activeTab?.url ?: "https://www.google.com"

    var addressInput by remember(currentUrl) { mutableStateOf(currentUrl) }
    var useProxy by remember { mutableStateOf(true) }

    val displayUrl = if (useProxy) {
        "https://hash3appbuilder.lovable.app/api/proxy?url=${java.net.URLEncoder.encode(currentUrl, "UTF-8")}"
    } else {
        currentUrl
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
    ) {
        Surface(
            color = SurfaceElevated,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { useProxy = !useProxy }) {
                    Icon(
                        imageVector = if (useProxy) Icons.Default.Lock else Icons.Outlined.LockOpen,
                        contentDescription = "Toggle Proxy Security",
                        tint = if (useProxy) HighlightLavender else TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BgPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = addressInput,
                            onValueChange = { addressInput = it },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = HighlightLavender,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        if (addressInput != currentUrl) {
                            IconButton(onClick = { viewModel.openUrl(addressInput) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.ArrowForward, contentDescription = "Go", tint = HighlightLavender, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BgPrimary,
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { viewModel.navigateTo(ScreenState.TAB_SWITCHER) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${tabs.size}",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(onClick = onOpenMenu) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = TextPrimary)
                }
            }
        }

        LinearProgressIndicator(
            progress = { 1.0f },
            color = HighlightLavender,
            trackColor = BgPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        if (isDesktopMode) {
                            settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                        }
                        webViewClient = WebViewClient()
                    }
                },
                update = { webView ->
                    webView.loadUrl(displayUrl)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
