package com.apartalab

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.apartalab.ui.navegacion.Destino
import com.apartalab.ui.navegacion.DestinoInferior
import com.apartalab.ui.navegacion.NavegacionApartaLab
import com.apartalab.ui.navegacion.navegarADestinoPrincipal
import kotlinx.coroutines.launch

/**
 * Raíz de la interfaz: un solo Scaffold con barra superior, barra de navegación inferior,
 * Snackbar y el NavHost. Las pantallas internas no tienen Scaffold propio, así los insets
 * de edge-to-edge se aplican una sola vez.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApartaLabApp() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()

    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoNav = entradaActual?.destination
    val destinoActual = Destino.desdeRuta(destinoNav?.route) ?: Destino.Catalogo
    val enNuevaReserva = destinoActual == Destino.NuevaReserva

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(destinoActual.titulo) },
                navigationIcon = {
                    if (enNuevaReserva) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                        }
                    }
                }
            )
        },
        bottomBar = {
            // En Nueva reserva se oculta la barra inferior.
            if (!enNuevaReserva) {
                NavigationBar {
                    DestinoInferior.entries.forEach { item ->
                        val seleccionado = destinoNav?.hierarchy?.any { it.route == item.destino.ruta } == true
                        NavigationBarItem(
                            selected = seleccionado,
                            onClick = { navController.navegarADestinoPrincipal(item.destino) },
                            icon = {
                                Icon(
                                    if (seleccionado) item.iconoSeleccionado else item.iconoNormal,
                                    contentDescription = null
                                )
                            },
                            label = { Text(item.etiqueta) }
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { relleno ->
        NavegacionApartaLab(
            navController = navController,
            onReservaCreada = {
                // Primero se cierra el formulario (vuelve al catálogo) y luego se cambia de pestaña,
                // para que el formulario no quede guardado en el estado de la pestaña Catálogo.
                navController.popBackStack(Destino.Catalogo.ruta, inclusive = false)
                navController.navegarADestinoPrincipal(Destino.MisReservas)
                alcance.launch { snackbarHostState.showSnackbar("Reserva confirmada") }
            },
            modifier = Modifier
                .padding(relleno)
                .consumeWindowInsets(relleno)
        )
    }
}
