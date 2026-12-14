package com.sosanimales.app.presentation.componentes

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sosanimales.app.R
import java.time.LocalTime

/** Diálogo para elegir una hora. TimeInput ocupa poco y cabe bien en móviles pequeños. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoHora(titulo: String, inicial: LocalTime, onElegida: (LocalTime) -> Unit, onCerrar: () -> Unit) {
    val reloj = rememberTimePickerState(inicial.hour, inicial.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(titulo) },
        text = { TimeInput(state = reloj) },
        confirmButton = {
            TextButton(onClick = { onElegida(LocalTime.of(reloj.hour, reloj.minute)) }) { Text(stringResource(R.string.accion_aceptar)) }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text(stringResource(R.string.accion_cancelar)) } }
    )
}
