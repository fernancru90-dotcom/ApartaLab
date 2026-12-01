package com.apartalab

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.apartalab.ui.comun.LocaleMexico
import com.apartalab.ui.marca.PantallaMarca
import com.apartalab.ui.theme.ApartaLabTheme
import kotlinx.coroutines.delay

/** Tiempo que permanece visible la pantalla de marca después del splash. */
private const val DURACION_MARCA_MS = 1_500L

class MainActivity : ComponentActivity() {

    /**
     * La app está solo en español: se fuerza es-MX para que los textos internos de
     * Material 3 (calendario, reloj, a. m./p. m.) salgan en español aunque el teléfono
     * esté en otro idioma.
     */
    override fun attachBaseContext(newBase: Context) {
        val configuracion = Configuration(newBase.resources.configuration).apply { setLocale(LocaleMexico) }
        super.attachBaseContext(newBase.createConfigurationContext(configuracion))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Debe llamarse ANTES de super.onCreate(): muestra el splash del sistema
        // (tema Theme.ApartaLab.Splash) y después aplica el tema normal de la app.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApartaLabTheme {
                MarcaYDespuesApp()
            }
        }
    }
}

/** Muestra la pantalla de marca unos instantes y después la app con su navegación. */
@Composable
private fun MarcaYDespuesApp() {
    // rememberSaveable evita que la marca vuelva a mostrarse al girar el teléfono.
    var mostrarMarca by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (mostrarMarca) {
            delay(DURACION_MARCA_MS)
            mostrarMarca = false
        }
    }

    AnimatedContent(
        targetState = mostrarMarca,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "transicionMarca"
    ) { enMarca ->
        if (enMarca) PantallaMarca() else ApartaLabApp()
    }
}
