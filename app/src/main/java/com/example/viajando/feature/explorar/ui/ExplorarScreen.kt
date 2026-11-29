package com.example.viajando.feature.explorar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun ExplorarScreen() {
    Column(
        modifier = Modifier.padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
    ) {
        Text(
            text = "Explorar Puno",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Aquí irá el catálogo de lugares",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}