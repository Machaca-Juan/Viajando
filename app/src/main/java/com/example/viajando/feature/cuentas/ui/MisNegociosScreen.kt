package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.theme.ViajandoEspacios
import java.math.BigDecimal

@Composable
fun MisNegociosScreen(
    viewModel: MisNegociosViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val actual = estado

    if (actual is EstadoMisNegocios.Formulario) {
        NegocioFormulario(actual, viewModel::guardar, viewModel::cancelar)
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
    ) {
        TextButton(onClick = onVolver) { Text("Volver al perfil") }
        Text("Mis negocios", style = MaterialTheme.typography.headlineSmall)

        when (actual) {
            EstadoMisNegocios.Cargando -> Text("Cargando tus negocios…")
            EstadoMisNegocios.SinPermiso -> Text("Tu cuenta no tiene acceso.")
            is EstadoMisNegocios.Error ->
                Text(actual.mensaje, color = MaterialTheme.colorScheme.error)

            is EstadoMisNegocios.Lista -> {
                ViajandoButton(texto = "Nuevo negocio", onClick = viewModel::nuevo)

                if (actual.negocios.isEmpty()) {
                    Text("Todavía no tienes negocios. Crea el primero.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)
                    ) {
                        items(actual.negocios, key = { it.id }) { negocio ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(ViajandoEspacios.contenido)) {
                                    Text(negocio.nombre, style = MaterialTheme.typography.titleMedium)
                                    negocio.ubicacion?.let { Text(it) }
                                    negocio.descripcion?.let { Text(it) }
                                    negocio.precioCentimos?.let {
                                        Text("Desde S/ ${BigDecimal.valueOf(it, 2).toPlainString()}")
                                    }
                                    TextButton(onClick = { viewModel.editar(negocio.id) }) {
                                        Text("Editar")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            is EstadoMisNegocios.Formulario -> Unit
        }
    }
}