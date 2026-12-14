package com.sosanimales.app.presentation.comun

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Texto que un ViewModel quiere mostrar. El ViewModel no tiene Context, así que guarda
 * el id de strings.xml (y sus argumentos) y la pantalla lo resuelve con [resolver].
 * Un argumento puede ser otro TextoUi (p. ej. "Ducha" dentro de "Ducha de Rocky hecha").
 */
sealed interface TextoUi {
    data class Recurso(@StringRes val id: Int, val args: List<Any> = emptyList()) : TextoUi
    /** Texto que viene tal cual de los datos (por ejemplo, un mensaje del servidor). */
    data class Literal(val texto: String) : TextoUi
}

fun texto(@StringRes id: Int, vararg args: Any): TextoUi = TextoUi.Recurso(id, args.toList())

fun TextoUi.resolver(contexto: Context): String = when (this) {
    is TextoUi.Recurso -> contexto.getString(
        id,
        *args.map { if (it is TextoUi) it.resolver(contexto) else it }.toTypedArray()
    )
    is TextoUi.Literal -> texto
}

@Composable
fun TextoUi.resolver(): String = resolver(LocalContext.current)
