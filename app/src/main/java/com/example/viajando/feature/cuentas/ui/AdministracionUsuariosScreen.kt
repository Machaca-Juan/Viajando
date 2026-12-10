package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun AdministracionUsuariosScreen(
    estado: EstadoAdministracionUsuarios,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
    ) {
        TextButton(onClick = onVolver) {
            Text("Volver al perfil")
        }

        Text(
            text = "Administrar usuarios",
            style = MaterialTheme.typography.headlineSmall
        )

        when (estado) {
            EstadoAdministracionUsuarios.Cargando -> {
                Text("Cargando usuarios…")
            }

            EstadoAdministracionUsuarios.SinPermiso -> {
                Text("Tu cuenta no tiene permiso para ver esta lista.")
            }

            is EstadoAdministracionUsuarios.Error -> {
                Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
            }

            is EstadoAdministracionUsuarios.Lista -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)
                ) {
                    items(estado.usuarios, key = { it.id }) { usuario ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(ViajandoEspacios.contenido)
                            ) {
                                Text(
                                    text = usuario.nombre,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(usuario.correo)
                                Text("Rol: ${usuario.rol.name.lowercase().replace('_', ' ')}")
                            }
                        }
                    }
                }
            }
        }
    }
}