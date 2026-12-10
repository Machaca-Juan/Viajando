package com.example.viajando.feature.viaje.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.components.ViajandoButton

@Composable
fun ViajeScreen(
    usuario: Usuario?,
    onIniciarSesion: () -> Unit
) {
    Column(
        modifier = Modifier.padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
    ) {
        Text(
            text = "Mis viajes",
            style = MaterialTheme.typography.headlineSmall
        )

        if (usuario == null) {
            Text("Inicia sesión para guardar tus itinerarios.")

            ViajandoButton(
                texto = "Iniciar sesión",
                onClick = onIniciarSesion
            )
        } else {
            Text("Hola, ${usuario.nombre}. Aquí verás tus itinerarios y favoritos.")
        }
    }
}