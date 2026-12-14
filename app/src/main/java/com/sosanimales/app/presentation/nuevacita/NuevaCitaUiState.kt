package com.sosanimales.app.presentation.nuevacita

import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.OpcionesCita
import com.sosanimales.app.domain.model.TipoCita
import com.sosanimales.app.domain.model.Veterinario
import com.sosanimales.app.presentation.comun.TextoUi
import java.time.LocalDate
import java.time.LocalTime

data class NuevaCitaUiState(
    // Carga de los desplegables
    val cargando: Boolean = true,
    val errorCarga: TextoUi? = null,
    val opciones: OpcionesCita? = null,
    // Valores del formulario
    val animal: Animal? = null,
    val tipo: TipoCita? = null,
    val veterinario: Veterinario? = null,
    val fecha: LocalDate? = null,
    val hora: LocalTime? = null,
    val duracion: String = "30",
    // Errores por campo
    val errorAnimal: TextoUi? = null,
    val errorTipo: TextoUi? = null,
    val errorVeterinario: TextoUi? = null,
    val errorFechaHora: TextoUi? = null,
    val errorDuracion: TextoUi? = null,
    /** Error al guardar (409 cita repetida, 404 datos que ya no existen...). */
    val errorGuardar: TextoUi? = null,
    val guardando: Boolean = false,
    val guardada: Boolean = false
)
