package com.hash3.puchreck.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hash3.puchreck.AppState

@Composable
fun NotificationsScreen(state: AppState, onMarkRead: () -> Unit, onProfile: (String) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(BlueBackground), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeading("In the loop", "The latest from your connections.") }
        if (state.notifications.any { it.read_at == null }) item {
            TextButton(onClick = onMarkRead, enabled = !state.busy, modifier = Modifier.padding(horizontal = 12.dp)) {
                Text("Mark all as read", color = BluePrimary)
            }
        }
        if (state.notifications.isEmpty() && !state.busy) item {
            EmptyState("All quiet for now", "When someone follows you, likes your post, or joins the conversation, you'll see it here.")
        }
        items(state.notifications, key = { it.id }) { item ->
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { onProfile(item.actor_id) },
                shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(
                    containerColor = if (item.read_at == null) BluePrimaryContainer else BlueSurface)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(item.actor_name, item.actor_avatar)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.actor_name, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(when (item.kind) {
                            "like" -> "liked your post."
                            "comment" -> "commented on your post."
                            else -> "started following you."
                        }, color = Color.White)
                        Text("${dateLabel(item.created_at)} · View profile", style = MaterialTheme.typography.labelSmall,
                            color = BlueTextSecondary)
                    }
                }
            }
        }
    }
}
