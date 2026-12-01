package com.apartalab.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.apartalab.ApartaLabApplication
import com.apartalab.ui.catalogo.CatalogoViewModel
import com.apartalab.ui.misreservas.MisReservasViewModel
import com.apartalab.ui.reserva.NuevaReservaViewModel

/**
 * Fábrica única de ViewModels de la app. Tiene un initializer por cada ViewModel.
 *
 * Patrón Repository: cada ViewModel recibe la interfaz ReservasRepository que vive en
 * ApartaLabApplication; ninguno crea ni conoce la base de datos de Room.
 *
 * Uso en una pantalla: viewModel(factory = AppViewModelFactory.Factory)
 */
object AppViewModelFactory {

    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            CatalogoViewModel(apartaLabApplication().repositorio)
        }
        initializer {
            // createSavedStateHandle() trae los argumentos de la ruta, como recursoId.
            NuevaReservaViewModel(createSavedStateHandle(), apartaLabApplication().repositorio)
        }
        initializer {
            MisReservasViewModel(apartaLabApplication().repositorio)
        }
    }
}

/** Obtiene la instancia de ApartaLabApplication a partir de los CreationExtras. */
private fun CreationExtras.apartaLabApplication(): ApartaLabApplication =
    this[APPLICATION_KEY] as ApartaLabApplication
