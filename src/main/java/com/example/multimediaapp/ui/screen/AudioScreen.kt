package com.example.multimediaapp.ui.screen

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.ui.PlayerView
import com.example.multimediaapp.R
import com.example.multimediaapp.ui.viewmodel.AudioViewModel

// Anotación necesaria para usar la API de Media3 UI
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun AudioScreen(
    audioViewModel: AudioViewModel = viewModel()
) {
    val context = LocalContext.current

    // --- MANEJO DEL CICLO DE VIDA (YA FUNCIONA CORRECTAMENTE) ---
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                val activity = (context as? Activity)
                // Solo pausamos si la app va a segundo plano, NO si está girando.
                if (activity?.isChangingConfigurations() == false) {
                    audioViewModel.exoPlayer.pause()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // --- DISEÑO CON SCROLL Y ALINEACIÓN CORREGIDA ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        // Cambiamos 'Center' por 'Top' para que en horizontal el contenido
        // empiece desde arriba y no se oculte el reproductor.
        verticalArrangement = Arrangement.Top
    ) {
        // 1. Tarjeta principal que contendrá todo el reproductor
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 2. Imagen de portada (Artwork)
                Image(
                    painter = painterResource(id = R.drawable.album_art),
                    contentDescription = "Portada del álbum",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f) // Imagen cuadrada
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Título de la canción
                Text(
                    text = "SoundHelix Song 1",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 4. Nombre del artista o fuente
                Text(
                    text = "SoundHelix",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 5. El reproductor (AndroidView) integrado en el diseño
                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = audioViewModel.exoPlayer
                            useController = true
                            setShowNextButton(false) // Ocultamos botones que no usamos
                            setShowPreviousButton(false)
                        }
                    }
                )
            }
        }
    }
}
