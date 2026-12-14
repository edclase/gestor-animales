package com.sosanimales.app.presentation.comun

import androidx.annotation.StringRes
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Campo
import com.sosanimales.app.domain.model.ErrorValidacion
import com.sosanimales.app.domain.model.FiltroAnimales
import com.sosanimales.app.domain.model.TipoCuidado
import com.sosanimales.app.domain.usecase.Validaciones

// Traducción de los valores del dominio a textos de strings.xml.
// El dominio no conoce Android (ni R.string); esa traducción se hace solo aquí.

/** Texto genérico de un error. [conflicto] y [noEncontrado] permiten afinarlo en cada pantalla. */
fun AppError.aTextoUi(
    @StringRes conflicto: Int = R.string.error_conflicto,
    @StringRes noEncontrado: Int = R.string.error_no_encontrado
): TextoUi = when (this) {
    is AppError.NoEncontrado -> texto(noEncontrado)
    is AppError.Conflicto -> texto(conflicto)
    is AppError.CredencialesInvalidas -> texto(R.string.error_credenciales)
    is AppError.SinConexion -> texto(R.string.error_sin_conexion)
    is AppError.FormularioInvalido -> texto(R.string.error_formulario)
    is AppError.Desconocido -> texto(R.string.error_desconocido)
}

/** Mensaje de un campo concreto (el campo cambia el texto de "obligatorio" y de "fuera de rango"). */
fun ErrorValidacion.aTextoUi(campo: Campo): TextoUi = when (this) {
    ErrorValidacion.OBLIGATORIO -> texto(
        when (campo) {
            Campo.CORREO -> R.string.validacion_correo_vacio
            Campo.CONTRASENA -> R.string.validacion_contrasena_vacia
            Campo.ANIMAL -> R.string.validacion_animal
            Campo.ALIMENTO -> R.string.validacion_alimento
            Campo.CANTIDAD -> R.string.validacion_cantidad
            Campo.HORA -> R.string.validacion_hora
            Campo.TIPO_CITA -> R.string.validacion_tipo_cita
            Campo.VETERINARIO -> R.string.validacion_veterinario
            Campo.FECHA_HORA -> R.string.validacion_fecha_hora
            Campo.DURACION -> R.string.validacion_duracion
        }
    )
    ErrorValidacion.FORMATO_CORREO -> texto(R.string.validacion_correo_formato)
    ErrorValidacion.CONTRASENA_CORTA -> texto(R.string.validacion_contrasena_corta, Validaciones.MIN_CONTRASENA)
    ErrorValidacion.FUERA_DE_RANGO -> when (campo) {
        Campo.CANTIDAD -> texto(R.string.validacion_cantidad_rango, Validaciones.MAX_GRAMOS)
        else -> texto(R.string.validacion_duracion_rango, Validaciones.MAX_DURACION_MIN)
    }
    ErrorValidacion.FECHA_PASADA -> texto(R.string.validacion_fecha_pasada)
}

/** Errores por campo listos para la UiState. */
fun AppError.FormularioInvalido.textoDe(campo: Campo): TextoUi? = errores[campo]?.aTextoUi(campo)

@get:StringRes
val TipoCuidado.etiqueta: Int
    get() = when (this) {
        TipoCuidado.DUCHA -> R.string.cuidado_ducha
        TipoCuidado.CEPILLADO -> R.string.cuidado_cepillado
        TipoCuidado.UNAS -> R.string.cuidado_unas
        TipoCuidado.OIDOS -> R.string.cuidado_oidos
    }

@get:StringRes
val FiltroAnimales.etiqueta: Int
    get() = when (this) {
        FiltroAnimales.DISPONIBLES -> R.string.filtro_disponibles
        FiltroAnimales.ADOPTADOS -> R.string.filtro_adoptados
        FiltroAnimales.TODOS -> R.string.filtro_todos
    }

/** Nombre visible de un tipo de cita del E/R (paseo, ducha, consulta). */
@StringRes
fun etiquetaTipoCita(tipo: String): Int = when (tipo.lowercase()) {
    "paseo" -> R.string.tipo_cita_paseo
    "ducha" -> R.string.tipo_cita_ducha
    "consulta" -> R.string.tipo_cita_consulta
    else -> R.string.tipo_cita_otro
}
