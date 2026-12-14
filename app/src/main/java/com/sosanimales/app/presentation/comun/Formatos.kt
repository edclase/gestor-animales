package com.sosanimales.app.presentation.comun

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sosanimales.app.R
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit

// Fechas y horas con el formato del idioma del dispositivo.

private val FECHA = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
private val FECHA_LARGA = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
private val HORA = DateTimeFormatter.ofPattern("HH:mm")

fun LocalDate.formato(): String = format(FECHA)

fun LocalTime.formato(): String = format(HORA)

fun LocalDate.formatoLargo(): String = format(FECHA_LARGA).replaceFirstChar { it.uppercase() }

/** "Hoy", "Mañana", "En 5 días", "Hace 2 días". */
@Composable
fun LocalDate.relativo(hoy: LocalDate = LocalDate.now()): String {
    val dias = ChronoUnit.DAYS.between(hoy, this).toInt()
    return when {
        dias == 0 -> stringResource(R.string.fecha_hoy)
        dias == 1 -> stringResource(R.string.fecha_manana)
        dias == -1 -> stringResource(R.string.fecha_ayer)
        dias > 1 -> stringResource(R.string.fecha_en_dias, dias)
        else -> stringResource(R.string.fecha_hace_dias, -dias)
    }
}
