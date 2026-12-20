package com.example.viajando.feature.explorar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar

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
            AsyncImage(
                model = foto,
                contentDescription = "Foto de ${lugar.nombre}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}