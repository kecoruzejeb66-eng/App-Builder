package com.hash3.mrcoupurbrowser.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Tab
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.mrcoupurbrowser.ui.BrowserViewModel
import com.hash3.mrcoupurbrowser.ui.ScreenState
import com.hash3.mrcoupurbrowser.ui.theme.*

@Composable
fun TabSwitcherScreen(
    viewModel: BrowserViewModel,
    onOpenMenu: () -> Unit
) {
    val tabs by viewModel.tabs.collectAsState()
    val activeTabId by viewModel.activeTabId.collectAsState()
    var tabQuery by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("normal") }

    val filteredTabs = tabs.filter {
        it.title.contains(tabQuery, ignoreCase = true) || it.url.contains(tabQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (mode == "incognito") IncognitoBg else BgPrimary)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HighlightLavender,
                modifier = Modifier
                    .size(40.dp)
                    .clickable { viewModel.addNewTabCard() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "New Tab", tint = HighlightLavenderDarkText)
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = SurfaceElevated,
                modifier = Modifier.height(44.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                )
                {
                    FilterChip(
                        selected = mode == "normal",
                        onClick = { mode = "normal" },
                        label = { Text("${tabs.size}") },
                        leadingIcon = { Icon(Icons.Outlined.Tab, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = mode == "incognito",
                        onClick = { mode = "incognito" },
                        label = { Text("\uD83D\uDD75\uFE0F") }
                    )
                    FilterChip(
                        selected = mode == "groups",
                        onClick = { mode = "groups" },
                        label = { Text("\u7530") }
                    )
                }
            }

            IconButton(onClick = onOpenMenu) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = SurfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary)
                Spacer(modifier = Modifier.width(12.dp))
                TextField(
                    value = tabQuery,
                    onValueChange = { tabQuery = it },
                    placeholder = { Text("Search your tabs", color = TextSecondary) },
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
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredTabs, key = { it.id }) { tab ->
                val isActive = tab.id == activeTabId
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceElevated,
                    border = if (isActive) BorderStroke(2.dp, HighlightLavender) else null,
                    modifier = Modifier
                        .height(200.dp)
                        .clickable { viewModel.setActiveTab(tab.id) }
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isActive) HighlightLavender.copy(alpha = 0.2f) else SurfaceDropdown)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(HighlightLavender),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(tab.faviconLetter, color = HighlightLavenderDarkText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.title,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                            IconButton(
                                onClick = { viewModel.closeTab(tab.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(14.dp))
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(BgPrimary)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (tab.url.isNotEmpty()) tab.url else "New Tab Viewport",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tab.groupName ?: "Active Tab",
                                    color = HighlightLavender,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
