package com.hash3.ramram.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hash3.ramram.data.local.AlbumEntity
import com.hash3.ramram.data.local.PhotoEntity
import com.hash3.ramram.data.repository.PhotoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PhotoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhotoRepository(application)

    val allPhotos: StateFlow<List<PhotoEntity>> = repository.allPhotos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritePhotos: StateFlow<List<PhotoEntity>> = repository.favoritePhotos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAlbums: StateFlow<List<AlbumEntity>> = repository.allAlbums
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<PhotoEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.allPhotos
            else repository.searchPhotos(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initializeSeedDataIfEmpty()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addPhoto(uri: Uri, albumName: String = "General", title: String? = null) {
        viewModelScope.launch {
            repository.savePhotoFromUri(uri, albumName, title)
        }
    }

    fun toggleFavorite(photo: PhotoEntity) {
        viewModelScope.launch {
            repository.updatePhoto(photo.copy(isFavorite = !photo.isFavorite))
        }
    }

    fun updatePhotoDetails(photo: PhotoEntity, newTitle: String, newAlbum: String, newDesc: String) {
        viewModelScope.launch {
            repository.updatePhoto(photo.copy(title = newTitle, albumName = newAlbum, description = newDesc))
        }
    }

    fun deletePhoto(photo: PhotoEntity) {
        viewModelScope.launch {
            repository.deletePhoto(photo)
        }
    }

    fun createAlbum(name: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repository.createAlbum(name)
            }
        }
    }

    fun getPhotosForAlbum(albumName: String): Flow<List<PhotoEntity>> {
        return if (albumName == "All") repository.allPhotos else repository.getPhotosByAlbum(albumName)
    }

    fun getPhotoById(id: String): Flow<PhotoEntity?> = repository.getPhotoById(id)
}