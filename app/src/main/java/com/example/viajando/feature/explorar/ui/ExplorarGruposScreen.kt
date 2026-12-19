package com.example.viajando.feature.explorar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios

internal enum class GrupoExplorar(val titulo: String) {
    LUGARES("Lugares turísticos"),
    OFERTAS("Bienes y servicios"),
}

@Composable
internal fun ExplorarGruposScreen(
    onVolver: () -> Unit,
    // Conecta este contenido a GET /lugares?grupo=<grupo.name> y reutiliza las tarjetas del catálogo.
    contenido: @Composable (GrupoExplorar) -> Unit = {
        Text("Catálogo en preparación.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    },
) {
    var grupo by rememberSaveable { mutableStateOf(GrupoExplorar.LUGARES) }
    Column(Modifier.fillMaxSize()) {
        ViajandoPageTitle("Lugares y ofertas")
        PrimaryTabRow(selectedTabIndex = grupo.ordinal) {
            GrupoExplorar.entries.forEach { opcion ->
                Tab(
                    selected = grupo == opcion,
                    onClick = { grupo = opcion },
                    text = { Text(opcion.titulo) },
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            ViajandoBackButton(texto = "Volver a Explorar", onClick = onVolver)
            contenido(grupo)
        }
    }
}
