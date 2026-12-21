package com.example.viajando.feature.viaje.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoIcono
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios

data class ItinerarioBorrador(
    val id: String,
    val nombre: String,
    val fechaInicio: String,
    val dias: Int,
    val paradas: List<String>,
)

@Composable
fun ViajeScreen(
    usuario: Usuario?,
    onIniciarSesion: () -> Unit,
) {
    val itinerarios = remember {
        mutableStateListOf(
            ItinerarioBorrador(
                id = "it-1",
                nombre = "Ruta Altiplano y Lago",
                fechaInicio = "2026-12-26",
                dias = 2,
                paradas = listOf("Día 1: Plaza de Armas", "Día 1: Mirador", "Día 2: Isla Esteves"),
            ),
        )
    }

    var mostrarEditor by remember { mutableStateOf(false) }
    var nombreInput by remember { mutableStateOf("") }
    var fechaInput by remember { mutableStateOf("2026-12-26") }
    var diasInput by remember { mutableStateOf("3") }
    var paradaInput by remember { mutableStateOf("") }
    val paradasTemporales = remember { mutableStateListOf<String>() }

    Column(modifier = Modifier.fillMaxSize()) {
        ViajandoPageTitle("Mis itinerarios")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            if (usuario == null) {
                ViajandoCard(
                    tipo = ViajandoCardTipo.DESTACADA,
                    contentPadding = PaddingValues(ViajandoEspacios.seccion),
                ) {
                    ViajandoIcono(Icons.Outlined.Map)
                    Text(
                        "Tus itinerarios",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        "Inicia sesión para guardar, reordenar y sincronizar tus planes de viaje.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    ViajandoButton(
                        texto = "Iniciar sesión",
                        onClick = onIniciarSesion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = ViajandoEspacios.pequeno),
                        acento = ViajandoButtonAcento.TURQUESA,
                    )
                }
            }

            ViajandoButton(
                texto = if (mostrarEditor) "Cerrar editor" else "Crear itinerario",
                onClick = { mostrarEditor = !mostrarEditor },
                modifier = Modifier.fillMaxWidth(),
                acento = ViajandoButtonAcento.TURQUESA,
            )

            if (mostrarEditor) {
                ViajandoCard(
                    tipo = ViajandoCardTipo.DESTACADA,
                    contentPadding = PaddingValues(ViajandoEspacios.seccion),
                ) {
                    Text("Editor de itinerario", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = nombreInput,
                        onValueChange = { nombreInput = it },
                        label = { Text("Nombre del viaje") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = fechaInput,
                            onValueChange = { fechaInput = it },
                            label = { Text("Fecha inicio") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = diasInput,
                            onValueChange = { diasInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Días") },
                            modifier = Modifier.weight(0.6f),
                            singleLine = true,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = paradaInput,
                            onValueChange = { paradaInput = it },
                            label = { Text("Añadir parada (ej. Día 1: Museo)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                        )
                        IconButton(
                            onClick = {
                                val limpia = paradaInput.trim()
                                if (limpia.isNotEmpty()) {
                                    paradasTemporales.add(limpia)
                                    paradaInput = ""
                                }
                            },
                        ) {
                            ViajandoIcono(Icons.Outlined.Add)
                        }
                    }

                    paradasTemporales.forEachIndexed { idx, parada ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${idx + 1}. $parada",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            IconButton(
                                enabled = idx > 0,
                                onClick = {
                                    val item = paradasTemporales.removeAt(idx)
                                    paradasTemporales.add(idx - 1, item)
                                },
                            ) {
                                ViajandoIcono(Icons.Outlined.KeyboardArrowUp)
                            }
                            IconButton(
                                enabled = idx < paradasTemporales.lastIndex,
                                onClick = {
                                    val item = paradasTemporales.removeAt(idx)
                                    paradasTemporales.add(idx + 1, item)
                                },
                            ) {
                                ViajandoIcono(Icons.Outlined.KeyboardArrowDown)
                            }
                            IconButton(onClick = { paradasTemporales.removeAt(idx) }) {
                                ViajandoIcono(Icons.Outlined.DeleteOutline)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val nombreFinal = nombreInput.trim().ifEmpty { "Nuevo itinerario" }
                            val diasFinal = (diasInput.toIntOrNull() ?: 1).coerceAtLeast(1)
                            itinerarios.add(
                                0,
                                ItinerarioBorrador(
                                    id = "it-${itinerarios.size + 1}",
                                    nombre = nombreFinal,
                                    fechaInicio = fechaInput.trim().ifEmpty { "2026-12-26" },
                                    dias = diasFinal,
                                    paradas = paradasTemporales.toList(),
                                ),
                            )
                            nombreInput = ""
                            paradaInput = ""
                            paradasTemporales.clear()
                            mostrarEditor = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Guardar borrador")
                    }
                }
            }

            itinerarios.forEach { plan ->
                ViajandoCard(
                    tipo = ViajandoCardTipo.DESTACADA,
                    contentPadding = PaddingValues(ViajandoEspacios.seccion),
                ) {
                    Text(plan.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Inicio: ${plan.fechaInicio} · ${plan.dias} día(s)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    if (plan.paradas.isEmpty()) {
                        Text("Sin paradas aún.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        plan.paradas.forEachIndexed { i, parada ->
                            Text("${i + 1}. $parada", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { itinerarios.remove(plan) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}