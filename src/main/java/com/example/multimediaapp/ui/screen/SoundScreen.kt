package com.example.multimediaapp.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box // 1. Importamos Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState // 2. Importamos rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll // 3. Importamos verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.multimediaapp.ui.viewmodel.SoundViewModel

@Composable
fun SoundScreen(
    soundViewModel: SoundViewModel = viewModel()
) {
    // 4. Usamos un Box como contenedor principal para centrar el contenido.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center // Esto centra la tarjeta si hay espacio suficiente.
    ) {
        // 5. La Column ahora es "escrolable".
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState()), // ¡AQUÍ ESTÁ LA MAGIA!
            horizontalAlignment = Alignment.CenterHorizontally
            // Ya no necesita el verticalArrangement porque el Box se encarga de centrar.
        ) {
            // Tarjeta que agrupa todo el reproductor.
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Icono grande para representar la música
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Música",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Título de la "canción"
                    Text(
                        text = "Sonido de Notificación",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // "Artista" o descripción
                    Text(
                        text = "Recurso de la App",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // --- FILA DE CONTROLES CORREGIDA ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Botón de Play
                        IconButton(onClick = { soundViewModel.play() }) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Reproducir",
                                modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Botón de Pause
                        IconButton(onClick = { soundViewModel.pause() }) {
                            Icon(
                                imageVector = Icons.Default.PauseCircle,
                                contentDescription = "Pausar",
                                modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
