package com.hash3.puchreck.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hash3.puchreck.AppState
import com.hash3.puchreck.data.Post

@Composable
fun FeedScreen(state: AppState, onCreate: () -> Unit, onProfile: (String) -> Unit,
    onLike: (Post) -> Unit, onComments: (String) -> Unit, onDelete: (Post) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(BlueBackground), contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeading("Your community", "Fresh moments, familiar faces.") }
        item {
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth().clickable(onClick = onCreate),
                shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BlueSurface)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(state.me?.display_name ?: "You", state.me?.avatar_url)
                    Text("What's on your mind?", Modifier.weight(1f), color = BlueTextSecondary)
                    Icon(Icons.Default.Image, "Create photo post", tint = BluePrimary)
                }
            }
        }
        if (state.posts.isEmpty() && !state.busy) item {
            EmptyState("Start something good", "Your community feed is waiting. Share the first update or invite someone you know.")
        }
        items(state.posts, key = { it.id }) { post ->
            Box(Modifier.padding(horizontal = 16.dp)) {
                PostCard(post, post.user_id == state.userId, state.busy, onProfile, onLike, onComments, onDelete)
            }
        }
        if (state.posts.isNotEmpty()) item {
            Text("You're viewing the latest community posts.", Modifier.padding(20.dp),
                style = MaterialTheme.typography.labelSmall, color = BlueTextSecondary)
        }
    }
}
