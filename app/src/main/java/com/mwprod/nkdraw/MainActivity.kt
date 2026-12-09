package com.mwprod.nkdraw

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mwprod.nkdraw.ui.theme.NkDrawTheme

/** Única Activity de la aplicación: toda la navegación se resuelve dentro de Compose. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Pantalla completa de borde a borde: la cámara ocupa también las zonas de las barras del sistema.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            NkDrawTheme {
                NkDrawApp()
            }
        }
    }
}
