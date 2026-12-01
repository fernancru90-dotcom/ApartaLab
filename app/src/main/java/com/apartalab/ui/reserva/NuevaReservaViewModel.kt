package com.apartalab.ui.reserva

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apartalab.data.model.Recurso
import com.apartalab.data.repository.ReservasRepository
import com.apartalab.data.repository.ResultadoReserva
import com.apartalab.ui.navegacion.Destino
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

/** Estado completo del formulario de nueva reserva. */
data class NuevaReservaUiState(
    val recurso: Recurso? = null,
    val cargandoRecurso: Boolean = true,
    val nombre: String = "",
    val matricula: String = "",
    val fecha: LocalDate? = null,
    val horaInicio: LocalTime? = null,
    val horaFin: LocalTime? = null,
    val mensajeError: String? = null,
    val guardando: Boolean = false,
    val reservaCreada: Boolean = false
)

/**
 * ViewModel del formulario de nueva reserva.
 *
 * Patrón Observer: el estado vive en un MutableStateFlow privado y se expone como
 * StateFlow de solo lectura (uiState). Cada función cambia el estado con update { },
 * el StateFlow emite el valor nuevo y la pantalla, que lo observa con
 * collectAsStateWithLifecycle, se recompone. La pantalla nunca modifica el estado directamente.
 *
 * Patrón Repository: guardar() solo llama a repositorio.crearReserva, que valida con
 * ValidadorReserva y revisa empalmes. El ViewModel no sabe nada de Room ni de SQL.
 */
class NuevaReservaViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorio: ReservasRepository
) : ViewModel() {

    /** Id del recurso elegido; llega como argumento de la ruta nueva_reserva/{recursoId}. */
    private val recursoId: Long = checkNotNull(savedStateHandle[Destino.NuevaReserva.ARGUMENTO])

    private val _uiState = MutableStateFlow(NuevaReservaUiState())
    val uiState: StateFlow<NuevaReservaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val recurso = repositorio.obtenerRecurso(recursoId)
            _uiState.update { it.copy(recurso = recurso, cargandoRecurso = false) }
        }
    }

    // Al cambiar cualquier campo se borra el error anterior, porque ya puede no aplicar.

    fun cambiarNombre(nombre: String) =
        _uiState.update { it.copy(nombre = nombre, mensajeError = null) }

    /** La matrícula se guarda en mayúsculas y sin espacios mientras se escribe. */
    fun cambiarMatricula(matricula: String) =
        _uiState.update {
            it.copy(matricula = matricula.filterNot(Char::isWhitespace).uppercase(), mensajeError = null)
        }

    fun cambiarFecha(fecha: LocalDate) =
        _uiState.update { it.copy(fecha = fecha, mensajeError = null) }

    fun cambiarHoraInicio(hora: LocalTime) =
        _uiState.update { it.copy(horaInicio = hora, mensajeError = null) }

    fun cambiarHoraFin(hora: LocalTime) =
        _uiState.update { it.copy(horaFin = hora, mensajeError = null) }

    fun guardar() {
        val actual = _uiState.value
        if (actual.guardando || actual.reservaCreada) return

        _uiState.update { it.copy(guardando = true, mensajeError = null) }
        viewModelScope.launch {
            val resultado = repositorio.crearReserva(
                recursoId = recursoId,
                nombre = actual.nombre,
                matricula = actual.matricula,
                fecha = actual.fecha,
                horaInicio = actual.horaInicio,
                horaFin = actual.horaFin
            )
            _uiState.update {
                when (resultado) {
                    is ResultadoReserva.Exito -> it.copy(guardando = false, reservaCreada = true)
                    is ResultadoReserva.Error -> it.copy(guardando = false, mensajeError = resultado.mensaje)
                }
            }
        }
    }
}
