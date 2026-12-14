package com.sosanimales.app.presentation.componentes

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.sosanimales.app.R
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.TextoUi
import com.sosanimales.app.presentation.comun.resolver
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.SosAnimalesTheme

/**
 * Componente de estados reutilizable para TODAS las pantallas que cargan datos:
 * - [cargando]: skeleton animado.
 * - [error] != null: mensaje con botón "Reintentar" (avisa con [onReintentar]).
 * - [vacio]: mensaje [textoVacio].
 * - si no, pinta [contenido].
 */
@Composable
fun EstadoContenido(
    cargando: Boolean,
    error: TextoUi?,
    vacio: Boolean,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier,
    textoVacio: TextoUi = texto(R.string.estado_vacio),
    contenido: @Composable () -> Unit
) {
    when {
        cargando -> EsqueletoLista(modifier)
        error != null -> VistaError(error.resolver(), onReintentar, modifier)
        vacio -> VistaVacia(textoVacio.resolver(), modifier)
        else -> contenido()
    }
}

/** Placeholder animado con la forma de una lista mientras llegan los datos. */
@Composable
fun EsqueletoLista(modifier: Modifier = Modifier, filas: Int = 6) {
    val transicion = rememberInfiniteTransition(label = "esqueleto")
    val alfa by transicion.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "alfa"
    )
    val color = MaterialTheme.colorScheme.surfaceVariant
    val descripcion = stringResource(R.string.estado_cargando)
    ContenedorAncho(modifier.semantics { contentDescription = descripcion }) {
        Column(
            modifier = Modifier.padding(Dimens.espacioL).alpha(alfa),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioM)
        ) {
            repeat(filas) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(Dimens.iconoXl).clip(CircleShape).background(color))
                    Spacer(Modifier.width(Dimens.espacioL))
                    Column(Modifier.weight(1f)) {
                        Box(Modifier.fillMaxWidth(0.6f).height(Dimens.espacioL).clip(MaterialTheme.shapes.extraSmall).background(color))
                        Spacer(Modifier.height(Dimens.espacioS))
                        Box(Modifier.fillMaxWidth(0.4f).height(Dimens.espacioM).clip(MaterialTheme.shapes.extraSmall).background(color))
                    }
                }
            }
        }
    }
}

@Composable
fun VistaError(mensaje: String, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    MensajeCentrado(
        icono = { Icon(Icons.Filled.CloudOff, contentDescription = null, Modifier.size(Dimens.iconoEstado), tint = MaterialTheme.colorScheme.error) },
        titulo = stringResource(R.string.estado_error_titulo),
        texto = mensaje,
        modifier = modifier
    ) {
        Button(onClick = onReintentar, modifier = Modifier.heightIn(min = Dimens.areaTactilMin)) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(Modifier.width(Dimens.espacioS))
            Text(stringResource(R.string.accion_reintentar))
        }
    }
}

@Composable
fun VistaVacia(texto: String, modifier: Modifier = Modifier) {
    MensajeCentrado(
        icono = { Icon(Icons.Filled.Inbox, contentDescription = null, Modifier.size(Dimens.iconoEstado), tint = MaterialTheme.colorScheme.outline) },
        titulo = stringResource(R.string.estado_vacio_titulo),
        texto = texto,
        modifier = modifier
    )
}

@Composable
private fun MensajeCentrado(
    icono: @Composable () -> Unit,
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
    accion: @Composable (() -> Unit)? = null
) {
    Box(modifier.fillMaxSize().padding(Dimens.espacioXl), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioM),
            // liveRegion: TalkBack lee el mensaje en cuanto aparece.
            modifier = Modifier.widthIn(max = Dimens.anchoMensaje).semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            icono()
            Text(titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            accion?.invoke()
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun EstadoErrorPreview() {
    SosAnimalesTheme(darkTheme = false) {
        EstadoContenido(cargando = false, error = texto(R.string.error_sin_conexion), vacio = false, onReintentar = {}) {}
    }
}
