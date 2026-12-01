package com.apartalab.ui.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apartalab.data.model.Recurso
import com.apartalab.data.model.TipoRecurso
import com.apartalab.data.repository.ReservasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Filtros del catálogo. [tipo] nulo significa "todos". */
enum class FiltroCatalogo(val etiqueta: String, val tipo: TipoRecurso?) {
    TODOS("Todos", null),
    LABORATORIOS("Laboratorios", TipoRecurso.LABORATORIO),
    PROYECTORES("Proyectores", TipoRecurso.PROYECTOR),
    CANCHAS("Canchas", TipoRecurso.CANCHA)
}

data class CatalogoUiState(
    val filtro: FiltroCatalogo = FiltroCatalogo.TODOS,
    val recursos: List<Recurso> = emptyList(),
    val cargando: Boolean = true
)

/**
 * ViewModel del catálogo.
 *
 * Patrón Observer:
 *   Room emite una lista nueva cada vez que cambia la tabla "recursos"
 *   → el Flow repositorio.recursos la recibe
 *   → combine la mezcla con el filtro elegido y stateIn la guarda en un StateFlow (uiState)
 *   → la pantalla lo observa con collectAsStateWithLifecycle y se recompone sola.
 * WhileSubscribed(5000) mantiene la suscripción 5 segundos después de que la pantalla
 * deja de observar (por ejemplo, al girar el teléfono) para no repetir la consulta.
 *
 * Patrón Repository: este ViewModel solo conoce la interfaz ReservasRepository;
 * no sabe que los datos vienen de Room.
 */
class CatalogoViewModel(repositorio: ReservasRepository) : ViewModel() {

    private val filtro = MutableStateFlow(FiltroCatalogo.TODOS)

    val uiState: StateFlow<CatalogoUiState> =
        combine(repositorio.recursos, filtro) { recursos, filtroActual ->
            CatalogoUiState(
                filtro = filtroActual,
                recursos = recursos.filter { filtroActual.tipo == null || it.tipo == filtroActual.tipo },
                cargando = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CatalogoUiState()
        )

    fun cambiarFiltro(nuevoFiltro: FiltroCatalogo) {
        filtro.value = nuevoFiltro
    }
}
