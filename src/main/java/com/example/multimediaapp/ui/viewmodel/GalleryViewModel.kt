package com.example.multimediaapp.ui.viewmodel

import android.app.Application
import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val _imageUris = MutableStateFlow<List<Uri>>(emptyList())
    val imageUris = _imageUris.asStateFlow()

    init {
        loadImages()
    }

    fun loadImages() {
        viewModelScope.launch {
            _imageUris.value = getImagesFromMediaStore()
        }
    }

    // --- ¡NUEVA FUNCIÓN PARA BORRAR! ---
    fun deleteImage(uri: Uri) {
        viewModelScope.launch {
            try {
                val deletedRows = deleteImageFromMediaStore(uri)
                if (deletedRows > 0) {
                    Log.d("GalleryViewModel", "Imagen eliminada con éxito: $uri")
                    // Si se ha borrado, recargamos la lista para que la UI se actualice
                    loadImages()
                } else {
                    Log.w("GalleryViewModel", "No se pudo eliminar la imagen o no se encontró: $uri")
                }
            } catch (e: Exception) {
                Log.e("GalleryViewModel", "Error al eliminar la imagen: $uri", e)
            }
        }
    }

    private suspend fun getImagesFromMediaStore(): List<Uri> = withContext(Dispatchers.IO) {
        val uris = mutableListOf<Uri>()
        val context = getApplication<Application>().applicationContext
        val contentResolver = context.contentResolver
        val projection = arrayOf(MediaStore.Images.Media._ID)
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                uris.add(
                    ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                )
            }
        }
        return@withContext uris
    }

    private suspend fun deleteImageFromMediaStore(uri: Uri): Int = withContext(Dispatchers.IO) {
        val context = getApplication<Application>().applicationContext
        // Usamos el contentResolver para realizar la operación de borrado.
        // El 'where' clause y los 'selectionArgs' aseguran que solo borremos la imagen correcta.
        return@withContext context.contentResolver.delete(
            uri,
            "${MediaStore.Images.Media._ID} = ?",
            arrayOf(ContentUris.parseId(uri).toString())
        )
    }
}
