package com.hash3.puchreck.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hash3.puchreck.AppState
import com.hash3.puchreck.data.Comment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(state: AppState, onClose: () -> Unit, onSend: (String, () -> Unit) -> Unit,
    onDelete: (Comment) -> Unit, onProfile: (String) -> Unit) {
    var text by remember(state.commentPostId) { mutableStateOf("") }
    var deleting by remember { mutableStateOf<Comment?>(null) }
    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = BlueSurface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f).imePadding()) {
            Text("The conversation", Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            if (state.commentsLoading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = BluePrimary)
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                if (!state.commentsLoading && state.comments.isEmpty()) item {
                    EmptyState("Say hello", "Be the first to leave a comment.")
                }
                items(state.comments, key = { it.id }) { comment ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Avatar(comment.author_name, comment.author_avatar, 36.dp) { onProfile(comment.user_id) }
                        Column(Modifier.weight(1f)) {
                            Text(comment.author_name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Text(comment.body, Modifier.padding(vertical = 4.dp), color = Color.White)
                            Text(dateLabel(comment.created_at), style = MaterialTheme.typography.labelSmall, color = BlueTextSecondary)
                        }
                        if (comment.user_id == state.userId) IconButton(onClick = { deleting = comment }, enabled = !state.busy) {
                            Icon(Icons.Default.DeleteOutline, "Delete comment", Modifier.size(19.dp), tint = BlueTextSecondary)
                        }
                    }
                }
            }
            HorizontalDivider(color = BlueOutline)
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 1000) text = it },
                    placeholder = { Text("Write a comment…", color = BlueTextSecondary) },
                    colors = blueTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                    maxLines = 4,
                    enabled = !state.busy
                )
                IconButton(onClick = { onSend(text) { text = "" } }, enabled = text.isNotBlank() && !state.busy) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send comment", tint = if (text.isNotBlank()) BluePrimary else BlueTextSecondary)
                }
            }
        }
    }
    deleting?.let { comment ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Delete comment?", color = Color.White) },
            containerColor = BlueSurface,
            text = { Text("This cannot be undone.", color = BlueTextSecondary) },
            confirmButton = { TextButton(onClick = { deleting = null; onDelete(comment) }) { Text("Delete", color = Color.Red) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel", color = BlueTextSecondary) } })
    }
}
