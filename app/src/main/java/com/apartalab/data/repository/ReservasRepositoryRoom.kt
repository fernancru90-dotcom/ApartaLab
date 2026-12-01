package com.apartalab.data.repository

import androidx.room.withTransaction
import com.apartalab.data.local.ApartaLabDatabase
import com.apartalab.data.local.DatosEjemplo
import com.apartalab.data.model.Recurso
import com.apartalab.data.model.Reserva
import com.apartalab.data.model.ReservaConRecurso
import com.apartalab.domain.ResultadoValidacion
import com.apartalab.domain.ValidadorReserva
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime

/**
 * Implementación del repositorio con Room (patrón Repository).
 * Es la única clase que conoce la base de datos; los ViewModels reciben la
 * interfaz [ReservasRepository].
 */
class ReservasRepositoryRoom(
    private val baseDeDatos: ApartaLabDatabase,
    private val despachadorIO: CoroutineDispatcher = Dispatchers.IO
) : ReservasRepository {

    private val recursoDao = baseDeDatos.recursoDao()
    private val reservaDao = baseDeDatos.reservaDao()

    // Patrón Observer: Room emite una lista nueva cada vez que cambia la tabla.
    override val recursos: Flow<List<Recurso>> = recursoDao.observarTodos()

    override val reservas: Flow<List<ReservaConRecurso>> = reservaDao.observarConRecurso()

    override suspend fun obtenerRecurso(id: Long): Recurso? =
        withContext(despachadorIO) { recursoDao.obtenerPorId(id) }

    override suspend fun crearReserva(
        recursoId: Long,
        nombre: String,
        matricula: String,
        fecha: LocalDate?,
        horaInicio: LocalTime?,
        horaFin: LocalTime?
    ): ResultadoReserva {
        val validacion = ValidadorReserva.validar(nombre, matricula, fecha, horaInicio, horaFin)
        if (validacion is ResultadoValidacion.Invalida) {
            return ResultadoReserva.Error(validacion.mensaje)
        }
        // Después de validar, los tres valores ya no son nulos.
        val reserva = Reserva(
            recursoId = recursoId,
            nombreSolicitante = nombre.trim(),
            matricula = matricula.trim().uppercase(),
            fechaEpochDay = fecha!!.toEpochDay(),
            horaInicioMin = horaInicio!!.toSecondOfDay() / 60,
            horaFinMin = horaFin!!.toSecondOfDay() / 60
        )
        val insertada = withContext(despachadorIO) { reservaDao.insertarSiNoHayEmpalme(reserva) }
        return if (insertada) {
            ResultadoReserva.Exito
        } else {
            ResultadoReserva.Error("Ese horario ya está apartado para este recurso. Elige otra hora.")
        }
    }

    override suspend fun cancelarReserva(id: Long) {
        withContext(despachadorIO) { reservaDao.cancelar(id) }
    }

    override suspend fun poblarSiEstaVacia() {
        withContext(despachadorIO) {
            // Todo en una transacción: o se insertan todos los datos de ejemplo o ninguno.
            baseDeDatos.withTransaction {
                if (recursoDao.contar() > 0) return@withTransaction
                val ids = recursoDao.insertarTodos(DatosEjemplo.recursos)
                val idsPorNombre = DatosEjemplo.recursos.map { it.nombre }.zip(ids).toMap()
                DatosEjemplo.reservas(idsPorNombre).forEach { reservaDao.insertar(it) }
            }
        }
    }
}
