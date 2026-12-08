package com.hash3.ramram.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hash3.ramram.ui.viewmodel.PhotoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudSyncScreen(viewModel: PhotoViewModel) {
    val photos by viewModel.allPhotos.collectAsState()
    val albums by viewModel.allAlbums.collectAsState()
    val favorites by viewModel.favoritePhotos.collectAsState()

    val totalBytes = photos.sumOf { it.fileSize }
    val totalMB = String.format("%.2f", totalBytes / (1024.0 * 1024.0))

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Storage & Vault Info") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SdStorage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Local Database Vault", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Database Status: Healthy (Offline Mock Mode)")
                    Text("Total Saved Items: ${photos.size}")
                    Text("Total Albums: ${albums.size}")
                    Text("Favorite Items: ${favorites.size}")
                    Text("Estimated Storage Used: $totalMB MB")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Vault Protection", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("All your media files, mock datasets, and albums are safely indexed in your device's encrypted Room Database.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}