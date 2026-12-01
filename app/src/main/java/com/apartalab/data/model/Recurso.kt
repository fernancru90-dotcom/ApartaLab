package com.apartalab.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Recurso que se puede apartar: un laboratorio, un proyector o una cancha.
 * La capacidad (número de personas) es nula en los proyectores.
 */
@Entity(tableName = "recursos")
data class Recurso(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val tipo: TipoRecurso,
    val ubicacion: String,
    val capacidad: Int?,
    val descripcion: String
)
