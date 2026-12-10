package com.hash3.mrcoupurbrowser.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.mrcoupurbrowser.ui.BrowserViewModel
import com.hash3.mrcoupurbrowser.ui.ScreenState
import com.hash3.mrcoupurbrowser.ui.theme.*

@Composable
fun OverflowMenu(
    viewModel: BrowserViewModel,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.TopEnd
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceDropdown,
            modifier = Modifier
                .width(320.dp)
                .padding(top = 16.dp, end = 16.dp)
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    IconButton(onClick = { onDismiss() }) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Forward", tint = TextPrimary)
                    }
                    IconButton(onClick = {
                        viewModel.addBookmark("Saved Page", "https://www.google.com")
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Star, contentDescription = "Bookmark", tint = TextPrimary)
                    }
                    IconButton(onClick = { viewModel.navigateTo(ScreenState.DOWNLOADS); onDismiss() }) {
                        Icon(Icons.Default.Download, contentDescription = "Download", tint = TextPrimary)
                    }
                    IconButton(onClick = { onDismiss() }) {
                        Icon(Icons.Default.Info, contentDescription = "Page Info", tint = TextPrimary)
                    }
                    IconButton(onClick = { onDismiss() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload", tint = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = UpdatePeach.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Update Chrome", color = UpdatePeach, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Newer version is available", color = TextSecondary, fontSize = 12.sp)
                        }
                        Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(28.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("\u2B06", color = Color(0xFFE46962), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = BgPrimary, thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))

                MenuItemRow("New tab") { viewModel.addNewTabCard(); onDismiss() }
                MenuItemRow("New Incognito tab") { viewModel.setIncognitoGlobal(true); viewModel.addNewTabCard(); onDismiss() }
                MenuItemRow("History") { viewModel.navigateTo(ScreenState.HISTORY); onDismiss() }
                MenuItemRow("Downloads") { viewModel.navigateTo(ScreenState.DOWNLOADS); onDismiss() }
                MenuItemRow("Bookmarks") { viewModel.navigateTo(ScreenState.BOOKMARKS); onDismiss() }
                MenuItemRow("Settings") { viewModel.navigateTo(ScreenState.SETTINGS); onDismiss() }
            }
        }
    }
}

@Composable
fun MenuItemRow(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = TextPrimary, fontSize = 15.sp)
    }
}
