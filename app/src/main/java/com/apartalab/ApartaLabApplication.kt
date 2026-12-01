package com.apartalab

import android.app.Application
import com.apartalab.data.local.ApartaLabDatabase
import com.apartalab.data.repository.ReservasRepository
import com.apartalab.data.repository.ReservasRepositoryRoom
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Clase Application de ApartaLab (registrada en AndroidManifest.xml con android:name).
 * Crea la base de datos y el repositorio una sola vez y los comparte con toda la app.
 *
 * Para obtener el repositorio desde cualquier Context:
 *     (context.applicationContext as ApartaLabApplication).repositorio
 */
class ApartaLabApplication : Application() {

    /** Alcance de corrutinas de toda la app; SupervisorJob evita que un error cancele las demás tareas. */
    private val alcanceApp = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val baseDeDatos: ApartaLabDatabase by lazy { ApartaLabDatabase.obtener(this) }

    /** Repositorio único de la app. Los ViewModels solo deben conocer esta interfaz. */
    val repositorio: ReservasRepository by lazy { ReservasRepositoryRoom(baseDeDatos) }

    override fun onCreate() {
        super.onCreate()
        // La primera vez que se abre la app, se cargan los datos de ejemplo.
        alcanceApp.launch { repositorio.poblarSiEstaVacia() }
    }
}
