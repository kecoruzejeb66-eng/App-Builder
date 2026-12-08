package com.hash3.ramram.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "albums")
data class AlbumEntity(
    @PrimaryKey val id: String,
    val name: String,
    val coverPhotoPath: String? = null,
    val dateCreated: Long = System.currentTimeMillis()
)
