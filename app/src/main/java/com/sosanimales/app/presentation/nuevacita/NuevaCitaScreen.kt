package com.sosanimales.app.presentation.nuevacita

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.OpcionesCita
import com.sosanimales.app.domain.model.TipoCita
import com.sosanimales.app.domain.model.Veterinario
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.citas.iconoTipoCita
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.etiquetaTipoCita
import com.sosanimales.app.presentation.comun.formato
import com.sosanimales.app.presentation.comun.resolver
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.BotonCargando
import com.sosanimales.app.presentation.componentes.CabeceraSeccion
import com.sosanimales.app.presentation.componentes.DialogoHora
import com.sosanimales.app.presentation.componentes.EstadoContenido
import com.sosanimales.app.presentation.componentes.SelectorDesplegable
import com.sosanimales.app.presentation.componentes.TextoError
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@Composable
fun NuevaCitaScreen(
    onGuardada: () -> Unit,
    viewModel: NuevaCitaViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.guardada) { if (uiState.guardada) onGuardada() }
    NuevaCitaContenido(
        uiState = uiState,
        acciones = AccionesNuevaCita(
            onAnimal = viewModel::onAnimal,
            onTipo = viewModel::onTipo,
            onVeterinario = viewModel::onVeterinario,
            onFecha = viewModel::onFecha,
            onHora = viewModel::onHora,
            onDuracion = viewModel::onDuracion,
            onGuardar = viewModel::onGuardar,
            onReintentar = viewModel::cargarOpciones
        )
    )
}

/** Agrupa los callbacks del formulario para no pasar ocho parámetros sueltos. */
data class AccionesNuevaCita(
    val onAnimal: (Animal) -> Unit = {},
    val onTipo: (TipoCita) -> Unit = {},
    val onVeterinario: (Veterinario) -> Unit = {},
    val onFecha: (LocalDate) -> Unit = {},
    val onHora: (LocalTime) -> Unit = {},
    val onDuracion: (String) -> Unit = {},
    val onGuardar: () -> Unit = {},
    val onReintentar: () -> Unit = {}
)

