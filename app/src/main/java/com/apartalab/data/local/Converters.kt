package com.apartalab.data.local

import androidx.room.TypeConverter
import com.apartalab.data.model.EstadoReserva
import com.apartalab.data.model.TipoRecurso

/**
 * Convierte los enums a texto para guardarlos en Room.
 * Se guarda el nombre de la constante (por ejemplo, "ACTIVA"), que no cambia
 * aunque se reordene el enum. Las consultas de los DAO dependen de esos textos.
 */
class Converters {
    @TypeConverter
    fun tipoRecursoATexto(tipo: TipoRecurso): String = tipo.name

    @TypeConverter
    fun textoATipoRecurso(texto: String): TipoRecurso = TipoRecurso.valueOf(texto)

    @TypeConverter
    fun estadoReservaATexto(estado: EstadoReserva): String = estado.name

    @TypeConverter
    fun textoAEstadoReserva(texto: String): EstadoReserva = EstadoReserva.valueOf(texto)
}
