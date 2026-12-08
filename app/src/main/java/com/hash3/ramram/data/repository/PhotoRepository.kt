package com.hash3.ramram.data.repository

import android.content.Context
import android.net.Uri
import com.hash3.ramram.data.local.AlbumEntity
import com.hash3.ramram.data.local.AppDatabase
import com.hash3.ramram.data.local.PhotoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PhotoRepository(private val context: Context) {
    private val dao = AppDatabase.getDatabase(context).photoDao()

    val allPhotos: Flow<List<PhotoEntity>> = dao.getAllPhotos()
    val favoritePhotos: Flow<List<PhotoEntity>> = dao.getFavoritePhotos()
    val allAlbums: Flow<List<AlbumEntity>> = dao.getAllAlbums()

    suspend fun initializeSeedDataIfEmpty() = withContext(Dispatchers.IO) {
        val existing = dao.getAllPhotos().first()
        if (existing.isEmpty()) {
            val initialAlbums = listOf(
                AlbumEntity("nature", "Nature & Wildlife", "https://images.unsplash.com/photo-1506744038136-46273834b3fb"),
                AlbumEntity("travel", "Travel & Adventure", "https://images.unsplash.com/photo-1477959858617-67f30ac72604"),
                AlbumEntity("general", "General", "https://images.unsplash.com/photo-1511884642898-4c92249e20b6")
            )
            initialAlbums.forEach { dao.insertAlbum(it) }

            val initialPhotos = listOf(
                PhotoEntity(
                    id = "mock_1",
                    localPath = "",
                    remoteUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb",
                    title = "Majestic Mountain Peak",
                    description = "Breathtaking view of alpine mountains at morning light.",
                    albumName = "Nature & Wildlife",
                    isFavorite = true,
                    fileSize = 2450000L
                ),
                PhotoEntity(
                    id = "mock_2",
                    localPath = "",
                    remoteUrl = "https://images.unsplash.com/photo-1511884642898-4c92249e20b6",
                    title = "Serene Lake Sunset",
                    description = "Calm waters reflecting warm evening hues.",
                    albumName = "Nature & Wildlife",
                    isFavorite = false,
                    fileSize = 1890000L
                ),
                PhotoEntity(
                    id = "mock_3",
                    localPath = "",
                    remoteUrl = "https://images.unsplash.com/photo-1477959858617-67f30ac72604",
                    title = "City Lights at Dusk",
                    description = "Vibrant skyline cityscape taken from high viewpoint.",
                    albumName = "Travel & Adventure",
                    isFavorite = true,
                    fileSize = 3100000L
                ),
                PhotoEntity(
                    id = "mock_4",
                    localPath = "",
                    remoteUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e",
                    title = "Tropical Coastal Beach",
                    description = "White sand shore with turquoise ocean water.",
                    albumName = "Travel & Adventure",
                    isFavorite = false,
                    fileSize = 2750000L
                ),
                PhotoEntity(
                    id = "mock_5",
                    localPath = "",
                    remoteUrl = "https://images.unsplash.com/photo-1448375240586-882707db888b",
                    title = "Misty Pine Forest",
                    description = "Dense forest trail wrapped in golden morning sunlight.",
                    albumName = "General",
                    isFavorite = false,
                    fileSize = 1950000L
                )
            )
            initialPhotos.forEach { dao.insertPhoto(it) }
        }
    }

    fun getPhotoById(id: String): Flow<PhotoEntity?> = dao.getPhotoById(id)
    fun searchPhotos(query: String): Flow<List<PhotoEntity>> = dao.searchPhotos(query)
    fun getPhotosByAlbum(albumName: String): Flow<List<PhotoEntity>> = dao.getPhotosByAlbum(albumName)

    suspend fun savePhotoFromUri(uri: Uri, albumName: String = "General", customTitle: String? = null): PhotoEntity? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val id = UUID.randomUUID().toString()
            val fileName = "photo_$id.jpg"
            val internalFile = File(context.filesDir, fileName)

            FileOutputStream(internalFile).use { output ->
                inputStream.copyTo(output)
            }

            val fileSize = internalFile.length()
            val title = customTitle ?: "Photo_${System.currentTimeMillis() / 1000}"
            val photo = PhotoEntity(
                id = id,
                localPath = internalFile.absolutePath,
                remoteUrl = null,
                title = title,
                albumName = albumName,
                fileSize = fileSize,
                isSynced = true
            )
            dao.insertPhoto(photo)
            dao.insertAlbum(AlbumEntity(id = albumName, name = albumName, coverPhotoPath = photo.localPath))
            return@withContext photo
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        }
    }

    suspend fun updatePhoto(photo: PhotoEntity) = dao.updatePhoto(photo)

    suspend fun deletePhoto(photo: PhotoEntity) = withContext(Dispatchers.IO) {
        if (photo.localPath.isNotBlank()) {
            val file = File(photo.localPath)
            if (file.exists()) file.delete()
        }
        dao.deletePhoto(photo.id)
    }

    suspend fun createAlbum(name: String) = withContext(Dispatchers.IO) {
        val album = AlbumEntity(id = name, name = name)
        dao.insertAlbum(album)
    }

    suspend fun deleteAlbum(id: String) = dao.deleteAlbum(id)
}