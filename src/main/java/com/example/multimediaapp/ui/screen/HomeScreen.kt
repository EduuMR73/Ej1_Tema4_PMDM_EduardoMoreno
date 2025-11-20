package com.example.multimediaapp.ui.screen

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.multimediaapp.navegation.Screen
import com.example.multimediaapp.ui.viewmodel.GalleryViewModel

private data class FeatureInfo(
    val screen: Screen,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    verticalScrollState: Float,
    onVerticalScrollChange: (Float) -> Unit,
    horizontalScrollState: Float,
    onHorizontalScrollChange: (Float) -> Unit,
    galleryViewModel: GalleryViewModel = viewModel()
) {
    // --- INICIO DE LA MODIFICACIÓN ---
    // Este LaunchedEffect se ejecuta cuando el composable entra en el árbol de composición
    // (por ejemplo, al iniciar la app o al volver a esta pantalla).
    // Esto asegura que la lista de imágenes esté siempre actualizada.
    LaunchedEffect(key1 = true) {
        galleryViewModel.loadImages()
    }
    // --- FIN DE LA MODIFICACIÓN ---

    val imageUris by galleryViewModel.imageUris.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var imageToDelete by remember { mutableStateOf<Uri?>(null) }


    val vScrollState = rememberScrollState()
    val hScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        vScrollState.scrollTo(verticalScrollState.toInt())
        hScrollState.scrollTo(horizontalScrollState.toInt())
    }

    LaunchedEffect(vScrollState.value) {
        onVerticalScrollChange(vScrollState.value.toFloat())
    }

    LaunchedEffect(hScrollState.value) {
        onHorizontalScrollChange(hScrollState.value.toFloat())
    }

    if (showDeleteDialog && imageToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                imageToDelete = null
            },
            title = { Text("Eliminar imagen") },
            text = { Text("¿Estás seguro de que quieres eliminar esta imagen de forma permanente?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        imageToDelete?.let { galleryViewModel.deleteImage(it) }
                        showDeleteDialog = false
                        imageToDelete = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        imageToDelete = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(vScrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Bienvenido a Multimedia App",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 24.dp)
        )

        Text(
            text = "Esta aplicación te permite reproducir audio, vídeo y capturar imágenes.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        val features = listOf(
            FeatureInfo(Screen.Sound, "Sonido Corto\n(MediaPlayer)"),
            FeatureInfo(Screen.Audio, "Audio Largo\n(ExoPlayer)"),
            FeatureInfo(Screen.Video, "Vídeo Remoto\n(ExoPlayer)"),
            FeatureInfo(Screen.Camera, "Cámara\n(CameraX)")
        )

        features.forEach { feature ->
            FeatureCard(
                icon = feature.screen.icon,
                title = feature.screen.title,
                description = feature.description,
                onClick = { navController.navigate(feature.screen.route) }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- SECCIÓN DE LA GALERÍA MODIFICADA ---
        Text(
            text = "Galería Horizontal",
            style = MaterialTheme.typography.titleMedium,
            // 1. AÑADIMOS textAlign = TextAlign.Center PARA CENTRAR EL TÍTULO
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth() // Hacemos que ocupe todo el ancho para que el centrado funcione
                .padding(vertical = 16.dp)
        )

        // 2. MODIFICAMOS LA LÓGICA DE LA GALERÍA
        if (imageUris.isEmpty()) {
            // Si no hay imágenes, mostramos el texto centrado
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Aún no has tomado ninguna foto.")
            }
        } else {
            // Si hay imágenes, las mostramos en la Row con scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(hScrollState)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                imageUris.forEach { uri ->
                    AsyncImage(
                        model = uri,
                        contentDescription = "Imagen de la galería",
                        modifier = Modifier
                            .width(150.dp)
                            .height(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                imageToDelete = uri
                                showDeleteDialog = true
                            },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(24.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
