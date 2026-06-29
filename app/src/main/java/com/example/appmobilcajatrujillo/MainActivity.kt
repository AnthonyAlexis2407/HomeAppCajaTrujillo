package com.example.appmobilcajatrujillo

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.example.appmobilcajatrujillo.data.remote.RetrofitClient
import com.example.appmobilcajatrujillo.data.remote.SupabaseConfig
import com.example.appmobilcajatrujillo.navigation.AppNavGraph
import com.example.appmobilcajatrujillo.ui.screens.NotificationPermissionScreen
import com.example.appmobilcajatrujillo.ui.theme.AppmobilcajatrujilloTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // Launcher para el permiso de notificaciones (sólo Android 13+)
    private var onPermissionResult: ((Boolean) -> Unit)? = null

    private val notifPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            onPermissionResult?.invoke(granted)
            onPermissionResult = null
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Auto-detectar la URL del backend en un hilo de IO
        // para que funcione en cualquier red WiFi sin cambiar IPs
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SupabaseConfig.autoDetectBaseUrl(this@MainActivity)
                RetrofitClient.resetApis()
                Log.i("MainActivity", "Backend detectado en: ${SupabaseConfig.BASE_URL}")
            } catch (e: Exception) {
                Log.e("MainActivity", "Error detectando backend: ${e.message}")
            }
        }
        setContent {
            AppmobilcajatrujilloTheme {
                // En Android 13+ mostramos la pantalla de permiso de notificaciones antes de navegar
                var notifHandled by remember { mutableStateOf(Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) }

                if (!notifHandled) {
                    NotificationPermissionScreen(
                        onAllow = {
                            onPermissionResult = { notifHandled = true }
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        onSkip = { notifHandled = true }
                    )
                } else {
                    val navController = rememberNavController()
                    AppNavGraph(navController = navController)
                }
            }
        }
    }
}