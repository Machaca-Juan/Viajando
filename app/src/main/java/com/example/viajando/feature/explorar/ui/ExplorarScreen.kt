package com.example.viajando.feature.explorar.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.viajando.R
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoIcono
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoColor
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun ExplorarScreen(onPlanificarViaje: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        ViajandoPageTitle("Viajando", icono = Icons.Outlined.Explore)
        Column(
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pantalla),
        ) {
            PortadaPuno()

            ViajandoCard(
                tipo = ViajandoCardTipo.DESTACADA,
                contentPadding = PaddingValues(ViajandoEspacios.pantalla),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
                ) {
                    ViajandoIcono(Icons.Outlined.Map)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.minimo),
                    ) {
                        Text("Tu próximo viaje", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Consulta tus itinerarios en un solo lugar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                ViajandoButton(
                    texto = "Ir a Mis viajes",
                    onClick = onPlanificarViaje,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PortadaPuno() {
    Box(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 228.dp)
            .clip(MaterialTheme.shapes.large)
            .background(ViajandoColor.FondoOscuro),
        contentAlignment = Alignment.BottomStart,
    ) {
        Image(
            painter = painterResource(R.drawable.portada_titicaca),
            contentDescription = "Vista del lago Titicaca desde Puno",
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.36f to Color.Transparent,
                    1f to ViajandoColor.FondoOscuro.copy(alpha = 0.96f),
                )
            )
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.minimo),
        ) {
            Text(
                "Explora Puno",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                "Lago Titicaca, Perú",
                style = MaterialTheme.typography.bodyMedium,
                color = ViajandoColor.TurquesaSuave,
            )
        }
    }
}
