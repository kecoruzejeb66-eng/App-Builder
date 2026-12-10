package com.hash3.mrcoupurbrowser.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.mrcoupurbrowser.ui.BrowserViewModel
import com.hash3.mrcoupurbrowser.ui.ScreenState
import com.hash3.mrcoupurbrowser.ui.theme.*

@Composable
fun SettingsScreen(viewModel: BrowserViewModel) {
    val searchEngine by viewModel.searchEngine.collectAsState()
    val isDesktopMode by viewModel.isDesktopMode.collectAsState()

    var showEngineDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(BgPrimary).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { viewModel.navigateTo(ScreenState.NEW_TAB) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Settings", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable { showEngineDialog = true }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Search engine", color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(searchEngine, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            item {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable { viewModel.toggleDesktopMode() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Desktop site", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Request desktop versions of sites", color = TextSecondary, fontSize = 13.sp)
                        }
                        Switch(
                            checked = isDesktopMode,
                            onCheckedChange = { viewModel.toggleDesktopMode() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = HighlightLavender,
                                checkedTrackColor = HighlightLavenderDarkText
                            )
                        )
                    }
                }
            }

            item {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Privacy and security", color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Clear browsing data, cookies, cache", color = TextPrimary, fontSize = 15.sp)
                    }
                }
            }
        }

        if (showEngineDialog) {
            AlertDialog(
                onDismissRequest = { showEngineDialog = false },
                containerColor = SurfaceElevated,
                title = { Text("Choose Search Engine", color = TextPrimary) },
                text = {
                    Column {
                        listOf("Google", "DuckDuckGo", "Bing", "Brave", "Yahoo").forEach { engine ->
                            TextButton(onClick = {
                                viewModel.setSearchEngine(engine)
                                showEngineDialog = false
                            }) {
                                Text(engine, color = if (searchEngine == engine) HighlightLavender else TextPrimary, fontSize = 16.sp)
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }
    }
}
