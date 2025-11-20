package com.example.multimediaapp.navegation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
// --- ¡AQUÍ ESTÁ LA SOLUCIÓN! ---
// Añadimos la importación para que Kotlin sepa dónde está DrawerContent.
import com.example.multimediaapp.ui.components.DrawerContent
import com.example.multimediaapp.ui.screen.AudioScreen
import com.example.multimediaapp.ui.screen.CameraScreen
import com.example.multimediaapp.ui.screen.HomeScreen
import com.example.multimediaapp.ui.screen.SoundScreen
import com.example.multimediaapp.ui.screen.VideoScreen
import com.example.multimediaapp.utils.ThemePreferences
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Inicio", Icons.Default.Home)
    object Sound : Screen("sound", "Sonido Corto", Icons.Default.VolumeUp)
    object Audio : Screen("audio", "Audio Largo", Icons.Default.MusicNote)
    object Video : Screen("video", "Vídeo", Icons.Default.VideoLibrary)
    object Camera : Screen("camera", "Cámara", Icons.Default.CameraAlt)
}

val screens = listOf(
    Screen.Home,
    Screen.Sound,
    Screen.Audio,
    Screen.Video,
    Screen.Camera
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val themePreferences = remember { ThemePreferences(context) }
    val isDarkMode by themePreferences.isDarkMode.collectAsState(initial = false)

    var verticalScrollState by rememberSaveable { mutableFloatStateOf(0f) }
    var horizontalScrollState by rememberSaveable { mutableFloatStateOf(0f) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent( // Ahora esta línea ya no dará error
                navController = navController,
                onCloseDrawer = { scope.launch { drawerState.close() } },
                isDarkMode = isDarkMode,
                onToggleTheme = {
                    scope.launch {
                        themePreferences.toggleDarkMode(!isDarkMode)
                    }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
                        val currentScreen = screens.find { it.route == currentRoute }
                        Text(currentScreen?.title ?: "Multimedia App")
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            scope.launch {
                                themePreferences.toggleDarkMode(!isDarkMode)
                            }
                        }) {
                            Icon(
                                if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Dark Mode"
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        navController = navController,
                        verticalScrollState = verticalScrollState,
                        onVerticalScrollChange = { verticalScrollState = it },
                        horizontalScrollState = horizontalScrollState,
                        onHorizontalScrollChange = { horizontalScrollState = it }
                    )
                }
                composable(Screen.Sound.route) { SoundScreen() }
                composable(Screen.Audio.route) { AudioScreen() }
                composable(Screen.Video.route) { VideoScreen() }
                composable(Screen.Camera.route) {
                    CameraScreen(
                        goToGallery = {}
                    )
                }
            }
        }
    }
}
