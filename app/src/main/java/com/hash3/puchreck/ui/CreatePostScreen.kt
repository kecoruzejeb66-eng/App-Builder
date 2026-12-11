package com.hash3.puchreck.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.hash3.puchreck.data.Profile

@Composable
fun CreatePostScreen(me: Profile?, busy: Boolean, onPublish: (String, Uri?) -> Unit) {
    var body by rememberSaveable { mutableStateOf("") }
    var image by rememberSaveable { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) image = uri.toString()
    }
    Column(Modifier.fillMaxSize().background(BlueBackground).imePadding().verticalScroll(rememberScrollState())) {
        SectionHeading("Share a moment", "Big news or small joys — it's all welcome.")
        Card(Modifier.padding(16.dp).fillMaxWidth(), shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BlueSurface)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(me?.display_name ?: "You", me?.avatar_url)
                    Column {
                        Text(me?.display_name ?: "Your profile", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Visible to the community", style = MaterialTheme.typography.labelSmall, color = BlueTextSecondary)
                    }
                }
                OutlinedTextField(
                    value = body,
                    onValueChange = { if (it.length <= 3000) body = it },
                    placeholder = { Text("What's on your mind?", color = BlueTextSecondary) },
                    colors = blueTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 6,
                    maxLines = 12,
                    supportingText = { Text("${body.length}/3000", color = BlueTextSecondary) }
                )
                image?.let {
                    AsyncImage(Uri.parse(it), "Selected photo", Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                    TextButton(onClick = { image = null }, enabled = !busy) { Text("Remove photo", color = Color.Red) }
                }
                OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !busy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AddPhotoAlternate, null, tint = BluePrimary)
                    Spacer(Modifier.width(10.dp))
                    Text(if (image == null) "Add a photo" else "Change photo", color = BluePrimary)
                }
                Button(onClick = {
                    onPublish(body, image?.let(Uri::parse))
                }, enabled = !busy && (body.isNotBlank() || image != null),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text(if (busy) "Publishing…" else "Publish post", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
