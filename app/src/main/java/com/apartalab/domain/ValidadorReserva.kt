package com.apartalab.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Resultado de validar los datos de una reserva. */
sealed class ResultadoValidacion {
    object Valida : ResultadoValidacion()
    data class Invalida(val mensaje: String) : ResultadoValidacion()
}

/**
 * Reglas de negocio para crear una reserva. No depende de Android ni de Room,
 * por eso se puede probar con pruebas unitarias normales.
 */
object ValidadorReserva {

    /** Matrícula: solo letras (sin acentos) y números, de 6 a 12 caracteres. */
    private val formatoMatricula = Regex("^[A-Za-z0-9]{6,12}$")

    /**
     * Valida los datos de una reserva. [ahora] se puede cambiar en las pruebas
     * para no depender de la fecha y hora reales.
     */
    fun validar(
        nombre: String,
        matricula: String,
        fecha: LocalDate?,
        horaInicio: LocalTime?,
        horaFin: LocalTime?,
        ahora: LocalDateTime = LocalDateTime.now()
    ): ResultadoValidacion {
        val nombreLimpio = nombre.trim()
        val matriculaLimpia = matricula.trim()

        return when {
            nombreLimpio.isEmpty() ->
                ResultadoValidacion.Invalida("Escribe el nombre de quien aparta.")
            matriculaLimpia.isEmpty() ->
                ResultadoValidacion.Invalida("Escribe la matrícula.")
            fecha == null ->
                ResultadoValidacion.Invalida("Elige la fecha.")
            horaInicio == null ->
                ResultadoValidacion.Invalida("Elige la hora de inicio.")
            horaFin == null ->
                ResultadoValidacion.Invalida("Elige la hora de fin.")
            !formatoMatricula.matches(matriculaLimpia) ->
                ResultadoValidacion.Invalida("La matrícula solo admite letras y números, de 6 a 12 caracteres.")
            fecha.isBefore(ahora.toLocalDate()) ->
                ResultadoValidacion.Invalida("La fecha no puede ser anterior a hoy.")
            !horaFin.isAfter(horaInicio) ->
                ResultadoValidacion.Invalida("La hora de fin debe ser posterior a la hora de inicio.")
            fecha == ahora.toLocalDate() && horaInicio.isBefore(ahora.toLocalTime()) ->
                ResultadoValidacion.Invalida("La hora de inicio ya pasó. Elige una hora posterior.")
            else -> ResultadoValidacion.Valida
        }
    }
}
