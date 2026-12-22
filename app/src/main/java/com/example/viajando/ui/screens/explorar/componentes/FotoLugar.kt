package com.example.viajando.ui.screens.explorar.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import com.example.viajando.BuildConfig
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.ui.components.ViajandoEtiquetaDorada
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

private val cabecerasWikimedia = NetworkHeaders.Builder().apply {
    this["User-Agent"] = "ViajandoAndroid/${BuildConfig.VERSION_NAME} (https://github.com/Machaca-Juan/Viajando)"
}.build()

/** Foto del lugar; si no hay foto o no carga, queda visible el ícono de su tipo. */
@Composable
internal fun FotoLugar(lugar: Lugar, modifier: Modifier = Modifier) {
    val esquema = MaterialTheme.colorScheme
    val icono = when {
        lugar.tipo == TipoLugar.NEGOCIO -> Icons.Outlined.Storefront
        lugar.esFestividad -> Icons.Outlined.Celebration
        else -> Icons.Outlined.Landscape
    }
    Box(
        modifier = modifier.clip(MaterialTheme.shapes.small).background(esquema.tertiaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = null, tint = esquema.onTertiaryContainer, modifier = Modifier.size(40.dp))
        lugar.fotoUrl?.let { foto ->
            val contexto = LocalContext.current
            val solicitud = remember(contexto, foto) {
                val host = foto.toHttpUrlOrNull()?.host.orEmpty()
                ImageRequest.Builder(contexto).data(foto).apply {
                    if (host == "wikimedia.org" || host.endsWith(".wikimedia.org")) {
                        httpHeaders(cabecerasWikimedia)
                    }
                }.build()
            }
            AsyncImage(
                model = solicitud,
                contentDescription = "Foto de ${lugar.nombre}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
internal fun FotoLugarConValoracion(
    lugar: Lugar,
    modifier: Modifier = Modifier,
    onVerCredito: (() -> Unit)? = null,
    favorito: @Composable () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    val promedio = lugar.promedio
    val tieneResenas = promedio != null && lugar.totalResenas > 0
    Box(modifier) {
        FotoLugar(lugar, Modifier.matchParentSize())
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val reseñas = if (lugar.totalResenas == 1) "1 reseña" else "${lugar.totalResenas} reseñas"
            ViajandoEtiquetaDorada(
                texto = if (tieneResenas) "$promedio / 5 · $reseñas" else "Sin reseñas",
                icono = if (tieneResenas) Icons.Filled.Star else Icons.Outlined.StarBorder,
                modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp),
            )
            Surface(
                shape = CircleShape,
                color = esquema.secondaryContainer,
                border = BorderStroke(1.dp, esquema.secondary),
            ) { favorito() }
        }
        if (onVerCredito != null) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                shape = CircleShape,
                color = esquema.surfaceContainerLow,
            ) {
                IconButton(onClick = onVerCredito) {
                    Icon(Icons.Outlined.Info, contentDescription = "Crédito de la foto")
                }
            }
        }
    }
}
