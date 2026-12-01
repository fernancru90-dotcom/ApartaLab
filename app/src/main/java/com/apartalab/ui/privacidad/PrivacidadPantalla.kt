package com.apartalab.ui.privacidad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Una sección del aviso: título y párrafo. */
private data class SeccionAviso(val titulo: String, val texto: String)

private const val ULTIMA_ACTUALIZACION = "30 de noviembre de 2026"

private val introduccion =
    "En ApartaLab respetamos tu privacidad. Este aviso explica qué datos personales usa la " +
        "aplicación, para qué los usa y cómo puedes ejercer tus derechos, conforme a la legislación " +
        "mexicana en materia de protección de datos personales."

private val secciones = listOf(
    SeccionAviso(
        "Responsable",
        "La institución educativa que pone ApartaLab a disposición de su comunidad es la responsable " +
            "del tratamiento de los datos personales que se registran en la aplicación."
    ),
    SeccionAviso(
        "Datos que se recaban",
        "Solo se solicitan dos datos: tu nombre completo y tu matrícula escolar. No se recaban datos " +
            "sensibles, de ubicación, de contacto ni fotografías."
    ),
    SeccionAviso(
        "Finalidad",
        "Tus datos se usan únicamente para gestionar las reservas de laboratorios, proyectores y " +
            "canchas: identificar quién aparta cada recurso, evitar que dos personas aparten el mismo " +
            "horario y mostrar el historial de reservas."
    ),
    SeccionAviso(
        "Almacenamiento",
        "La información se guarda solo en este dispositivo, en una base de datos local. ApartaLab no " +
            "usa internet ni servidores externos, y tus datos no se comparten ni se transfieren a terceros."
    ),
    SeccionAviso(
        "Conservación y eliminación",
        "Tus reservas se conservan en el dispositivo mientras la aplicación esté instalada. Al cancelar " +
            "una reserva, el horario se libera y la reserva queda en tu historial como cancelada. Si " +
            "desinstalas la aplicación o borras sus datos desde la configuración del teléfono, toda la " +
            "información se elimina de forma definitiva."
    ),
    SeccionAviso(
        "Derechos ARCO",
        "Tienes derecho a acceder a tus datos personales, rectificarlos si son inexactos, cancelarlos " +
            "cuando consideres que no se requieren y oponerte a su tratamiento. Puedes consultar tus " +
            "datos en la sección Mis reservas y eliminarlos desinstalando la aplicación o borrando sus datos."
    ),
    SeccionAviso(
        "Contacto",
        "Si tienes dudas sobre este aviso o quieres ejercer tus derechos ARCO, acude a la Coordinación " +
            "Académica de tu institución."
    )
)

/** Aviso de privacidad con scroll y secciones con título. */
@Composable
fun PrivacidadPantalla() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(introduccion, style = MaterialTheme.typography.bodyLarge)
        secciones.forEach { seccion ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    seccion.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics { heading() }
                )
                Text(seccion.texto, style = MaterialTheme.typography.bodyMedium)
            }
        }
        HorizontalDivider()
        Text(
            "Última actualización: $ULTIMA_ACTUALIZACION",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
