package com.example.multimediaapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class VideoViewModel(application: Application) : AndroidViewModel(application) {

    // 1. El ExoPlayer vive aquí, en el ViewModel, y sobrevive a las rotaciones.
    val exoPlayer: ExoPlayer = ExoPlayer.Builder(application).build()

    init {
        // Preparamos el MediaItem del vídeo
        val videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
        val mediaItem = MediaItem.fromUri(videoUri)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
    }

    // 2. onCleared se llama cuando el ViewModel es destruido (ya no se necesita).
    // Es el lugar perfecto para liberar los recursos del reproductor.
    override fun onCleared() {
        super.onCleared()
        exoPlayer.release()
    }
}
