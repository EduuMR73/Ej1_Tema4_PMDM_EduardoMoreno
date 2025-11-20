package com.example.multimediaapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class AudioViewModel(application: Application) : AndroidViewModel(application) {

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(application).build()

    init {
        val mediaItem = MediaItem.fromUri("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
    }

    // onCleared es el único lugar donde necesitamos intervenir en el ciclo de vida
    // para liberar los recursos cuando el ViewModel es destruido.
    override fun onCleared() {
        super.onCleared()
        // ¡Crucial! Libera el reproductor cuando ya no se necesita.
        exoPlayer.release()
    }
}
