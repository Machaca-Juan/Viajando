package com.example.viajando.feature.viaje.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoIcono
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun ViajeScreen(
    usuario: Usuario?,
    onIniciarSesion: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ViajandoPageTitle("Mis viajes")
        Column(
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(ViajandoEspacios.pantalla),
        ) {
            ViajandoCard(
                tipo = ViajandoCardTipo.DESTACADA,
                contentPadding = PaddingValues(ViajandoEspacios.seccion),
            ) {
                ViajandoIcono(Icons.Outlined.Map)
                Text(
                    if (usuario == null) "Tus itinerarios" else "Aún no hay itinerarios para mostrar",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    if (usuario == null) {
                        "Inicia sesión para guardar y consultar tus planes de viaje."
                    } else {
                        "Tus planes guardados aparecerán en esta sección."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (usuario == null) {
                    ViajandoButton(
                        texto = "Iniciar sesión",
                        onClick = onIniciarSesion,
                        modifier = Modifier.fillMaxWidth().padding(top = ViajandoEspacios.pequeno),
                        acento = ViajandoButtonAcento.TURQUESA,
                    )
                }
            }
        }
    }
}
