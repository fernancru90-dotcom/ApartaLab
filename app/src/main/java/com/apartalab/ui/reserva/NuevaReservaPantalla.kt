package com.apartalab.ui.reserva

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apartalab.data.model.Recurso
import com.apartalab.ui.AppViewModelFactory
import com.apartalab.ui.catalogo.DatoConIcono
import com.apartalab.ui.catalogo.IconoRecurso
import com.apartalab.ui.comun.fechaAMilisUtc
import com.apartalab.ui.comun.formato12Horas
import com.apartalab.ui.comun.formatoLargo
import com.apartalab.ui.comun.milisUtcAFecha
import java.time.LocalDate
import java.time.LocalTime

/** Diálogo que está abierto en el formulario. */
private enum class DialogoAbierto { FECHA, HORA_INICIO, HORA_FIN }

/** Formulario para apartar el recurso elegido en el catálogo. */
@Composable
fun NuevaReservaPantalla(
    onReservaCreada: () -> Unit,
    viewModel: NuevaReservaViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var dialogo by rememberSaveable { mutableStateOf<DialogoAbierto?>(null) }

    // Cuando el ViewModel avisa que la reserva se creó, la raíz muestra el Snackbar y navega.
    LaunchedEffect(estado.reservaCreada) {
        if (estado.reservaCreada) onReservaCreada()
    }

    if (estado.cargandoRecurso) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val recurso = estado.recurso
    if (recurso == null) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No encontramos este recurso. Regresa al catálogo y elige otro.")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EncabezadoRecurso(recurso)

        Text("Datos de quien aparta", style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(
            value = estado.nombre,
            onValueChange = viewModel::cambiarNombre,
            label = { Text("Nombre completo") },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = estado.matricula,
            onValueChange = viewModel::cambiarMatricula,
            label = { Text("Matrícula") },
            supportingText = { Text("Solo letras y números, de 6 a 12 caracteres") },
            leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Fecha y horario", style = MaterialTheme.typography.titleSmall)
        CampoSeleccion(
            etiqueta = "Fecha",
            valor = estado.fecha?.formatoLargo().orEmpty(),
            icono = Icons.Outlined.CalendarMonth,
            onClick = { dialogo = DialogoAbierto.FECHA },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoSeleccion(
                etiqueta = "Inicio",
                valor = estado.horaInicio?.formato12Horas().orEmpty(),
                icono = Icons.Outlined.Schedule,
                onClick = { dialogo = DialogoAbierto.HORA_INICIO },
                modifier = Modifier.weight(1f)
            )
            CampoSeleccion(
                etiqueta = "Fin",
                valor = estado.horaFin?.formato12Horas().orEmpty(),
                icono = Icons.Outlined.Schedule,
                onClick = { dialogo = DialogoAbierto.HORA_FIN },
                modifier = Modifier.weight(1f)
            )
        }

        estado.mensajeError?.let { MensajeError(it) }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = viewModel::guardar,
            enabled = !estado.guardando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (estado.guardando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(12.dp))
                Text("Guardando…")
            } else {
                Text("Confirmar reserva")
            }
        }
    }

    when (dialogo) {
        DialogoAbierto.FECHA -> DialogoFecha(
            fechaInicial = estado.fecha,
            onAceptar = { viewModel.cambiarFecha(it); dialogo = null },
            onCancelar = { dialogo = null }
        )
        DialogoAbierto.HORA_INICIO -> DialogoHora(
            titulo = "Hora de inicio",
            horaInicial = estado.horaInicio ?: LocalTime.of(9, 0),
            onAceptar = { viewModel.cambiarHoraInicio(it); dialogo = null },
            onCancelar = { dialogo = null }
        )
        DialogoAbierto.HORA_FIN -> DialogoHora(
            titulo = "Hora de fin",
            // Si ya hay hora de inicio, se propone una hora después.
            horaInicial = estado.horaFin ?: estado.horaInicio?.plusHours(1) ?: LocalTime.of(10, 0),
            onAceptar = { viewModel.cambiarHoraFin(it); dialogo = null },
            onCancelar = { dialogo = null }
        )
        null -> Unit
    }
}

@Composable
private fun EncabezadoRecurso(recurso: Recurso) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoRecurso(recurso)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Vas a apartar",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(recurso.nombre, style = MaterialTheme.typography.titleMedium)
                DatoConIcono(Icons.Outlined.Place, recurso.ubicacion)
            }
        }
    }
}

/**
 * Campo de solo lectura que abre un diálogo al tocarlo.
 * Una capa transparente encima recibe el toque, porque el TextField lo consumiría.
 */
@Composable
private fun CampoSeleccion(
    etiqueta: String,
    valor: String,
    icono: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            placeholder = { Text("Elegir") },
            leadingIcon = { Icon(icono, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            Modifier
                .matchParentSize()
                .clickable(onClickLabel = "Elegir $etiqueta", onClick = onClick)
        )
    }
}

@Composable
private fun MensajeError(mensaje: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            // TalkBack lee el error en cuanto aparece.
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text(mensaje, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Calendario de Material 3 que solo permite elegir de hoy en adelante. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoFecha(
    fechaInicial: LocalDate?,
    onAceptar: (LocalDate) -> Unit,
    onCancelar: () -> Unit
) {
    val hoy = remember { LocalDate.now() }
    val fechasPermitidas = remember(hoy) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                !milisUtcAFecha(utcTimeMillis).isBefore(hoy)

            override fun isSelectableYear(year: Int): Boolean = year >= hoy.year
        }
    }
    val estadoFecha = rememberDatePickerState(
        initialSelectedDateMillis = fechaInicial?.let(::fechaAMilisUtc),
        selectableDates = fechasPermitidas
    )

    DatePickerDialog(
        onDismissRequest = onCancelar,
        confirmButton = {
            TextButton(
                onClick = { estadoFecha.selectedDateMillis?.let { onAceptar(milisUtcAFecha(it)) } },
                enabled = estadoFecha.selectedDateMillis != null
            ) { Text("Aceptar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    ) {
        DatePicker(
            state = estadoFecha,
            title = { Text("Elige la fecha", Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)) },
            headline = {
                Text(
                    estadoFecha.selectedDateMillis?.let { milisUtcAFecha(it).formatoLargo() } ?: "Sin fecha",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp)
                )
            },
            showModeToggle = false
        )
    }
}

/** Reloj de Material 3 dentro de un AlertDialog. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoHora(
    titulo: String,
    horaInicial: LocalTime,
    onAceptar: (LocalTime) -> Unit,
    onCancelar: () -> Unit
) {
    val estadoHora = rememberTimePickerState(
        initialHour = horaInicial.hour,
        initialMinute = horaInicial.minute,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimePicker(state = estadoHora)
            }
        },
        confirmButton = {
            TextButton(onClick = { onAceptar(LocalTime.of(estadoHora.hour, estadoHora.minute)) }) {
                Text("Aceptar")
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
