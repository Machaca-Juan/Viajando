package com.example.viajando.ui.screens.cuentas.negocios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioRequest
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.tipoTarjetaServicio
import com.example.viajando.ui.theme.ViajandoEspacios
import java.io.File
import java.math.BigDecimal

@Composable
internal fun VistaPreviaNegocio(
    negocio: NegocioRequest,
    categoria: String?,
    fotoLocal: String?,
    fotoGuardada: Boolean,
    ubicacion: String,
    guardando: Boolean,
    error: String?,
    onConfirmar: () -> Unit,
    onVolver: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
    ) {
        ViajandoCard(modifier = Modifier.fillMaxWidth(), tipo = tipoTarjetaServicio(categoria, ViajandoCardTipo.DESTACADA)) {
            (fotoLocal?.let(::File) ?: negocio.fotoUrl)?.let { foto ->
                SubcomposeAsyncImage(
                    model = foto,
                    contentDescription = "Foto de ${negocio.nombre}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(176.dp).clip(MaterialTheme.shapes.small),
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No se pudo cargar la foto. Revisa la foto antes de enviar.")
                        }
                    },
                )
            }
            if (fotoGuardada && fotoLocal == null && negocio.fotoUrl == null) Text("Foto del teléfono guardada")
            Text(negocio.nombre, style = MaterialTheme.typography.headlineSmall)
            Text(listOfNotNull(categoria, ubicacion.ifBlank { negocio.zona.orEmpty() }.takeIf { it.isNotBlank() }).joinToString(" · "), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(negocio.descripcion)
            Text(negocio.direccion, style = MaterialTheme.typography.bodyMedium)
        }

        ViajandoCard(modifier = Modifier.fillMaxWidth()) {
            Text("Datos para el visitante", style = MaterialTheme.typography.titleMedium)
            Text("Precio: ${negocio.precioParaVistaPrevia()}")
            negocio.horario?.let { Text("Horario: $it") }
            modalidadesDeOferta(negocio.subtipo)[negocio.modalidad]?.let { Text(it) }
            Text("Contacto: ${negocio.contacto}")
        }

        ViajandoCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Un administrador revisará la ficha antes de que aparezca en Explorar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            ViajandoButton(
                texto = if (guardando) "Enviando…" else "Enviar a revisión",
                onClick = onConfirmar,
                acento = ViajandoButtonAcento.TURQUESA,
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth(),
            )
            ViajandoBackButton(
                texto = "Volver a editar",
                onClick = onVolver,
                enabled = !guardando,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

private fun NegocioRequest.precioParaVistaPrevia(): String {
    val centimos = precioCentimos ?: return "Sin precio indicado"
    if (centimos == 0L) return "Gratis"
    val monto = BigDecimal.valueOf(centimos, 2).toPlainString()
    val unidad = etiquetaUnidadOferta(unidadPrecio)?.lowercase()
    return listOfNotNull("S/ $monto", unidad).joinToString(" ")
}
