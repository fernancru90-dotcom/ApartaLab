package com.apartalab

import com.apartalab.data.model.EstadoReserva
import com.apartalab.data.model.Recurso
import com.apartalab.data.model.Reserva
import com.apartalab.data.model.ReservaConRecurso
import com.apartalab.data.model.TipoRecurso
import com.apartalab.ui.comun.formato12Horas
import com.apartalab.ui.comun.formatoLargo
import com.apartalab.ui.comun.milisUtcAFecha
import com.apartalab.ui.comun.fechaAMilisUtc
import com.apartalab.ui.misreservas.EstadoVisible
import com.apartalab.ui.misreservas.separarReservas
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Pruebas de la separación Próximas/Historial y de los formatos de fecha y hora. */
class MisReservasTest {

    private val ahora = LocalDateTime.of(2026, 12, 1, 10, 0)
    private val hoy = ahora.toLocalDate()
    private val recurso = Recurso(1, "Laboratorio de Redes", TipoRecurso.LABORATORIO, "Edificio D", 20, "")

    private fun reserva(id: Long, fecha: LocalDate, inicio: Int, fin: Int, estado: EstadoReserva = EstadoReserva.ACTIVA) =
        ReservaConRecurso(
            Reserva(id, 1, "Ana Sofía", "L20140832", fecha.toEpochDay(), inicio * 60, fin * 60, estado),
            recurso
        )

    @Test
    fun separa_proximas_enCurso_finalizadas_y_canceladas() {
        val estado = separarReservas(
            listOf(
                reserva(1, hoy.plusDays(2), 9, 10),
                reserva(2, hoy, 9, 11),                         // en curso: sigue en Próximas
                reserva(3, hoy, 8, 9),                          // ya terminó
                reserva(4, hoy.plusDays(1), 12, 13, EstadoReserva.CANCELADA)
            ),
            ahora
        )
        assertEquals(listOf(2L, 1L), estado.proximas.map { it.id })
        assertEquals(listOf(4L, 3L), estado.historial.map { it.id })
        assertEquals(EstadoVisible.CANCELADA, estado.historial[0].estado)
        assertEquals(EstadoVisible.FINALIZADA, estado.historial[1].estado)
    }

    @Test
    fun formatos_en_espanol_de_mexico() {
        assertEquals("martes, 1 de diciembre de 2026", hoy.formatoLargo())
        assertEquals("10:00 a. m.", LocalTime.of(10, 0).formato12Horas())
        assertEquals("12:30 p. m.", LocalTime.of(12, 30).formato12Horas())
        assertEquals("12:05 a. m.", LocalTime.of(0, 5).formato12Horas())
    }

    @Test
    fun conversion_utc_del_datepicker_no_recorre_el_dia() {
        assertEquals(hoy, milisUtcAFecha(fechaAMilisUtc(hoy)))
    }
}
