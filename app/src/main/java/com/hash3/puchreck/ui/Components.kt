package com.hash3.puchreck.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.hash3.puchreck.data.Post
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun dateLabel(value: String): String = runCatching {
    DateTimeFormatter.ofPattern("MMM d · h:mm a").withZone(ZoneId.systemDefault()).format(Instant.parse(value))
}.getOrDefault("")

@Composable
fun Avatar(name: String, url: String?, size: Dp = 44.dp, onClick: (() -> Unit)? = null) {
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(Brush.linearGradient(listOf(BluePrimaryContainer, BluePrimary)))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(name.trim().take(1).uppercase().ifBlank { "P" }, color = Color.White,
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (!url.isNullOrBlank()) AsyncImage(url, "Profile photo", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

@Composable
fun SectionHeading(title: String, subtitle: String? = null) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = BlueTextSecondary, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
fun EmptyState(title: String, body: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.size(72.dp).background(BluePrimaryContainer.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Forum, null, Modifier.size(36.dp), tint = BluePrimary)
        }
        Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.White)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = BlueTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
fun PostCard(
    post: Post,
    own: Boolean,
    busy: Boolean,
    onProfile: (String) -> Unit,
    onLike: (Post) -> Unit,
    onComments: (String) -> Unit,
    onDelete: (Post) -> Unit
) {
    var confirm by remember(post.id) { mutableStateOf(false) }
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = BlueSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(post.author_name, post.author_avatar) { onProfile(post.user_id) }
            Column(Modifier.weight(1f).padding(start = 12.dp).clickable { onProfile(post.user_id) }) {
                Text(post.author_name, fontWeight = FontWeight.Bold, color = Color.White)
                Text(dateLabel(post.created_at), style = MaterialTheme.typography.labelSmall, color = BlueTextSecondary)
            }
            if (own) IconButton(onClick = { confirm = true }, enabled = !busy) {
                Icon(Icons.Default.DeleteOutline, "Delete post", tint = BlueTextSecondary)
            }
        }
        if (post.body.isNotBlank()) Text(post.body, Modifier.padding(start = 18.dp, end = 18.dp, bottom = 14.dp), style = MaterialTheme.typography.bodyLarge, color = Color.White)
        if (!post.image_url.isNullOrBlank()) AsyncImage(post.image_url, "Post photo",
            Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 420.dp), contentScale = ContentScale.FillWidth)
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${post.likes_count} likes", style = MaterialTheme.typography.labelMedium, color = BlueTextSecondary)
            Text("${post.comments_count} comments", Modifier.clickable { onComments(post.id) },
                style = MaterialTheme.typography.labelMedium, color = BlueTextSecondary)
        }
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = BlueOutline)
        Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            TextButton(onClick = { onLike(post) }, enabled = !busy, modifier = Modifier.weight(1f)) {
                Icon(if (post.liked) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt, null, Modifier.size(19.dp), tint = if (post.liked) BluePrimary else BlueTextSecondary)
                Spacer(Modifier.width(8.dp))
                Text(if (post.liked) "Liked" else "Like", color = if (post.liked) BluePrimary else BlueTextSecondary)
            }
            TextButton(onClick = { onComments(post.id) }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.ChatBubbleOutline, null, Modifier.size(19.dp), tint = BlueTextSecondary)
                Spacer(Modifier.width(8.dp))
                Text("Comment", color = BlueTextSecondary)
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Delete this post?", color = Color.White) },
        containerColor = BlueSurface,
        text = { Text("Its likes and comments will also be removed. This cannot be undone.", color = BlueTextSecondary) },
        confirmButton = { TextButton(onClick = { confirm = false; onDelete(post) }) { Text("Delete", color = Color.Red) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel", color = BlueTextSecondary) } })
}
