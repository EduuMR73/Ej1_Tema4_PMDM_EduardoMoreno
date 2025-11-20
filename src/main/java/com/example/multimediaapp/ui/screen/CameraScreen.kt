package com.example.multimediaapp.ui.screen

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.multimediaapp.ui.viewmodel.GalleryViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    goToGallery: () -> Unit,
    galleryViewModel: GalleryViewModel = viewModel()
) {
    val context = LocalContext.current

    // 1. VOLVEMOS A USAR rememberPermissionState PARA UN SOLO PERMISO
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // 2. LA LÓGICA VUELVE A DEPENDER DEL ESTADO DE UN ÚNICO PERMISO
    if (cameraPermissionState.status.isGranted) {
        // Si el permiso está concedido, mostramos la cámara.
        CameraContent(context, galleryViewModel)
    } else {
        // Si no, mostramos la pantalla de solicitud original.
        PermissionRequestScreen(
            onGrantPermission = { cameraPermissionState.launchPermissionRequest() }
        )
    }
}

@Composable
private fun CameraContent(context: Context, galleryViewModel: GalleryViewModel) {
    val cameraController = remember { LifecycleCameraController(context) }
    val lifecycle = LocalLifecycleOwner.current
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    if (photoUri != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Foto capturada",
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = { photoUri = null },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver a la cámara")
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        controller = cameraController
                        cameraController.bindToLifecycle(lifecycle)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            IconButton(
                onClick = {
                    val newLensFacing = if (cameraController.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    cameraController.cameraSelector = newLensFacing
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Cameraswitch, contentDescription = "Cambiar cámara")
            }

            Button(
                onClick = {
                    takePhoto(context, cameraController) { uri ->
                        photoUri = uri
                        galleryViewModel.loadImages()
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Camera, contentDescription = "Tomar foto")
            }
        }
    }
}

// 3. RESTAURAMOS EL COMPOSABLE DE LA PANTALLA DE PERMISOS A SU VERSIÓN ORIGINAL
@Composable
private fun PermissionRequestScreen(onGrantPermission: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Permiso de cámara requerido")
        Button(onClick = onGrantPermission) {
            Text("Solicitar Permiso")
        }
    }
}


fun takePhoto(
    context: Context,
    cameraController: LifecycleCameraController,
    onPhotoTaken: (Uri) -> Unit
) {
    val filename = "IMG_${System.currentTimeMillis()}.jpg"
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
    }

    val outputOptions = ImageCapture.OutputFileOptions.Builder(
        context.contentResolver,
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues
    ).build()

    cameraController.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val savedUri = outputFileResults.savedUri ?: return
                Log.d("CameraCapture", "Foto guardada en: $savedUri")
                Toast.makeText(context, "Foto guardada", Toast.LENGTH_SHORT).show()
                onPhotoTaken(savedUri)
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e("CameraCapture", "Error al guardar foto: ", exception)
                Toast.makeText(context, "Error al guardar foto", Toast.LENGTH_SHORT).show()
            }
        }
    )
}
