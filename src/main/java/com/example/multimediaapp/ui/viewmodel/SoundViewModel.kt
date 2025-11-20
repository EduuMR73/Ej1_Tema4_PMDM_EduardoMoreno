package com.example.multimediaapp.ui.viewmodel

import android.app.Application
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import com.example.multimediaapp.R

// Heredamos de AndroidViewModel para tener acceso al contexto y poder crear el MediaPlayer.
class SoundViewModel(application: Application) : AndroidViewModel(application) {

    // 1. El MediaPlayer es una propiedad del ViewModel, no del Composable.
    private var mediaPlayer: MediaPlayer? = null

    init {
        // Creamos el MediaPlayer una sola vez, cuando se crea el ViewModel.
        mediaPlayer = MediaPlayer.create(application.applicationContext, R.raw.short_sound)
    }

    fun play() {
        // Comprobamos si no se está reproduciendo ya para evitar reinicios.
        if (mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
        }
    }

    fun pause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    // 2. onCleared() se llama automáticamente cuando el ViewModel ya no es necesario.
    // Es el lugar perfecto para liberar recursos y evitar fugas de memoria.
    override fun onCleared() {
        super.onCleared()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
