package com.apartalab.ui.misreservas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apartalab.ui.AppViewModelFactory
import com.apartalab.ui.catalogo.DatoConIcono
import com.apartalab.ui.comun.formatoHorario
import com.apartalab.ui.comun.formatoLargo
import com.apartalab.ui.comun.icono

/** Pantalla con las reservas separadas en "Próximas" e "Historial". */
@Composable
fun MisReservasPantalla(
    onIrAlCatalogo: () -> Unit,
    viewModel: MisReservasViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    // Se guarda solo el id para que el diálogo sobreviva a un giro de pantalla.
    var idPorCancelar by rememberSaveable { mutableStateOf<Long?>(null) }

    when {
        estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        estado.sinReservas -> EstadoVacio(onIrAlCatalogo)
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            seccion(
                titulo = "Próximas",
                reservas = estado.proximas,
                textoVacio = "No tienes reservas próximas.",
                onCancelar = { idPorCancelar = it }
            )
            item(key = "espacio") { Spacer(Modifier.height(8.dp)) }
            seccion(
                titulo = "Historial",
                reservas = estado.historial,
                textoVacio = "Aquí aparecerán tus reservas pasadas y canceladas.",
                onCancelar = null
            )
        }
    }

    // Si la reserva dejó de estar en "Próximas" (por ejemplo, ya terminó), el diálogo se cierra solo.
    val porCancelar = estado.proximas.firstOrNull { it.id == idPorCancelar }
    if (porCancelar != null) {
        AlertDialog(
            onDismissRequest = { idPorCancelar = null },
            title = { Text("¿Cancelar reserva?") },
            text = {
                Text(
                    "${porCancelar.nombreRecurso}\n" +
                        "${porCancelar.fecha.formatoLargo()}\n" +
                        "${formatoHorario(porCancelar.horaInicio, porCancelar.horaFin)}\n\n" +
                        "El horario quedará libre para otras personas."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelar(porCancelar.id)
                        idPorCancelar = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Sí, cancelar") }
            },
            dismissButton = { TextButton(onClick = { idPorCancelar = null }) { Text("No") } }
        )
    }
}

/** Agrega a la lista un título de sección y sus tarjetas (o un texto si está vacía). */
private fun LazyListScope.seccion(
    titulo: String,
    reservas: List<ReservaItem>,
    textoVacio: String,
    onCancelar: ((Long) -> Unit)?
) {
    item(key = "titulo-$titulo") {
        Text(
            titulo,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() }
        )
    }
    if (reservas.isEmpty()) {
        item(key = "vacio-$titulo") {
            Text(
                textoVacio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        items(reservas, key = { "$titulo-${it.id}" }) { reserva ->
            TarjetaReserva(
                reserva = reserva,
                onCancelar = onCancelar?.let { cancelar -> { cancelar(reserva.id) } }
            )
        }
    }
}

@Composable
private fun TarjetaReserva(reserva: ReservaItem, onCancelar: (() -> Unit)?) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    reserva.tipoRecurso.icono,
                    contentDescription = reserva.tipoRecurso.etiqueta,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    reserva.nombreRecurso,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                ChipEstado(reserva.estado)
            }
            Spacer(Modifier.height(8.dp))
            DatoConIcono(Icons.Outlined.CalendarMonth, reserva.fecha.formatoLargo())
            DatoConIcono(Icons.Outlined.Schedule, formatoHorario(reserva.horaInicio, reserva.horaFin))
            DatoConIcono(Icons.Outlined.Person, reserva.nombreSolicitante)
            DatoConIcono(Icons.Outlined.Badge, "Matrícula: ${reserva.matricula}")
            if (onCancelar != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCancelar,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Cancelar") }
            }
        }
    }
}

/** Etiqueta de color con el estado: Activa, Cancelada o Finalizada. */
@Composable
private fun ChipEstado(estado: EstadoVisible) {
    val (fondo: Color, texto: Color) = when (estado) {
        EstadoVisible.ACTIVA ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        EstadoVisible.CANCELADA ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        EstadoVisible.FINALIZADA ->
            MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(shape = RoundedCornerShape(8.dp), color = fondo, contentColor = texto) {
        Text(
            estado.etiqueta,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EstadoVacio(onIrAlCatalogo: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Outlined.EventBusy,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Aún no tienes reservas",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Explora el catálogo y aparta un laboratorio, un proyector o una cancha en unos cuantos pasos.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onIrAlCatalogo) { Text("Ir al catálogo") }
    }
}
