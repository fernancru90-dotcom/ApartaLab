package com.apartalab.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.apartalab.data.model.Recurso
import kotlinx.coroutines.flow.Flow

/** Acceso a la tabla de recursos. */
@Dao
interface RecursoDao {

    /**
     * Observa todos los recursos ordenados por tipo (laboratorios, proyectores y
     * canchas, en el mismo orden del enum) y después por nombre.
     * Room vuelve a emitir la lista cada vez que cambia la tabla.
     */
    @Query(
        """
        SELECT * FROM recursos
        ORDER BY CASE tipo
            WHEN 'LABORATORIO' THEN 0
            WHEN 'PROYECTOR' THEN 1
            WHEN 'CANCHA' THEN 2
            ELSE 3
        END, nombre
        """
    )
    fun observarTodos(): Flow<List<Recurso>>

    @Query("SELECT * FROM recursos WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Recurso?

    @Query("SELECT COUNT(*) FROM recursos")
    suspend fun contar(): Int

    /** Inserta varios recursos y devuelve los id generados, en el mismo orden. */
    @Insert
    suspend fun insertarTodos(recursos: List<Recurso>): List<Long>
}
