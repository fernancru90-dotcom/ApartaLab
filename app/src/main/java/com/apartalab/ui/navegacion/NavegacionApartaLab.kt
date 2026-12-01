package com.apartalab.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.apartalab.ui.catalogo.CatalogoPantalla
import com.apartalab.ui.misreservas.MisReservasPantalla
import com.apartalab.ui.privacidad.PrivacidadPantalla
import com.apartalab.ui.reserva.NuevaReservaPantalla

/** Grafo de navegación: qué pantalla corresponde a cada ruta. */
@Composable
fun NavegacionApartaLab(
    navController: NavHostController,
    onReservaCreada: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destino.Catalogo.ruta,
        modifier = modifier
    ) {
        composable(Destino.Catalogo.ruta) {
            CatalogoPantalla(
                onApartar = { recursoId ->
                    navController.navigate(Destino.NuevaReserva.crearRuta(recursoId)) {
                        // Evita abrir el formulario dos veces si se toca rápido el botón.
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Destino.MisReservas.ruta) {
            MisReservasPantalla(
                onIrAlCatalogo = { navController.navegarADestinoPrincipal(Destino.Catalogo) }
            )
        }
        composable(Destino.Privacidad.ruta) {
            PrivacidadPantalla()
        }
        composable(
            route = Destino.NuevaReserva.ruta,
            arguments = listOf(navArgument(Destino.NuevaReserva.ARGUMENTO) { type = NavType.LongType })
        ) {
            NuevaReservaPantalla(onReservaCreada = onReservaCreada)
        }
    }
}

/**
 * Navega a un destino de la barra inferior. Guarda el estado de la pestaña que se deja
 * (saveState) y recupera el de la pestaña a la que se llega (restoreState), por ejemplo,
 * el filtro y el scroll del catálogo. Así la pila no crece al cambiar de pestaña.
 */
fun NavHostController.navegarADestinoPrincipal(destino: Destino) {
    navigate(destino.ruta) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
