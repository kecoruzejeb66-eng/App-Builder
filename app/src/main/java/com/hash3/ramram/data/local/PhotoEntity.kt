package com.hash3.ramram.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey val id: String,
    val localPath: String,
    val remoteUrl: String? = null,
    val title: String = "Untitled",
    val description: String = "",
    val albumName: String = "General",
    val isFavorite: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis(),
    val fileSize: Long = 0L,
    val isSynced: Boolean = true
)