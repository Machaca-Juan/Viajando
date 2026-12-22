package com.example.viajando.ui.screens.cuentas.administracion

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioResponse
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoFiltro
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.components.tipoTarjetaServicio
import com.example.viajando.ui.theme.ViajandoEspacios
import java.text.Normalizer
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

@Composable
fun AdministracionUsuariosScreen(
    estado: EstadoAdministracionUsuarios,
    onCambiarRol: (Usuario) -> Unit,
    onResolverSolicitud: (Long, Boolean) -> Unit,
    onResolverFicha: (Long, Boolean, String?) -> Unit,
    onReintentar: () -> Unit,
    onVolver: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ViajandoPageTitle("Administración", icono = Icons.Outlined.ManageAccounts)
        ViajandoBackButton(
            texto = "Volver al modo viajero",
            onClick = onVolver,
            modifier = Modifier.padding(
                horizontal = ViajandoEspacios.pantalla,
                vertical = ViajandoEspacios.pequeno,
            ),
        )

        when (estado) {
            EstadoAdministracionUsuarios.Cargando ->
                Text("Cargando administración…", modifier = Modifier.padding(ViajandoEspacios.pantalla))

            EstadoAdministracionUsuarios.SinPermiso ->
                Text("Tu cuenta no tiene permiso para ver esta lista.", modifier = Modifier.padding(ViajandoEspacios.pantalla))

            EstadoAdministracionUsuarios.SesionVencida ->
                Text("Tu sesión caducó.", modifier = Modifier.padding(ViajandoEspacios.pantalla))

            is EstadoAdministracionUsuarios.Error -> {
                Text(estado.mensaje, modifier = Modifier.padding(ViajandoEspacios.pantalla), color = MaterialTheme.colorScheme.error)
                ViajandoBotonTexto(onClick = onReintentar, modifier = Modifier.padding(horizontal = ViajandoEspacios.pantalla)) {
                    Text("Reintentar")
                }
            }

            is EstadoAdministracionUsuarios.Lista -> {
                val mensaje = when {
                    estado.procesandoFichaId != null -> "Actualizando ficha…"
                    estado.procesandoSolicitudId != null -> "Resolviendo solicitud…"
                    estado.procesandoId != null -> "Actualizando rol…"
                    else -> estado.aviso
                }
                if (mensaje != null) {
                    Text(
                        mensaje,
                        modifier = Modifier
                            .padding(horizontal = ViajandoEspacios.pantalla)
                            .padding(bottom = ViajandoEspacios.pequeno)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (estado.procesando) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                ListaAdministracion(
                    estado = estado,
                    onCambiarRol = onCambiarRol,
                    onResolverSolicitud = onResolverSolicitud,
                    onResolverFicha = onResolverFicha,
                )
            }
        }
    }
}

@Composable
private fun ListaAdministracion(
    estado: EstadoAdministracionUsuarios.Lista,
    onCambiarRol: (Usuario) -> Unit,
    onResolverSolicitud: (Long, Boolean) -> Unit,
    onResolverFicha: (Long, Boolean, String?) -> Unit,
) {
    val usuariosPorId = remember(estado.usuarios) { estado.usuarios.associateBy { it.id } }
    val solicitudesPendientes = remember(estado.solicitudes) { estado.solicitudes.filter { it.estado == "PENDIENTE" } }
    val negocios = remember(estado.fichas) {
        estado.fichas.filter { it.tipo == "NEGOCIO" }.sortedBy { it.estado != "PENDIENTE" }
    }
    val atractivosPendientes = remember(estado.fichas) {
        estado.fichas.filter { it.tipo == "ATRACTIVO" && it.estado == "PENDIENTE" }
    }
    var buscar by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf(FiltroNegocios.TODOS) }
    var idParaRechazar by rememberSaveable { mutableStateOf<Long?>(null) }
    val termino = remember(buscar) { buscar.normalizarBusqueda() }
    val negociosVisibles = remember(negocios, filtro, termino, usuariosPorId) {
        negocios.filter { negocio ->
            val nombreResponsable = usuariosPorId[negocio.responsableId]?.nombre.orEmpty()
            (filtro.estado == null || negocio.estado == filtro.estado) &&
                (termino.isEmpty() || negocio.nombre.normalizarBusqueda().contains(termino) ||
                    nombreResponsable.normalizarBusqueda().contains(termino))
        }
    }

    val fichaParaRechazar = estado.fichas.firstOrNull { it.id == idParaRechazar && it.estado == "PENDIENTE" }
    LaunchedEffect(idParaRechazar, fichaParaRechazar) {
        if (fichaParaRechazar == null) idParaRechazar = null
    }
    fichaParaRechazar?.let { ficha ->
        key(ficha.id) {
            DialogoRechazarFicha(
                ficha = ficha,
                procesando = estado.procesandoFichaId == ficha.id,
                aviso = estado.aviso,
                onCerrar = { idParaRechazar = null },
                onConfirmar = { onResolverFicha(ficha.id, false, it) },
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
    ) {
        item {
            ViajandoCard(Modifier.fillMaxWidth()) {
                Text("Negocios registrados", style = MaterialTheme.typography.titleLarge)
                ViajandoField(
                    value = buscar,
                    onValueChange = { buscar = it },
                    label = "Buscar negocio o responsable",
                    modifier = Modifier.fillMaxWidth(),
                    acentoBorde = MaterialTheme.colorScheme.outline,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                ) {
                    FiltroNegocios.entries.forEach { opcion ->
                        ViajandoFiltro(
                            selected = filtro == opcion,
                            onClick = { filtro = opcion },
                            label = { Text(opcion.etiqueta) },
                            dorado = true,
                        )
                    }
                }
            }
        }
        if (negociosVisibles.isEmpty()) {
            item {
                Text(if (negocios.isEmpty()) "Todavía no hay negocios registrados." else "No hay negocios que coincidan con la búsqueda y el estado.")
            }
        }
        items(negociosVisibles, key = { "negocio-${it.id}" }) { negocio ->
            val responsable = negocio.responsableId?.let { id ->
                usuariosPorId[id]?.nombre ?: "Cuenta #$id"
            } ?: "Sin responsable asignado"
            FichaAdministracion(
                ficha = negocio,
                responsable = responsable,
                procesando = estado.procesando,
                onPublicar = { onResolverFicha(negocio.id, true, null) },
                onRechazar = { idParaRechazar = negocio.id },
            )
        }

        item { Text("Solicitudes de modo negocio", style = MaterialTheme.typography.titleLarge) }
        if (solicitudesPendientes.isEmpty()) {
            item { Text("No hay solicitudes pendientes.") }
        }
        items(solicitudesPendientes, key = { "solicitud-${it.id}" }) { solicitud ->
            ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                Text(solicitud.nombre, style = MaterialTheme.typography.titleMedium)
                Text(solicitud.correo)
                Text(solicitud.motivo)
                Row(horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
                    ViajandoBotonTexto(onClick = { onResolverSolicitud(solicitud.id, true) }, enabled = !estado.procesando) {
                        Text("Aprobar")
                    }
                    ViajandoBotonTexto(onClick = { onResolverSolicitud(solicitud.id, false) }, enabled = !estado.procesando) {
                        Text("Rechazar")
                    }
                }
            }
        }

        if (atractivosPendientes.isNotEmpty()) {
            item { Text("Atractivos pendientes de revisión", style = MaterialTheme.typography.titleLarge) }
            items(atractivosPendientes, key = { "atractivo-${it.id}" }) { atractivo ->
                FichaAdministracion(
                    ficha = atractivo,
                    responsable = null,
                    procesando = estado.procesando,
                    onPublicar = { onResolverFicha(atractivo.id, true, null) },
                    onRechazar = { idParaRechazar = atractivo.id },
                )
            }
        }

        item { Text("Usuarios", style = MaterialTheme.typography.titleLarge) }
        items(estado.usuarios, key = { "usuario-${it.id}" }) { usuario ->
            ViajandoCard(
                modifier = Modifier.fillMaxWidth(),
                bordePersonalizado = MaterialTheme.colorScheme.outline,
            ) {
                Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                Text(usuario.correo)
                Text("Rol: ${usuario.rol.name.lowercase().replace('_', ' ')}")
                if (usuario.rol == Rol.RESPONSABLE_NEGOCIO) {
                    ViajandoBotonTexto(onClick = { onCambiarRol(usuario) }, enabled = !estado.procesando) {
                        Text("Quitar rol de responsable")
                    }
                }
            }
        }
    }
}

@Composable
private fun FichaAdministracion(
    ficha: NegocioResponse,
    responsable: String?,
    procesando: Boolean,
    onPublicar: () -> Unit,
    onRechazar: () -> Unit,
) {
    ViajandoCard(modifier = Modifier.fillMaxWidth(), tipo = tipoTarjetaServicio(ficha.categoria)) {
        Text(ficha.nombre, style = MaterialTheme.typography.titleMedium)
        if (responsable != null) Text("Responsable: $responsable")
        Text("${ficha.categoria ?: "Lugar"} · ${ficha.zona}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        ViajandoStatusChip(ficha.estado.lowercase().replaceFirstChar { it.uppercase() })
        if (ficha.estado == "RECHAZADO") {
            ficha.motivoRechazo?.let { Text("Motivo: $it", color = MaterialTheme.colorScheme.error) }
        }

        if (ficha.estado == "PENDIENTE") {
            Text(ficha.direccion)
            Text(ficha.descripcion)
            ficha.horario?.let { Text("Horario: $it") }
            ficha.contacto?.let { Text("Contacto: $it") }
            Row(horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
                ViajandoButton(texto = "Publicar", onClick = onPublicar, enabled = !procesando)
                ViajandoBotonTexto(onClick = onRechazar, enabled = !procesando) { Text("Rechazar") }
            }
        }
    }
}

private enum class FiltroNegocios(val etiqueta: String, val estado: String?) {
    TODOS("Todos", null),
    PENDIENTES("Pendientes", "PENDIENTE"),
    PUBLICADOS("Publicados", "PUBLICADO"),
    RECHAZADOS("Rechazados", "RECHAZADO"),
}

private val marcasDiacriticas = Regex("\\p{Mn}+")

private fun String.normalizarBusqueda(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(marcasDiacriticas, "")

@Composable
private fun DialogoRechazarFicha(
    ficha: NegocioResponse,
    procesando: Boolean,
    aviso: String?,
    onCerrar: () -> Unit,
    onConfirmar: (String) -> Unit,
) {
    var motivo by rememberSaveable { mutableStateOf("") }
    var enviado by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!procesando) onCerrar() },
        title = { Text("Rechazar ficha") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
                Text("Indica qué hay que corregir en «${ficha.nombre}».")
                ViajandoField(
                    value = motivo,
                    onValueChange = { if (it.length <= 500) motivo = it },
                    label = "Motivo del rechazo",
                    singleLine = false,
                    maxLines = 5,
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (enviado && aviso != null) Text(aviso, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            ViajandoBotonTexto(
                enabled = !procesando && motivo.trim().length in 5..500,
                onClick = { enviado = true; onConfirmar(motivo.trim()) },
            ) { Text(if (procesando) "Rechazando…" else "Confirmar rechazo") }
        },
        dismissButton = {
            ViajandoBotonTexto(onClick = onCerrar, enabled = !procesando) { Text("Cancelar") }
        },
    )
}
