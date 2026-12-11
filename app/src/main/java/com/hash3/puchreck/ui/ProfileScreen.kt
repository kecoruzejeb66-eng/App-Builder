package com.hash3.puchreck.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hash3.puchreck.AppState
import com.hash3.puchreck.data.Post
import com.hash3.puchreck.data.Profile

@Composable
fun ProfileScreen(
    profile: Profile?, posts: List<Post>, state: AppState, loading: Boolean,
    onProfile: (String) -> Unit, onLike: (Post) -> Unit, onComments: (String) -> Unit,
    onDelete: (Post) -> Unit, onFollow: (Profile) -> Unit,
    onSave: (String, String, Uri?, () -> Unit) -> Unit, onSignOut: () -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var signout by remember { mutableStateOf(false) }
    if (profile == null) {
        Column(Modifier.fillMaxSize().background(BlueBackground)) {
            if (loading || state.busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = BluePrimary)
            EmptyState(if (loading || state.busy) "Loading profile" else "Profile unavailable", "Tap refresh to load data.")
            if (!loading) TextButton(onClick = onSignOut, enabled = !state.busy, modifier = Modifier.padding(horizontal = 20.dp)) { Text("Sign out", color = Color.Red) }
        }
        return
    }
    val own = profile.id == state.userId
    LazyColumn(modifier = Modifier.fillMaxSize().background(BlueBackground), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(Modifier.padding(16.dp).fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BlueSurface)) {
                Box(Modifier.fillMaxWidth().height(100.dp).background(Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6))))) {
                    Text("A little more connected.", Modifier.align(Alignment.Center).padding(16.dp), color = Color.White,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(profile.display_name, profile.avatar_url, 76.dp)
                    Text(profile.display_name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    if (profile.bio.isNotBlank()) Text(profile.bio, color = BlueTextSecondary)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        ProfileStat(profile.posts_count, "Posts")
                        ProfileStat(profile.followers_count, "Followers")
                        ProfileStat(profile.following_count, "Following")
                    }
                    if (own) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { editing = true },
                                enabled = !state.busy,
                                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Edit profile", fontWeight = FontWeight.Bold) }
                            OutlinedButton(
                                onClick = { signout = true },
                                enabled = !state.busy,
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Sign out", color = BlueTextSecondary) }
                        }
                    } else Button(
                        onClick = { onFollow(profile) },
                        enabled = !state.busy,
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (profile.is_following) "Following · tap to unfollow" else "Follow", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Text(if (own) "Your moments" else "Recent moments", Modifier.padding(horizontal = 20.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White) }
        if (posts.isEmpty()) item { EmptyState("A fresh page", "Posts shared here will appear on this profile.") }
        items(posts, key = { it.id }) { post ->
            Box(Modifier.padding(horizontal = 16.dp)) {
                PostCard(post, post.user_id == state.userId, state.busy, onProfile, onLike, onComments, onDelete)
            }
        }
    }
    if (editing) EditProfileDialog(profile, state.busy, { editing = false }) { name, bio, uri ->
        onSave(name, bio, uri) { editing = false }
    }
    if (signout) AlertDialog(onDismissRequest = { signout = false }, title = { Text("Sign out?", color = Color.White) },
        containerColor = BlueSurface,
        text = { Text("Your posts and connections will be here when you return.", color = BlueTextSecondary) },
        confirmButton = { TextButton(onClick = { signout = false; onSignOut() }) { Text("Sign out", color = Color.Red) } },
        dismissButton = { TextButton(onClick = { signout = false }) { Text("Cancel", color = BlueTextSecondary) } })
}

@Composable
private fun ProfileStat(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelMedium, color = BlueTextSecondary)
    }
}

@Composable
private fun EditProfileDialog(profile: Profile, busy: Boolean, onClose: () -> Unit, onSave: (String, String, Uri?) -> Unit) {
    var name by remember { mutableStateOf(profile.display_name) }
    var bio by remember { mutableStateOf(profile.bio) }
    var photo by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { if (it != null) photo = it }
    AlertDialog(onDismissRequest = { if (!busy) onClose() }, title = { Text("Make it yours", color = Color.White) },
        containerColor = BlueSurface,
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Avatar(name, photo?.toString() ?: profile.avatar_url, 70.dp)
                TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, enabled = !busy) { Text("Change profile photo", color = BluePrimary) }
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 60) name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    colors = blueTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 240) bio = it },
                    label = { Text("Bio") },
                    minLines = 3,
                    maxLines = 5,
                    colors = blueTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    supportingText = { Text("${bio.length}/240", color = BlueTextSecondary) }
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name, bio, photo) }, enabled = !busy && name.isNotBlank()) { Text(if (busy) "Saving…" else "Save", color = BluePrimary) } },
        dismissButton = { TextButton(onClick = onClose, enabled = !busy) { Text("Cancel", color = BlueTextSecondary) } })
}
