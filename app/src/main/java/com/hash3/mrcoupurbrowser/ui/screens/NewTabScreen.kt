package com.hash3.mrcoupurbrowser.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hash3.mrcoupurbrowser.ui.BrowserViewModel
import com.hash3.mrcoupurbrowser.ui.ScreenState
import com.hash3.mrcoupurbrowser.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTabScreen(
    viewModel: BrowserViewModel,
    onOpenMenu: () -> Unit
) {
    val searchEngine by viewModel.searchEngine.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val shortcuts by viewModel.shortcuts.collectAsState()
    val newsFeed by viewModel.newsFeed.collectAsState()

    var query by remember { mutableStateOf("") }
    var showVoiceModal by remember { mutableStateOf(false) }
    var showLensModal by remember { mutableStateOf(false) }

    val engineWordmark = when (searchEngine) {
        "DuckDuckGo" -> "DuckDuckGo"
        "Bing" -> "Bing Search"
        "Brave" -> "Brave Search"
        "Yahoo" -> "Yahoo!"
        else -> "Google"
    }

    Box(modifier = Modifier.fillMaxSize().background(BgPrimary)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.openUrl("https://www.google.com", "Google Home") }) {
                        Icon(Icons.Default.Home, contentDescription = "Home", tint = TextPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(AvatarBrown),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Z", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceElevated,
                            modifier = Modifier
                                .height(32.dp)
                                .widthIn(min = 32.dp)
                                .clickable { viewModel.navigateTo(ScreenState.TAB_SWITCHER) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = "${tabs.size}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { onOpenMenu() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("\u2B06", color = Color(0xFFE46962), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(36.dp))
            }

            item {
                Text(
                    text = engineWordmark,
                    color = Color.White,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = {
                                Text(
                                    text = "Search $engineWordmark or type URL",
                                    color = TextSecondary,
                                    fontSize = 15.sp
                                )
                            },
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
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            singleLine = true
                        )
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.openUrl(query) }) {
                                Icon(Icons.Default.ArrowForward, contentDescription = "Go", tint = HighlightLavender)
                            }
                        }
                        IconButton(onClick = { showVoiceModal = true }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Search", tint = TextSecondary)
                        }
                        IconButton(onClick = { showLensModal = true }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Lens Search", tint = TextSecondary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Shortcuts", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            shortcuts.take(4).forEach { sc ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(72.dp)
                                        .clickable { viewModel.openUrl(sc.url, sc.title) }
                                )
                                {
                                    Surface(
                                        shape = CircleShape,
                                        color = BgPrimary,
                                        modifier = Modifier.size(52.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(sc.iconChar, color = HighlightLavender, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = sc.title,
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Discover", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        newsFeed.forEach { article ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.openUrl(article.url, article.title) }
                                    .padding(vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = article.title,
                                            color = TextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 2
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "${article.source} · ${article.timeAgo}",
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        AsyncImage(
                                            model = article.imageUrl,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = BgPrimary, thickness = 1.dp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }

        if (showVoiceModal) {
            AlertDialog(
                onDismissRequest = { showVoiceModal = false },
                containerColor = SurfaceElevated,
                title = { Text("Voice Search", color = TextPrimary) },
                text = { Text("Listening... Speak now to search $searchEngine.", color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = {
                        showVoiceModal = false
                        viewModel.openUrl("Mr. Coupur AI Voice Query")
                    }) {
                        Text("Simulate Speech", color = HighlightLavender)
                    }
                }
            )
        }

        if (showLensModal) {
            AlertDialog(
                onDismissRequest = { showLensModal = false },
                containerColor = SurfaceElevated,
                title = { Text("Google Lens Visual Search", color = TextPrimary) },
                text = { Text("Point camera or select image to scan text and visual matches.", color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = {
                        showLensModal = false
                        viewModel.openUrl("https://www.google.com/imghp", "Visual Search")
                    }) {
                        Text("Scan Image", color = HighlightLavender)
                    }
                }
            )
        }
    }
}
