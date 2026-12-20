
package com.example.viajando.feature.explorar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.feature.cuentas.ui.ControlFavorito
import com.example.viajando.feature.cuentas.ui.FavoritosViewModel
import com.example.viajando.feature.cuentas.ui.modalidadesDeOferta
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.components.tipoTarjetaServicio
import com.example.viajando.ui.theme.ViajandoEspacios
import java.util.Locale

@Composable
fun DetalleLugarScreen(
    onVolver: () -> Unit,
    usuarioId: Long? = null,
    textoVolver: String = "Volver al catálogo",
    onSesionVencida: () -> Unit = {},
    viewModel: DetalleLugarViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val lugar = estado.lugar

    Column(modifier = Modifier.fillMaxSize()) {
        ViajandoPageTitle("Detalle del lugar")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            ViajandoBackButton(texto = textoVolver, onClick = onVolver)

            when {
                estado.cargando -> Box(
                    Modifier.fillMaxWidth().padding(ViajandoEspacios.seccion),
                    Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }

                estado.error != null -> ViajandoCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        estado.error.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )

                    ViajandoButton(
                        texto = "Reintentar",
                        onClick = viewModel::cargar,
                        estilo = ViajandoButtonEstilo.BORDE,
                        icono = Icons.Outlined.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                lugar != null -> {
                    if (usuarioId != null) {
                        val favoritos = hiltViewModel<FavoritosViewModel>(
                            key = "detalle-favoritos-$usuarioId"
                        )
                        ControlFavorito(lugar, favoritos, onSesionVencida)
                    }

                    ContenidoLugar(lugar)
                }
            }
        }
    }
}

@Composable
private fun ContenidoLugar(lugar: Lugar) {
    ViajandoCard(
        modifier = Modifier.fillMaxWidth(),
        tipo = tipoTarjetaServicio(
            lugar.categoria,
            if (lugar.tipo == TipoLugar.NEGOCIO) {
                ViajandoCardTipo.DESTACADA
            } else {
                ViajandoCardTipo.CULTURA
            },
        ),
    ) {
        FotoLugar(lugar, Modifier.fillMaxWidth().height(176.dp))

        Text(
            lugar.nombre,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)
        ) {
            ViajandoStatusChip(lugar.etiquetaTipo())

            if (lugar.categoria.isNotBlank()) {
                ViajandoStatusChip(lugar.categoria)
            }
        }

        if (lugar.descripcion.isNotBlank()) {
            Text(
                lugar.descripcion,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }

    GuiaLugar(lugar)

    ViajandoCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Información",
            style = MaterialTheme.typography.titleMedium
        )

        if (lugar.esFestividad) {
            DatoFila("Fechas", lugar.textoFechas())
        }

        DatoFila("Precio", lugar.textoPrecio())
        DatoFila("Provincia", lugar.provincia)
        DatoFila("Distrito", lugar.distrito)

        if (!lugar.zona.equals(lugar.distrito, ignoreCase = true)) {
            DatoFila("Sector o referencia", lugar.zona)
        }

        DatoFila("Dirección", lugar.direccion)

        if (lugar.tipo == TipoLugar.NEGOCIO) {
            DatoFila("Horario", lugar.horario)
            DatoFila("Contacto", lugar.contacto)

            val tipoOferta = lugar.subtipo ?: "SERVICIO"

            DatoFila(
                if (tipoOferta == "BIEN") "Entrega" else "Reserva",
                modalidadesDeOferta(tipoOferta)[lugar.modalidad]
            )
        }

        DatoFila(
            "Coordenadas",
            String.format(
                Locale.US,
                "%.4f, %.4f",
                lugar.latitud,
                lugar.longitud
            ),
        )
    }

    ViajandoCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Reseñas",
            style = MaterialTheme.typography.titleMedium
        )

        val promedio = lugar.promedio

        Text(
            if (lugar.totalResenas == 0 || promedio == null) {
                "Aún no hay reseñas."
            } else {
                "★ $promedio · ${lugar.totalResenas} reseñas"
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/**
 * Una etiqueta con su valor; no se dibuja si el dato viene vacío.
 */
@Composable
private fun DatoFila(etiqueta: String, valor: String?) {
    if (valor.isNullOrBlank()) return

    Column {
        Text(
            etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            valor,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun GuiaLugar(lugar: Lugar) {
    val guia = lugar.guia ?: return

    ViajandoCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Guía para tu visita",
            style = MaterialTheme.typography.titleMedium
        )

        DatoFila("Altitud", lugar.textoAltitud())
        DatoFila("Clima", lugar.textoTemperatura())
        DatoFila("Mejor época", guia.mejorEpoca)
        DatoFila("Duración de la visita", lugar.textoDuracion())
        DatoFila("Cómo llegar", guia.comoLlegar)
        DatoFila("Accesibilidad", guia.accesibilidad)
        DatoFila("Reservas o permisos", guia.reservasOPermisos)

        if (guia.actividades.isNotEmpty()) {
            Text(
                "Actividades",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            guia.actividades.forEach { actividad ->
                Text(
                    "• ${actividad.titulo}${actividad.duracionMinutos?.let { " ($it min)" }.orEmpty()}",
                    style = MaterialTheme.typography.bodyLarge,
                )

                actividad.descripcion?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (guia.recomendaciones.isNotEmpty()) {
            Text(
                "Recomendaciones",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            guia.recomendaciones.forEach {
                Text(
                    "• $it",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        DatoFila("Fuente", guia.fuenteUrl)
    }
}
