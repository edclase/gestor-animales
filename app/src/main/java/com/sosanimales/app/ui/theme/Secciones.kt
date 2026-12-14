package com.sosanimales.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.sosanimales.app.domain.model.TipoEvento

/**
 * Catálogo único de secciones: ruta, textos, icono y color. Todo lo que pinta una sección
 * (dashboard, barra de navegación, cabeceras, historial...) sale de aquí.
 * [enBarraMovil] = aparece en la barra inferior del móvil (máximo 5 destinos).
 */
enum class Seccion(
    val ruta: String,
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
    val color: Color,
    val colorClaro: Color,
    val enBarraMovil: Boolean
) {
    INICIO(
        "inicio", "Inicio", "Resumen del día",
        Icons.Filled.Dashboard, Color(0xFF006B55), Color(0xFFCFF5E8), true
    ),
    ANIMALES(
        "animales", "Animales", "Fichas de los perros",
        Icons.Filled.Pets, Color(0xFF7A4F2A), Color(0xFFF6E2CF), true
    ),
    PASEOS(
        "paseos", "Paseos", "Checklist del día",
        Icons.AutoMirrored.Filled.DirectionsWalk, Color(0xFF2E7D32), Color(0xFFD7F0D5), true
    ),
    ALIMENTACION(
        "alimentacion", "Alimentación", "Registro de comidas",
        Icons.Filled.Restaurant, Color(0xFFB35A00), Color(0xFFFFE3C7), false
    ),
    CUIDADOS(
        "cuidados", "Cuidados", "Duchas y otras tareas",
        Icons.Filled.Shower, Color(0xFF00708A), Color(0xFFCDEEF6), false
    ),
    SALUD(
        "salud", "Salud y vacunas", "Vacunas y medicación",
        Icons.Filled.Vaccines, Color(0xFFB3261E), Color(0xFFFADCD9), false
    ),
    CITAS(
        "citas", "Citas", "Veterinario, paseo, ducha...",
        Icons.Filled.Event, Color(0xFF5B4DB2), Color(0xFFE5E0FF), true
    ),
    HISTORIAL(
        "historial", "Historial", "Todo lo que ha pasado",
        Icons.Filled.History, Color(0xFF4F5B62), Color(0xFFE0E6EA), false
    );

    companion object {
        /** Secciones que se muestran como tarjeta en el dashboard (todas menos Inicio). */
        val tarjetas = entries.filter { it != INICIO }

        fun deRuta(ruta: String?): Seccion? = entries.find { ruta == it.ruta || ruta?.startsWith(it.ruta + "/") == true }

        fun deEvento(tipo: TipoEvento): Seccion = when (tipo) {
            TipoEvento.PASEO -> PASEOS
            TipoEvento.COMIDA -> ALIMENTACION
            TipoEvento.CUIDADO -> CUIDADOS
            TipoEvento.SALUD -> SALUD
            TipoEvento.CITA -> CITAS
            TipoEvento.ANIMAL -> ANIMALES
        }
    }
}

/** Fondo suave para el icono de la sección; en modo oscuro se usa el color fuerte con transparencia. */
@Composable
fun Seccion.fondoIcono(): Color = if (isSystemInDarkTheme()) color.copy(alpha = 0.35f) else colorClaro

/** Color del icono sobre [fondoIcono]. */
@Composable
fun Seccion.colorIcono(): Color = if (isSystemInDarkTheme()) Color.White else color
