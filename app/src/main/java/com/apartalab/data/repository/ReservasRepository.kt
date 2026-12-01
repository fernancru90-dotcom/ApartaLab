package com.apartalab.data.repository

import com.apartalab.data.model.Recurso
import com.apartalab.data.model.ReservaConRecurso
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

/** Resultado de intentar crear una reserva. */
sealed class ResultadoReserva {
    object Exito : ResultadoReserva()
    data class Error(val mensaje: String) : ResultadoReserva()
}

/**
 * Patrón Repository: es la única puerta de entrada a los datos.
 * Los ViewModels solo conocen esta interfaz, nunca Room. Así se puede cambiar
 * el origen de los datos (o usar uno falso en pruebas) sin tocar la interfaz de usuario.
 *
 * Patrón Observer: [recursos] y [reservas] son Flow que Room vuelve a emitir cada
 * vez que cambia una tabla. En la parte 3, los ViewModels los convertirán en
 * StateFlow con stateIn, y la interfaz los observará con collectAsStateWithLifecycle.
 */
interface ReservasRepository {

    /** Catálogo completo de recursos, ordenado por tipo y nombre. */
    val recursos: Flow<List<Recurso>>

    /** Todas las reservas con su recurso, de la más reciente a la más antigua. */
    val reservas: Flow<List<ReservaConRecurso>>

    suspend fun obtenerRecurso(id: Long): Recurso?

    /** Valida los datos, revisa empalmes y guarda la reserva si todo está bien. */
    suspend fun crearReserva(
        recursoId: Long,
        nombre: String,
        matricula: String,
        fecha: LocalDate?,
        horaInicio: LocalTime?,
        horaFin: LocalTime?
    ): ResultadoReserva

    suspend fun cancelarReserva(id: Long)

    /** Inserta los datos de ejemplo solo si la base de datos está vacía. */
    suspend fun poblarSiEstaVacia()
}
