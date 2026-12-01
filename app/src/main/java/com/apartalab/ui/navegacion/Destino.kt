package com.apartalab.ui.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.ui.graphics.vector.ImageVector

/** Rutas de navegación de la app. */
sealed class Destino(val ruta: String, val titulo: String) {
    data object Catalogo : Destino("catalogo", "ApartaLab")
    data object MisReservas : Destino("mis_reservas", "Mis reservas")
    data object Privacidad : Destino("privacidad", "Aviso de privacidad")

    /** Se abre encima de la pantalla actual, sin barra inferior y con flecha de regreso. */
    data object NuevaReserva : Destino("nueva_reserva/{recursoId}", "Nueva reserva") {
        const val ARGUMENTO = "recursoId"
        fun crearRuta(recursoId: Long) = "nueva_reserva/$recursoId"
    }

    companion object {
        val todos: List<Destino> by lazy { listOf(Catalogo, MisReservas, Privacidad, NuevaReserva) }

        fun desdeRuta(ruta: String?): Destino? = todos.firstOrNull { it.ruta == ruta }
    }
}

/** Destinos de la barra de navegación inferior. */
enum class DestinoInferior(
    val destino: Destino,
    val etiqueta: String,
    val iconoSeleccionado: ImageVector,
    val iconoNormal: ImageVector
) {
    CATALOGO(Destino.Catalogo, "Catálogo", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    MIS_RESERVAS(Destino.MisReservas, "Mis reservas", Icons.Filled.EventAvailable, Icons.Outlined.EventAvailable),
    PRIVACIDAD(Destino.Privacidad, "Privacidad", Icons.Filled.PrivacyTip, Icons.Outlined.PrivacyTip)
}
