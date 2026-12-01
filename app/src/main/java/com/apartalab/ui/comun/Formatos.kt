package com.apartalab.ui.comun

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.ui.graphics.vector.ImageVector
import com.apartalab.data.model.TipoRecurso
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Configuración regional de la app: español de México. */
val LocaleMexico: Locale = Locale.forLanguageTag("es-MX")

private val formatoFechaLarga = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", LocaleMexico)

/** Ejemplo: "martes, 1 de diciembre de 2026". */
fun LocalDate.formatoLargo(): String = format(formatoFechaLarga)

/**
 * Ejemplo: "10:00 a. m." o "4:30 p. m.".
 * Se arma a mano porque el texto de a. m./p. m. cambia según la versión de Android.
 */
fun LocalTime.formato12Horas(): String {
    val hora12 = if (hour % 12 == 0) 12 else hour % 12
    val sufijo = if (hour < 12) "a. m." else "p. m."
    return String.format(Locale.ROOT, "%d:%02d %s", hora12, minute, sufijo)
}

/** Ejemplo: "10:00 a. m. – 12:00 p. m.". */
fun formatoHorario(inicio: LocalTime, fin: LocalTime): String =
    "${inicio.formato12Horas()} – ${fin.formato12Horas()}"

/** Ejemplo: "30 personas" o "1 persona". */
fun formatoCapacidad(capacidad: Int): String =
    if (capacidad == 1) "1 persona" else "$capacidad personas"

/**
 * El DatePicker de Material 3 trabaja con milisegundos en UTC (medianoche UTC del día elegido).
 * Por eso se convierte con ZoneOffset.UTC y no con la zona del teléfono; si no, el día podría recorrerse.
 */
fun milisUtcAFecha(milis: Long): LocalDate =
    Instant.ofEpochMilli(milis).atZone(ZoneOffset.UTC).toLocalDate()

/** Conversión inversa: fecha local a milisegundos UTC para el DatePicker. */
fun fechaAMilisUtc(fecha: LocalDate): Long =
    fecha.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

/** Minutos desde la medianoche (como se guardan en Room) a LocalTime. */
fun minutosAHora(minutos: Int): LocalTime = LocalTime.of(minutos / 60, minutos % 60)

/** Ícono de cada tipo de recurso. */
val TipoRecurso.icono: ImageVector
    get() = when (this) {
        TipoRecurso.LABORATORIO -> Icons.Filled.Computer
        TipoRecurso.PROYECTOR -> Icons.Filled.Videocam
        TipoRecurso.CANCHA -> Icons.Filled.SportsSoccer
    }
