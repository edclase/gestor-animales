package com.sosanimales.app.presentation.comun

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** Aviso tras una acción del usuario (marcar un paseo, guardar un formulario, login...). */
data class Mensaje(val texto: TextoUi, val esError: Boolean = false)

/**
 * Canal único de avisos. Los ViewModels envían y la raíz de la UI los enseña en un Snackbar.
 * Así el aviso sobrevive a la navegación: el "Hola" del login se ve ya en el dashboard.
 */
class Mensajero {
    private val canal = Channel<Mensaje>(Channel.BUFFERED)
    val mensajes: Flow<Mensaje> = canal.receiveAsFlow()

    fun exito(texto: TextoUi) {
        canal.trySend(Mensaje(texto))
    }

    fun error(texto: TextoUi) {
        canal.trySend(Mensaje(texto, esError = true))
    }
}

private data class VisualesMensaje(
    override val message: String,
    val esError: Boolean
) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction: Boolean = true
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

/** Estado del Snackbar compartido: cada pantalla lo pinta en su Scaffold. */
val LocalSnackbar = staticCompositionLocalOf { SnackbarHostState() }

/** Escucha el [Mensajero] y muestra cada aviso. Se llama una sola vez, en la raíz. */
@Composable
fun RecogerMensajes(mensajero: Mensajero, estado: SnackbarHostState) {
    val contexto = LocalContext.current
    LaunchedEffect(mensajero, estado) {
        mensajero.mensajes.collect { mensaje ->
            val texto = mensaje.texto.resolver(contexto)
            estado.currentSnackbarData?.dismiss()
            estado.showSnackbar(VisualesMensaje(texto, mensaje.esError))
        }
    }
}

/** SnackbarHost que pinta los errores con los colores de error del tema. */
@Composable
fun SnackbarApp(estado: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(estado, modifier) { datos ->
        val esError = (datos.visuals as? VisualesMensaje)?.esError == true
        val colores = MaterialTheme.colorScheme
        Snackbar(
            snackbarData = datos,
            containerColor = if (esError) colores.errorContainer else colores.inverseSurface,
            contentColor = if (esError) colores.onErrorContainer else colores.inverseOnSurface,
            dismissActionContentColor = if (esError) colores.onErrorContainer else colores.inverseOnSurface
        )
    }
}
