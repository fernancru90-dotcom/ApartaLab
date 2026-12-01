package com.apartalab.data.model

import androidx.room.Embedded
import androidx.room.Relation

/** Una reserva junto con el recurso que aparta, obtenidos en una sola consulta. */
data class ReservaConRecurso(
    @Embedded val reserva: Reserva,
    @Relation(parentColumn = "recursoId", entityColumn = "id")
    val recurso: Recurso
)
