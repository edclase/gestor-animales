package com.sosanimales.app.presentation.theme

import androidx.compose.ui.unit.dp

/** Espaciados y tamaños comunes (en dp). Las pantallas usan estos valores en vez de números sueltos. */
object Dimens {
    // Espaciado (escala de 4 dp)
    val espacioXs = 4.dp
    val espacioS = 8.dp
    val espacioM = 12.dp
    val espacioL = 16.dp
    val espacioXl = 24.dp
    val espacioXxl = 32.dp

    // Accesibilidad: área táctil mínima recomendada por Material y por las pautas de Android.
    val areaTactilMin = 48.dp
    val alturaBoton = 52.dp
    val alturaFila = 64.dp
    val alturaTarjetaSeccion = 132.dp
    val alturaCifra = 96.dp

    // Iconos
    val iconoS = 18.dp
    val iconoM = 24.dp
    val iconoL = 40.dp
    val iconoXl = 48.dp
    val iconoEstado = 56.dp
    val logo = 72.dp

    // Anchos máximos para pantallas anchas (tablet / ordenador)
    val anchoFormulario = 560.dp
    val anchoLista = 840.dp
    val anchoMensaje = 420.dp

    // Puntos de corte del ancho de ventana (clases de tamaño de Material 3)
    val corteMediano = 600.dp
    val corteExpandido = 840.dp
    val corteGrande = 1200.dp

    // Hueco bajo las listas con botón flotante, para que no tape la última fila
    val huecoFab = 96.dp

    val grosorSpinner = 2.5.dp
    val spinnerBoton = 22.dp
}
