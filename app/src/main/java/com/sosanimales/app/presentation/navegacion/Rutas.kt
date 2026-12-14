package com.sosanimales.app.presentation.navegacion

import androidx.annotation.StringRes
import com.sosanimales.app.R
import com.sosanimales.app.presentation.animaldetalle.AnimalDetalleViewModel
import com.sosanimales.app.presentation.theme.Seccion

/** Rutas de navegación. Las de las secciones salen de [Seccion.ruta]. */
object Rutas {
    // Grafo raíz
    const val LOGIN = "login"
    const val PRINCIPAL = "principal"

    // Pantallas internas que no son secciones
    const val DETALLE_ANIMAL = "animales/{${AnimalDetalleViewModel.ARG_ID_ANIMAL}}"
    const val NUEVA_COMIDA = "alimentacion/nueva"
    const val NUEVA_CITA = "citas/nueva"

    fun detalleAnimal(idA: Int) = "animales/$idA"

    /** Título de la barra superior para cada ruta. */
    @StringRes
    fun titulo(ruta: String?): Int = when (ruta) {
        DETALLE_ANIMAL -> R.string.titulo_ficha_animal
        NUEVA_COMIDA -> R.string.nueva_comida_titulo
        NUEVA_CITA -> R.string.nueva_cita_titulo
        else -> (Seccion.deRuta(ruta) ?: Seccion.INICIO).titulo
    }
}
