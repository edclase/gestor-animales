package com.sosanimales.app.presentation.animaldetalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Alimento
import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.AnimalDetalle
import com.sosanimales.app.domain.model.Chip
import com.sosanimales.app.domain.model.VacunaAplicada
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.formato
import com.sosanimales.app.presentation.componentes.CabeceraSeccion
import com.sosanimales.app.presentation.componentes.EstadoContenido
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import java.time.LocalDate

@Composable
fun AnimalDetalleScreen(viewModel: AnimalDetalleViewModel = viewModel(factory = AppViewModelFactory.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AnimalDetalleContenido(uiState, viewModel::cargar)
}

@Composable
fun AnimalDetalleContenido(uiState: AnimalDetalleUiState, onReintentar: () -> Unit) {
    EstadoContenido(
        cargando = uiState.cargando,
        error = uiState.error,
        vacio = false,
        onReintentar = onReintentar
    ) {
        uiState.detalle?.let { FichaAnimal(it) }
    }
}

@Composable
private fun FichaAnimal(detalle: AnimalDetalle) {
    val a = detalle.animal
    ContenedorAncho {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(Dimens.espacioL),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioM)
        ) {
            CabeceraSeccion(
                seccion = Seccion.ANIMALES,
                titulo = a.nombre,
                texto = stringResource(
                    R.string.detalle_estado,
                    stringResource(if (a.adoptado) R.string.animal_adoptado else R.string.animal_disponible),
                    stringResource(if (a.tieneChip) R.string.animal_con_chip else R.string.animal_sin_chip)
                )
            )
            Bloque(stringResource(R.string.bloque_salud)) {
                Dato(stringResource(R.string.dato_alergias), a.alergias ?: stringResource(R.string.ninguna_conocida))
                Dato(stringResource(R.string.dato_medicamentos), a.medicamentos ?: stringResource(R.string.ninguno))
            }
            detalle.chip?.let { chip ->
                Bloque(stringResource(R.string.bloque_chip)) {
                    Dato(stringResource(R.string.dato_numero), chip.nChip.toString())
                    Dato(stringResource(R.string.dato_nombre_registrado), chip.nombreA)
                    Dato(stringResource(R.string.dato_titular), chip.nombreD)
                    Dato(stringResource(R.string.dato_dni_titular), chip.dni.toString())
                    Dato(stringResource(R.string.dato_pasaporte), stringResource(if (chip.pasaporte) R.string.si else R.string.no))
                }
            }
            Bloque(stringResource(R.string.bloque_alimentacion)) {
                if (detalle.alimentos.isEmpty()) {
                    Text(stringResource(R.string.sin_dieta), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                detalle.alimentos.forEach { Dato(it.tAlimento, stringResource(R.string.alimento_valor, it.descripcion, it.tamano)) }
            }
            Bloque(stringResource(R.string.bloque_vacunas)) {
                if (detalle.vacunas.isEmpty()) {
                    Text(stringResource(R.string.sin_vacunas), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    TablaVacunas(detalle.vacunas)
                }
            }
        }
    }
}

@Composable
private fun Bloque(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(Dimens.espacioL), verticalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() }
            )
            contenido()
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioM)) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.4f))
        Text(valor, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.6f))
    }
}

/** Tabla con pesos: las columnas se reparten el ancho disponible, así nunca hay scroll horizontal. */
@Composable
private fun TablaVacunas(vacunas: List<VacunaAplicada>) {
    Column {
        FilaTabla(stringResource(R.string.tabla_vacuna), stringResource(R.string.tabla_fecha), stringResource(R.string.tabla_dosis), cabecera = true)
        HorizontalDivider()
        vacunas.forEach { FilaTabla(it.nVacuna, it.fecha.formato(), it.nDosis.toString()) }
    }
}

@Composable
private fun FilaTabla(vacuna: String, fecha: String, dosis: String, cabecera: Boolean = false) {
    val estilo = if (cabecera) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium
    val peso = if (cabecera) FontWeight.SemiBold else FontWeight.Normal
    Row(Modifier.heightIn(min = Dimens.iconoL), verticalAlignment = Alignment.CenterVertically) {
        Text(vacuna, style = estilo, fontWeight = peso, modifier = Modifier.weight(0.5f))
        Text(fecha, style = estilo, fontWeight = peso, modifier = Modifier.weight(0.3f))
        Text(dosis, style = estilo, fontWeight = peso, modifier = Modifier.weight(0.2f))
    }
}

@PreviewTamanos
@Composable
private fun AnimalDetallePreview() {
    SosAnimalesTheme(darkTheme = false) {
        AnimalDetalleContenido(
            uiState = AnimalDetalleUiState(
                cargando = false,
                detalle = AnimalDetalle(
                    animal = Animal(2, "Luna", true, "Pollo", "Apoquel 16 mg", 22222222, false),
                    chip = Chip(22222222, "Luna", "Protectora SOS", 87654321, false),
                    alimentos = listOf(Alimento("Pienso", "Pienso hipoalergénico de salmón", "Pequeño")),
                    vacunas = listOf(VacunaAplicada(1, "Rabia", LocalDate.of(2025, 11, 20), 1))
                )
            ),
            onReintentar = {}
        )
    }
}
