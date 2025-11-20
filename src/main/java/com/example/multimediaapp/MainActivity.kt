package com.example.multimediaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.example.multimediaapp.navegation.AppNavigation // Corregido el import
import com.example.multimediaapp.ui.theme.MultimediaAppTheme
import com.example.multimediaapp.utils.ThemePreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Se obtiene el contexto de la forma recomendada en Compose
            val context = LocalContext.current
            // 'remember' evita que ThemePreferences se cree en cada recomposición
            val themePreferences = remember { ThemePreferences(context) }
            val isDarkMode by themePreferences.isDarkMode.collectAsState(initial = false)

            MultimediaAppTheme(darkTheme = isDarkMode) {
                // Se llama al Composable que contiene toda la navegación de la app
                AppNavigation()
            }
        }
    }
}
