package com.apartalab.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Reserva (apartado) de un recurso en una fecha y un horario.
 *
 * - fechaEpochDay: días desde el 1 de enero de 1970, obtenido con LocalDate.toEpochDay().
 * - horaInicioMin y horaFinMin: minutos desde la medianoche (por ejemplo, 10:30 = 630).
 * - creadaEn: momento de creación en milisegundos (System.currentTimeMillis()).
 *
 * Si se borra el recurso, sus reservas también se borran (CASCADE).
 */
@Entity(
    tableName = "reservas",
    foreignKeys = [
        ForeignKey(
            entity = Recurso::class,
            parentColumns = ["id"],
            childColumns = ["recursoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recursoId")]
)
data class Reserva(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recursoId: Long,
    val nombreSolicitante: String,
    val matricula: String,
    val fechaEpochDay: Long,
    val horaInicioMin: Int,
    val horaFinMin: Int,
    val estado: EstadoReserva = EstadoReserva.ACTIVA,
    val creadaEn: Long = System.currentTimeMillis()
)
