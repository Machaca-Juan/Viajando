package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.viajando.feature.ubicacion.UbigeosViewModel
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.tipoTarjetaServicio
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
        Column(modifier = Modifier.fillMaxSize()) {
            val titulo = when {
                actual.vistaPrevia != null -> "Vista previa del negocio"
                actual.negocio == null -> "Nuevo negocio"
                else -> "Editar negocio"
            }
            ViajandoPageTitle(titulo)
            val ubicaciones = hiltViewModel<UbigeosViewModel>()
            val ubigeos by ubicaciones.estado.collectAsStateWithLifecycle()
            NegocioFormulario(
                ubigeos = ubigeos,
                onRecargarUbigeos = ubicaciones::cargar,
                form = actual,
                onPrepararVistaPrevia = viewModel::prepararVistaPrevia,
                onVolverAEditar = viewModel::volverAEditar,
                onConfirmarEnvio = viewModel::confirmarEnvio,
                onCancelar = viewModel::cancelar,
            )
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        ViajandoPageTitle("Mis negocios")
        Column(
            modifier = Modifier.fillMaxSize().padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
        ) {
            ViajandoBackButton(texto = "Volver al perfil", onClick = onVolver)
            Text(
                "Administra tus fichas y revisa su estado de publicación.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            when (actual) {
            EstadoMisNegocios.Cargando -> Text("Cargando tus negocios…")
            EstadoMisNegocios.SinPermiso -> Text("Tu cuenta no tiene acceso.")
            is EstadoMisNegocios.Error -> {
                Text(actual.mensaje, color = MaterialTheme.colorScheme.error)
                ViajandoButton(texto = "Reintentar", onClick = viewModel::cargarLista)
            }

            is EstadoMisNegocios.Lista -> {
                Row(horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
                    ViajandoButton(
                        texto = "Nuevo negocio",
                        onClick = viewModel::nuevo,
                        acento = ViajandoButtonAcento.TURQUESA,
                    )
                    TextButton(onClick = viewModel::cargarLista) { Text("Actualizar") }
                }

                if (actual.negocios.isEmpty()) {
                    Text("Todavía no tienes negocios. Crea el primero.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)
                    ) {
                        items(actual.negocios, key = { it.id }) { negocio ->
                            ViajandoCard(
                                modifier = Modifier.fillMaxWidth(),
                                tipo = tipoTarjetaServicio(negocio.categoria),
                            ) {
                                Text(negocio.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(listOfNotNull(negocio.categoria ?: "Negocio", negocio.distrito ?: negocio.zona, negocio.provincia).distinct().joinToString(" · "))
                                Text(negocio.direccion)
                                Text(negocio.descripcion)
                                negocio.precioCentimos?.let {
                                    Text("Desde S/ ${BigDecimal.valueOf(it, 2).toPlainString()}")
                                }
                                ViajandoStatusChip(
                                    negocio.estado.lowercase().replaceFirstChar { it.uppercase() }
                                )
                                if (negocio.estado == "RECHAZADO") {
                                    Text(
                                        negocio.motivoRechazo?.let { "Qué corregir: $it" }
                                            ?: "Esta ficha se rechazó sin un motivo registrado.",
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                                TextButton(onClick = { viewModel.editar(negocio.id) }) {
                                    Text(if (negocio.estado == "RECHAZADO") "Corregir ficha" else "Editar")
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
}
