package com.apartalab.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.apartalab.data.model.Reserva
import com.apartalab.data.model.ReservaConRecurso
import kotlinx.coroutines.flow.Flow

/**
 * Acceso a la tabla de reservas.
 * Es una clase abstracta (y no una interfaz) para poder escribir
 * insertarSiNoHayEmpalme con cuerpo propio y marcarla con @Transaction.
 */
@Dao
abstract class ReservaDao {

    /** Observa todas las reservas con su recurso, de la fecha y hora más reciente a la más antigua. */
    @Transaction
    @Query("SELECT * FROM reservas ORDER BY fechaEpochDay DESC, horaInicioMin DESC")
    abstract fun observarConRecurso(): Flow<List<ReservaConRecurso>>

    @Insert
    abstract suspend fun insertar(reserva: Reserva): Long

    /** Marca la reserva como cancelada. 'CANCELADA' es el texto que guarda Converters. */
    @Query("UPDATE reservas SET estado = 'CANCELADA' WHERE id = :id")
    abstract suspend fun cancelar(id: Long)

    /**
     * Cuenta las reservas ACTIVAS del mismo recurso y la misma fecha que se empalman
     * con el horario dado. Dos horarios se empalman cuando uno empieza antes de que
     * el otro termine y termina después de que el otro empieza. Por eso una reserva
     * que empieza justo cuando otra termina (10:00-11:00 y 11:00-12:00) sí se permite.
     */
    @Query(
        """
        SELECT COUNT(*) FROM reservas
        WHERE recursoId = :recursoId
          AND fechaEpochDay = :fecha
          AND estado = 'ACTIVA'
          AND horaInicioMin < :fin
          AND horaFinMin > :inicio
        """
    )
    abstract suspend fun contarEmpalmes(recursoId: Long, fecha: Long, inicio: Int, fin: Int): Int

    /**
     * Revisa los empalmes e inserta dentro de una sola transacción, para que dos
     * solicitudes simultáneas no puedan apartar el mismo horario.
     * Devuelve true si la reserva se insertó.
     */
    @Transaction
    open suspend fun insertarSiNoHayEmpalme(reserva: Reserva): Boolean {
        val empalmes = contarEmpalmes(
            recursoId = reserva.recursoId,
            fecha = reserva.fechaEpochDay,
            inicio = reserva.horaInicioMin,
            fin = reserva.horaFinMin
        )
        if (empalmes > 0) return false
        insertar(reserva)
        return true
    }
}
