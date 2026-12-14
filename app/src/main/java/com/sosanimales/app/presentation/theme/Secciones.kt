package com.sosanimales.app.presentation.theme

import androidx.annotation.StringRes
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
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.TipoEvento

/**
 * Catálogo ÚNICO de secciones: ruta, textos, icono y color. Dashboard, barra de navegación,
 * cabeceras e historial sacan de aquí el aspecto de cada sección, así siempre es el mismo.
 * [enBarraMovil] = sale en la barra inferior del móvil (Material recomienda 3-5 destinos).
 */
enum class Seccion(
    val ruta: String,
    @StringRes val titulo: Int,
    @StringRes val descripcion: Int,
    val icono: ImageVector,
    val colores: ColorSeccion,
    val enBarraMovil: Boolean
) {
    INICIO("inicio", R.string.seccion_inicio, R.string.seccion_inicio_desc, Icons.Filled.Dashboard, ColoresSeccion.inicio, true),
    ANIMALES("animales", R.string.seccion_animales, R.string.seccion_animales_desc, Icons.Filled.Pets, ColoresSeccion.animales, true),
    PASEOS("paseos", R.string.seccion_paseos, R.string.seccion_paseos_desc, Icons.AutoMirrored.Filled.DirectionsWalk, ColoresSeccion.paseos, true),
    ALIMENTACION("alimentacion", R.string.seccion_alimentacion, R.string.seccion_alimentacion_desc, Icons.Filled.Restaurant, ColoresSeccion.alimentacion, false),
    CUIDADOS("cuidados", R.string.seccion_cuidados, R.string.seccion_cuidados_desc, Icons.Filled.Shower, ColoresSeccion.cuidados, false),
    SALUD("salud", R.string.seccion_salud, R.string.seccion_salud_desc, Icons.Filled.Vaccines, ColoresSeccion.salud, false),
    CITAS("citas", R.string.seccion_citas, R.string.seccion_citas_desc, Icons.Filled.Event, ColoresSeccion.citas, true),
    HISTORIAL("historial", R.string.seccion_historial, R.string.seccion_historial_desc, Icons.Filled.History, ColoresSeccion.historial, false);

    companion object {
        /** Secciones que aparecen como tarjeta en el dashboard (todas menos Inicio). */
        val tarjetas: List<Seccion> = entries.filter { it != INICIO }

        /** Sección a la que pertenece una ruta ("animales/3" -> ANIMALES). */
        fun deRuta(ruta: String?): Seccion? =
            entries.find { ruta == it.ruta || ruta?.startsWith(it.ruta + "/") == true }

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

/** Fondo del icono de la sección. En modo oscuro se usa el color fuerte translúcido. */
@Composable
fun Seccion.colorFondo(): Color = if (isSystemInDarkTheme()) colores.fuerte.copy(alpha = 0.35f) else colores.suave

/** Color del icono y textos destacados de la sección, con buen contraste sobre [colorFondo]. */
@Composable
fun Seccion.colorPrincipal(): Color = if (isSystemInDarkTheme()) Color.White else colores.fuerte
