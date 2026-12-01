package com.apartalab

import com.apartalab.domain.ResultadoValidacion
import com.apartalab.domain.ValidadorReserva
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Pruebas de las reglas de ValidadorReserva con una fecha y hora "actual" fija. */
class ValidadorReservaTest {

    // "Ahora" fijo: 1 de diciembre de 2026 a las 10:00.
    private val ahora = LocalDateTime.of(2026, 12, 1, 10, 0)
    private val hoy = ahora.toLocalDate()
    private val manana = hoy.plusDays(1)

    private fun validar(
        nombre: String = "María Fernanda López",
        matricula: String = "A01234567",
        fecha: LocalDate? = manana,
        horaInicio: LocalTime? = LocalTime.of(9, 0),
        horaFin: LocalTime? = LocalTime.of(11, 0)
    ) = ValidadorReserva.validar(nombre, matricula, fecha, horaInicio, horaFin, ahora)

    private fun mensajeDe(resultado: ResultadoValidacion): String {
        assertTrue("Se esperaba un resultado inválido", resultado is ResultadoValidacion.Invalida)
        return (resultado as ResultadoValidacion.Invalida).mensaje
    }

    @Test
    fun nombreVacio_esInvalido() {
        assertEquals("Escribe el nombre de quien aparta.", mensajeDe(validar(nombre = "   ")))
    }

    @Test
    fun matriculaVacia_esInvalida() {
        assertEquals("Escribe la matrícula.", mensajeDe(validar(matricula = "")))
    }

    @Test
    fun fechaYHorasNulas_sonInvalidas() {
        assertEquals("Elige la fecha.", mensajeDe(validar(fecha = null)))
        assertEquals("Elige la hora de inicio.", mensajeDe(validar(horaInicio = null)))
        assertEquals("Elige la hora de fin.", mensajeDe(validar(horaFin = null)))
    }

    @Test
    fun matriculaConSimbolosOLongitudIncorrecta_esInvalida() {
        val esperado = "La matrícula solo admite letras y números, de 6 a 12 caracteres."
        assertEquals(esperado, mensajeDe(validar(matricula = "A0-123456")))
        assertEquals(esperado, mensajeDe(validar(matricula = "A123")))
        assertEquals(esperado, mensajeDe(validar(matricula = "A1234567890123")))
    }

    @Test
    fun fechaPasada_esInvalida() {
        assertEquals(
            "La fecha no puede ser anterior a hoy.",
            mensajeDe(validar(fecha = hoy.minusDays(1)))
        )
    }

    @Test
    fun finAntesOIgualAlInicio_esInvalido() {
        val esperado = "La hora de fin debe ser posterior a la hora de inicio."
        assertEquals(
            esperado,
            mensajeDe(validar(horaInicio = LocalTime.of(12, 0), horaFin = LocalTime.of(11, 0)))
        )
        assertEquals(
            esperado,
            mensajeDe(validar(horaInicio = LocalTime.of(12, 0), horaFin = LocalTime.of(12, 0)))
        )
    }

    @Test
    fun horaDeInicioYaPasadaHoy_esInvalida() {
        assertEquals(
            "La hora de inicio ya pasó. Elige una hora posterior.",
            mensajeDe(validar(fecha = hoy, horaInicio = LocalTime.of(9, 0), horaFin = LocalTime.of(11, 0)))
        )
    }

    @Test
    fun datosCorrectos_sonValidos() {
        assertEquals(ResultadoValidacion.Valida, validar())
        // Hoy también es válido si la hora de inicio todavía no pasa.
        assertEquals(
            ResultadoValidacion.Valida,
            validar(fecha = hoy, horaInicio = LocalTime.of(10, 30), horaFin = LocalTime.of(12, 0))
        )
    }
}
