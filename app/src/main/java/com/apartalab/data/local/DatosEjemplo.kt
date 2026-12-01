package com.apartalab.data.local

import com.apartalab.data.model.EstadoReserva
import com.apartalab.data.model.Recurso
import com.apartalab.data.model.Reserva
import com.apartalab.data.model.TipoRecurso
import java.time.LocalDate

/**
 * Datos iniciales para que la app no arranque vacía la primera vez.
 * La capacidad es el número de personas; en los proyectores es nula.
 */
object DatosEjemplo {

    const val LAB_COMPUTO_1 = "Laboratorio de Cómputo 1"
    const val LAB_COMPUTO_2 = "Laboratorio de Cómputo 2"
    const val LAB_REDES = "Laboratorio de Redes"
    const val LAB_ELECTRONICA = "Laboratorio de Electrónica"
    const val PROYECTOR_EPSON = "Proyector Epson PowerLite"
    const val PROYECTOR_BENQ = "Proyector BenQ"
    const val CANCHA_FUTBOL = "Cancha de fútbol rápido"
    const val CANCHA_BASQUETBOL = "Cancha de básquetbol"
    const val CANCHA_VOLEIBOL = "Cancha de voleibol"

    val recursos: List<Recurso> = listOf(
        Recurso(
            nombre = LAB_COMPUTO_1,
            tipo = TipoRecurso.LABORATORIO,
            ubicacion = "Edificio C, planta baja, aula C-102",
            capacidad = 30,
            descripcion = "30 computadoras con Windows 11, Office, Visual Studio Code y Android Studio. Cuenta con pantalla interactiva."
        ),
        Recurso(
            nombre = LAB_COMPUTO_2,
            tipo = TipoRecurso.LABORATORIO,
            ubicacion = "Edificio C, primer piso, aula C-204",
            capacidad = 25,
            descripcion = "25 computadoras con Ubuntu, MySQL y PostgreSQL. Ideal para prácticas de programación y bases de datos."
        ),
        Recurso(
            nombre = LAB_REDES,
            tipo = TipoRecurso.LABORATORIO,
            ubicacion = "Edificio D, planta baja, aula D-105",
            capacidad = 20,
            descripcion = "Racks con switches y routers Cisco, cableado estructurado y herramientas para ponchar cable de red."
        ),
        Recurso(
            nombre = LAB_ELECTRONICA,
            tipo = TipoRecurso.LABORATORIO,
            ubicacion = "Edificio D, primer piso, aula D-110",
            capacidad = 24,
            descripcion = "12 mesas de trabajo con osciloscopios, fuentes de alimentación, multímetros y generadores de funciones."
        ),
        Recurso(
            nombre = PROYECTOR_EPSON,
            tipo = TipoRecurso.PROYECTOR,
            ubicacion = "Se presta en Servicios Escolares, Edificio A, planta baja",
            capacidad = null,
            descripcion = "Proyector de 3600 lúmenes con entradas HDMI y VGA. Incluye control remoto y cable HDMI de 3 metros."
        ),
        Recurso(
            nombre = PROYECTOR_BENQ,
            tipo = TipoRecurso.PROYECTOR,
            ubicacion = "Se presta en el mostrador de la Biblioteca Central",
            capacidad = null,
            descripcion = "Proyector Full HD de 3500 lúmenes con bocina integrada. Incluye adaptador de USB-C a HDMI."
        ),
        Recurso(
            nombre = CANCHA_FUTBOL,
            tipo = TipoRecurso.CANCHA,
            ubicacion = "Unidad Deportiva, junto al estacionamiento norte",
            capacidad = 12,
            descripcion = "Pasto sintético con iluminación nocturna y porterías reglamentarias. Para dos equipos de seis jugadores."
        ),
        Recurso(
            nombre = CANCHA_BASQUETBOL,
            tipo = TipoRecurso.CANCHA,
            ubicacion = "Unidad Deportiva, cancha techada",
            capacidad = 10,
            descripcion = "Cancha techada con tableros de acrílico y gradas. Los balones se piden en la caseta de deportes."
        ),
        Recurso(
            nombre = CANCHA_VOLEIBOL,
            tipo = TipoRecurso.CANCHA,
            ubicacion = "Unidad Deportiva, junto a la cancha techada",
            capacidad = 12,
            descripcion = "Cancha al aire libre con red reglamentaria. Para dos equipos de seis jugadores."
        )
    )

    /**
     * Reservas de ejemplo con fechas calculadas a partir de [hoy]: tres activas a futuro y una cancelada.
     * [idsPorNombre] relaciona el nombre de cada recurso con el id que le asignó Room.
     */
    fun reservas(idsPorNombre: Map<String, Long>, hoy: LocalDate = LocalDate.now()): List<Reserva> = listOf(
        Reserva(
            recursoId = idsPorNombre.getValue(LAB_COMPUTO_1),
            nombreSolicitante = "María Fernanda López Hernández",
            matricula = "A01234567",
            fechaEpochDay = hoy.plusDays(1).toEpochDay(),
            horaInicioMin = 10 * 60,
            horaFinMin = 12 * 60
        ),
        Reserva(
            recursoId = idsPorNombre.getValue(PROYECTOR_EPSON),
            nombreSolicitante = "José Luis Ramírez Torres",
            matricula = "2023060145",
            fechaEpochDay = hoy.plusDays(2).toEpochDay(),
            horaInicioMin = 8 * 60,
            horaFinMin = 10 * 60
        ),
        Reserva(
            recursoId = idsPorNombre.getValue(CANCHA_FUTBOL),
            nombreSolicitante = "Diego Alejandro Martínez Cruz",
            matricula = "21310457",
            fechaEpochDay = hoy.plusDays(3).toEpochDay(),
            horaInicioMin = 17 * 60,
            horaFinMin = 18 * 60 + 30
        ),
        Reserva(
            recursoId = idsPorNombre.getValue(LAB_REDES),
            nombreSolicitante = "Ana Sofía Gutiérrez Morales",
            matricula = "L20140832",
            fechaEpochDay = hoy.plusDays(1).toEpochDay(),
            horaInicioMin = 13 * 60,
            horaFinMin = 15 * 60,
            estado = EstadoReserva.CANCELADA
        )
    )
}
