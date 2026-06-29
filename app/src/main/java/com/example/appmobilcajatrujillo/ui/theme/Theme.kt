package com.example.appmobilcajatrujillo.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Esquema claro (Principal para Caja Trujillo)
private val LightColorScheme = lightColorScheme(
    primary          = CajaRojo,
    onPrimary        = Color.White,
    primaryContainer = CajaRojo.copy(alpha = 0.1f),

    secondary        = CajaAzul,
    onSecondary      = Color.White,

    background       = CajaFondo,
    onBackground     = NegroTexto,

    surface          = CajaBlanco,
    onSurface        = NegroTexto,
    surfaceVariant   = GrisSurface,
    onSurfaceVariant = GrisTexto,

    outline          = GrisBorde,
    error            = RojoError,
    onError          = Color.White
)

// Esquema oscuro
private val DarkColorScheme = darkColorScheme(
    primary          = CajaRojo,
    onPrimary        = Color.White,
    
    secondary        = CajaAzulClaro,
    onSecondary      = Color.White,

    background       = Color(0xFF121212),
    onBackground     = Color.White,

    surface          = Color(0xFF1E1E1E),
    onSurface        = Color.White,
    
    outline          = Color(0xFF333333)
)

@Composable
fun AppmobilcajatrujilloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = (if (darkTheme) Color(0xFF121212) else CajaRojo).toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme && false // Mantener íconos claros sobre rojo
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
