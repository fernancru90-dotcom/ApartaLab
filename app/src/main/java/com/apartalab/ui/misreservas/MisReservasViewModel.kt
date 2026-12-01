package com.apartalab.ui.misreservas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apartalab.data.model.EstadoReserva
import com.apartalab.data.model.ReservaConRecurso
import com.apartalab.data.model.TipoRecurso
import com.apartalab.data.repository.ReservasRepository
import com.apartalab.ui.comun.minutosAHora
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Estado que se muestra en el chip de cada reserva. */
enum class EstadoVisible(val etiqueta: String) {
    ACTIVA("Activa"),
    CANCELADA("Cancelada"),
    FINALIZADA("Finalizada")
}

/** Reserva lista para mostrarse: fechas y horas ya convertidas desde Room. */
data class ReservaItem(
    val id: Long,
    val nombreRecurso: String,
    val tipoRecurso: TipoRecurso,
    val fecha: LocalDate,
    val horaInicio: LocalTime,
    val horaFin: LocalTime,
    val nombreSolicitante: String,
    val matricula: String,
    val estado: EstadoVisible
)

data class MisReservasUiState(
    val proximas: List<ReservaItem> = emptyList(),
    val historial: List<ReservaItem> = emptyList(),
    val cargando: Boolean = true
) {
    val sinReservas: Boolean get() = !cargando && proximas.isEmpty() && historial.isEmpty()
}

/**
 * Separa las reservas en "Próximas" e "Historial" según el momento [ahora].
 * - Próximas: activas cuya hora de fin todavía no llega (incluye las que están en curso),
 *   de la más cercana a la más lejana.
 * - Historial: canceladas y activas que ya terminaron (se muestran como "Finalizada"),
 *   de la más reciente a la más antigua.
 * Es una función pura para poder probarla sin Android.
 */
fun separarReservas(lista: List<ReservaConRecurso>, ahora: LocalDateTime): MisReservasUiState {
    val items = lista.map { (reserva, recurso) ->
        val fecha = LocalDate.ofEpochDay(reserva.fechaEpochDay)
        val inicio = minutosAHora(reserva.horaInicioMin)
        val fin = minutosAHora(reserva.horaFinMin)
        val estado = when {
            reserva.estado == EstadoReserva.CANCELADA -> EstadoVisible.CANCELADA
            LocalDateTime.of(fecha, fin).isAfter(ahora) -> EstadoVisible.ACTIVA
            else -> EstadoVisible.FINALIZADA
        }
        ReservaItem(
            id = reserva.id,
            nombreRecurso = recurso.nombre,
            tipoRecurso = recurso.tipo,
            fecha = fecha,
            horaInicio = inicio,
            horaFin = fin,
            nombreSolicitante = reserva.nombreSolicitante,
            matricula = reserva.matricula,
            estado = estado
        )
    }
    val (proximas, historial) = items.partition { it.estado == EstadoVisible.ACTIVA }
    val porFechaYHora = compareBy<ReservaItem>({ it.fecha }, { it.horaInicio })
    return MisReservasUiState(
        proximas = proximas.sortedWith(porFechaYHora),
        historial = historial.sortedWith(porFechaYHora.reversed()),
        cargando = false
    )
}

/**
 * ViewModel de "Mis reservas".
 *
 * Patrón Observer:
 *   Room emite una lista nueva cada vez que cambia la tabla "reservas" (por ejemplo, al crear
 *   o cancelar una) → el Flow repositorio.reservas la recibe → combine la mezcla con un reloj
 *   que emite cada minuto, para que una reserva pase sola de "Próximas" a "Historial" al terminar
 *   → stateIn la guarda en un StateFlow (uiState) → la pantalla lo observa con
 *   collectAsStateWithLifecycle y se recompone.
 * Por eso cancelar() no actualiza la lista a mano: basta con cambiar la base de datos.
 *
 * Patrón Repository: solo conoce la interfaz ReservasRepository, nunca Room.
 */
class MisReservasViewModel(private val repositorio: ReservasRepository) : ViewModel() {

    /** Emite la fecha y hora actuales al suscribirse y después cada minuto. */
    private val reloj: Flow<LocalDateTime> = flow {
        while (true) {
            emit(LocalDateTime.now())
            delay(60_000)
        }
    }

    val uiState: StateFlow<MisReservasUiState> =
        combine(repositorio.reservas, reloj) { reservas, ahora -> separarReservas(reservas, ahora) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MisReservasUiState()
            )

    fun cancelar(id: Long) {
        viewModelScope.launch { repositorio.cancelarReserva(id) }
    }
}