@Composable
fun NuevaCitaContenido(uiState: NuevaCitaUiState, acciones: AccionesNuevaCita) {
    EstadoContenido(
        cargando = uiState.cargando,
        error = uiState.errorCarga,
        vacio = false,
        onReintentar = acciones.onReintentar
    ) {
        uiState.opciones?.let { FormularioCita(it, uiState, acciones) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FormularioCita(opciones: OpcionesCita, uiState: NuevaCitaUiState, acciones: AccionesNuevaCita) {
    var elegirFecha by rememberSaveable { mutableStateOf(false) }
    var elegirHora by rememberSaveable { mutableStateOf(false) }

    ContenedorAncho(anchoMax = Dimens.anchoFormulario) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(Dimens.espacioL),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioM)
        ) {
            CabeceraSeccion(Seccion.CITAS, stringResource(R.string.nueva_cita_titulo), stringResource(R.string.nueva_cita_texto))

            Text(stringResource(R.string.campo_tipo_cita), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
                opciones.tipos.forEach { tipo ->
                    FilterChip(
                        selected = uiState.tipo == tipo,
                        onClick = { acciones.onTipo(tipo) },
                        label = { Text(stringResource(etiquetaTipoCita(tipo.tipoCita))) },
                        leadingIcon = { Icon(iconoTipoCita(tipo.tipoCita), contentDescription = null, Modifier.size(Dimens.iconoS)) },
                        modifier = Modifier.heightIn(min = Dimens.areaTactilMin)
                    )
                }
            }
            uiState.errorTipo?.let { TextoError(it.resolver()) }

            SelectorDesplegable(
                etiqueta = stringResource(R.string.campo_animal),
                opciones = opciones.animales,
                seleccionada = uiState.animal,
                onSeleccion = acciones.onAnimal,
                texto = { it.nombre },
                error = uiState.errorAnimal?.resolver(),
                modifier = Modifier.fillMaxWidth()
            )
            val formatoVet = stringResource(R.string.veterinario_opcion)
            SelectorDesplegable(
                etiqueta = stringResource(R.string.campo_veterinario),
                opciones = opciones.veterinarios,
                seleccionada = uiState.veterinario,
                onSeleccion = acciones.onVeterinario,
                texto = { formatoVet.format(it.nVet, it.nombreLugar) },
                error = uiState.errorVeterinario?.resolver(),
                modifier = Modifier.fillMaxWidth()
            )

            // Fecha y hora lado a lado; con el peso caben incluso a 360dp.
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
                OutlinedButton(onClick = { elegirFecha = true }, modifier = Modifier.weight(1f).heightIn(min = Dimens.alturaBoton)) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.size(Dimens.espacioS))
                    Text(uiState.fecha?.formato() ?: stringResource(R.string.campo_fecha))
                }
                OutlinedButton(onClick = { elegirHora = true }, modifier = Modifier.weight(1f).heightIn(min = Dimens.alturaBoton)) {
                    Icon(Icons.Filled.Schedule, contentDescription = null)
                    Spacer(Modifier.size(Dimens.espacioS))
                    Text(uiState.hora?.formato() ?: stringResource(R.string.campo_hora))
                }
            }
            uiState.errorFechaHora?.let { TextoError(it.resolver()) }

            OutlinedTextField(
                value = uiState.duracion,
                onValueChange = acciones.onDuracion,
                label = { Text(stringResource(R.string.campo_duracion)) },
                isError = uiState.errorDuracion != null,
                supportingText = uiState.errorDuracion?.let { { Text(it.resolver()) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            uiState.errorGuardar?.let { TextoError(it.resolver()) }

            BotonCargando(
                texto = stringResource(R.string.accion_guardar_cita),
                textoCargando = stringResource(R.string.accion_guardando),
                cargando = uiState.guardando,
                onClick = acciones.onGuardar
            )
        }
    }

    if (elegirFecha) {
        DialogoFecha(
            inicial = uiState.fecha,
            onElegida = {
                acciones.onFecha(it)
                elegirFecha = false
            },
            onCerrar = { elegirFecha = false }
        )
    }
    if (elegirHora) {
        DialogoHora(
            titulo = stringResource(R.string.dialogo_hora_cita),
            inicial = uiState.hora ?: LocalTime.of(10, 0),
            onElegida = {
                acciones.onHora(it)
                elegirHora = false
            },
            onCerrar = { elegirHora = false }
        )
    }
}

/** DatePicker de Material 3. Solo deja elegir desde hoy en adelante. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoFecha(inicial: LocalDate?, onElegida: (LocalDate) -> Unit, onCerrar: () -> Unit) {
    // El DatePicker trabaja en milisegundos UTC.
    val hoyUtc = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = inicial?.atStartOfDay()?.toInstant(ZoneOffset.UTC)?.toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= hoyUtc
        }
    )
    DatePickerDialog(
        onDismissRequest = onCerrar,
        confirmButton = {
            TextButton(onClick = {
                estado.selectedDateMillis?.let { onElegida(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
                    ?: onCerrar()
            }) { Text(stringResource(R.string.accion_aceptar)) }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text(stringResource(R.string.accion_cancelar)) } }
    ) {
        DatePicker(state = estado)
    }
}

@PreviewTamanos
@Composable
private fun NuevaCitaPreview() {
    SosAnimalesTheme(darkTheme = false) {
        NuevaCitaContenido(
            uiState = NuevaCitaUiState(
                cargando = false,
                opciones = OpcionesCita(
                    animales = listOf(Animal(1, "Toby", true, null, null, 1, false)),
                    tipos = listOf(TipoCita("paseo", ""), TipoCita("ducha", ""), TipoCita("consulta", "")),
                    veterinarios = listOf(Veterinario(1001, "Dra. Marta Soler", "C/ Colón 5", "Clínica Colón", 963000111))
                ),
                errorFechaHora = texto(R.string.validacion_fecha_hora),
                errorGuardar = texto(R.string.error_cita_conflicto, "Toby")
            ),
            acciones = AccionesNuevaCita()
        )
    }
}
