package com.example.viajando.ui.screens.explorar.catalogo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.ui.theme.ViajandoColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.viajando.ui.screens.explorar.componentes.FotoLugar

@Composable
internal fun PortadasRecomendadas(
    lugares: List<Lugar>,
    onAbrir: (Long) -> Unit,
    titulo: String = "Explora Puno",
) {
    val paginador = rememberPagerState(pageCount = { lugares.size })
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        visible = true
        onPauseOrDispose { visible = false }
    }

    LaunchedEffect(visible, lugares.size, paginador.settledPage) {
        if (!visible || lugares.size < 2) return@LaunchedEffect
        while (true) {
            delay(7_000)
            if (!paginador.isScrollInProgress) {
                val actual = paginador.settledPage
                if (actual == lugares.lastIndex) paginador.scrollToPage(0)
                else paginador.animateScrollToPage(actual + 1)
            }
        }
    }

    Box(
        Modifier.fillMaxWidth().height(228.dp).clip(MaterialTheme.shapes.large)
            .background(ViajandoColor.FondoOscuro),
    ) {
        HorizontalPager(state = paginador, key = { lugares[it].id }, modifier = Modifier.fillMaxSize()) { indice ->
            val lugar = lugares[indice]
            Box(
                modifier = Modifier.fillMaxSize()
                    .clickable(role = Role.Button, onClickLabel = "Abrir ficha de ${lugar.nombre}") { onAbrir(lugar.id) },
                contentAlignment = Alignment.BottomStart,
            ) {
                FotoLugar(lugar, Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(0f to Color.Transparent, .32f to Color.Transparent, 1f to ViajandoColor.FondoOscuro),
                ))
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(titulo, style = MaterialTheme.typography.labelLarge, color = ViajandoColor.TurquesaSuave)
                    Text(lugar.nombre, style = MaterialTheme.typography.headlineSmall, color = Color.White,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val ubicacion = lugar.distrito?.takeIf { it.isNotBlank() } ?: lugar.zona.ifBlank { "Puno" }
                    Text(
                        if (lugares.size > 1) "$ubicacion · ${indice + 1} de ${lugares.size}" else ubicacion,
                        style = MaterialTheme.typography.bodySmall, color = Color.White,
                    )
                }
            }
        }
        if (lugares.size > 1) {
            val colores = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = ViajandoColor.FondoOscuro.copy(alpha = .80f),
                contentColor = Color.White,
            )
            FilledTonalIconButton(
                onClick = {
                    scope.launch {
                        val actual = paginador.currentPage
                        if (actual == 0) paginador.scrollToPage(lugares.lastIndex)
                        else paginador.animateScrollToPage(actual - 1)
                    }
                },
                modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 64.dp),
                colors = colores,
            ) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Recomendación anterior") }
            FilledTonalIconButton(
                onClick = {
                    scope.launch {
                        val actual = paginador.currentPage
                        if (actual == lugares.lastIndex) paginador.scrollToPage(0)
                        else paginador.animateScrollToPage(actual + 1)
                    }
                },
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 64.dp, end = 8.dp),
                colors = colores,
            ) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Siguiente recomendación") }
        }
    }
}
