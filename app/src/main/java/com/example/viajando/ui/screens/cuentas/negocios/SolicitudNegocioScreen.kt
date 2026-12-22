package com.example.viajando.ui.screens.cuentas.negocios

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.DatosSolicitudNegocio
import com.example.viajando.feature.ubicacion.EstadoUbigeos
import com.example.viajando.feature.ubicacion.SelectorUbigeo
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoSelector
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

@Composable
internal fun SolicitudNegocioScreen(
    estado: EstadoSolicitudResponsable,
    onEnviar: (DatosSolicitudNegocio) -> Unit,
    onActualizar: () -> Unit,
    onVolver: () -> Unit,
    ubigeos: EstadoUbigeos,
    onRecargarUbigeos: () -> Unit,
) {
    val enviando = estado is EstadoSolicitudResponsable.Enviando
    val lista = estado as? EstadoSolicitudResponsable.Lista
    val categorias = lista?.categorias ?: (estado as? EstadoSolicitudResponsable.Enviando)?.categorias.orEmpty()
    val pendiente = lista?.solicitudes?.any { it.estado == "PENDIENTE" } == true
    BackHandler(enabled = enviando) {}

    Column(Modifier.fillMaxSize().imePadding()) {
        ViajandoPageTitle("Solicitar acceso de negocio", icono = Icons.Outlined.Storefront)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            ViajandoBackButton(
                texto = "Volver a mi perfil",
                onClick = onVolver,
                enabled = !enviando,
            )
            when (estado) {
                EstadoSolicitudResponsable.Inicial, EstadoSolicitudResponsable.Cargando ->
                    Text("Consultando el estado de tu solicitud…")

                EstadoSolicitudResponsable.SesionVencida ->
                    Text("Tu sesión caducó.", color = MaterialTheme.colorScheme.error)

                is EstadoSolicitudResponsable.Error -> {
                    Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                    ViajandoButton(
                        texto = "Reintentar",
                        onClick = onActualizar,
                        estilo = ViajandoButtonEstilo.BORDE,
                    )
                }

                else -> if (pendiente) {
                    ViajandoCard(Modifier.fillMaxWidth()) {
                        ViajandoStatusChip("Pendiente")
                        Text(
                            lista?.aviso ?: "Tu solicitud está en revisión.",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text("Cuando la aprueben, podrás completar la ficha de tu negocio en Mis negocios.")
                    }
                } else {
                    FormularioSolicitudNegocio(enviando, lista?.aviso, categorias, ubigeos, onRecargarUbigeos, onEnviar)
                }
            }
        }
    }
}

@Composable
private fun FormularioSolicitudNegocio(
    enviando: Boolean,
    aviso: String?,
    categorias: List<CategoriaResponse>,
    ubigeos: EstadoUbigeos,
    onRecargarUbigeos: () -> Unit,
    onEnviar: (DatosSolicitudNegocio) -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var subtipo by rememberSaveable { mutableStateOf("SERVICIO") }
    var categoriaId by rememberSaveable { mutableStateOf<Long?>(null) }
    var personalizada by rememberSaveable { mutableStateOf("") }
    var provincia by rememberSaveable { mutableStateOf<String?>(null) }
    var distrito by rememberSaveable { mutableStateOf<String?>(null) }
    var contacto by rememberSaveable { mutableStateOf("") }
    val disponibles = categorias.filter { it.admiteOferta(subtipo) }
    val categoria = disponibles.firstOrNull { it.id == categoriaId }
    val contactoLimpio = contacto.trim()
    val nombreLimpio = nombre.trim()
    val distritoElegido = distrito
    val completo = nombreLimpio.isNotEmpty() && categoria != null && distritoElegido != null &&
        contactoLimpio.isNotEmpty() && (categoria.permitePersonalizada != 1 || personalizada.isNotBlank())
    val foco = LocalFocusManager.current
    val acento = MaterialTheme.colorScheme.tertiary
    ViajandoCard(Modifier.fillMaxWidth()) {
        ViajandoField(nombre, { nombre = it.take(140) }, "Nombre del negocio",
            modifier = Modifier.fillMaxWidth(), enabled = !enviando, acentoBorde = acento)
        ViajandoSelector(
            etiqueta = "¿Qué ofreces?", indicacion = "Elegir producto o servicio",
            opciones = tiposOferta.keys.toList(), seleccion = subtipo, textoOpcion = tiposOferta::getValue,
            onSeleccionar = {
                subtipo = it
                if (categoria?.admiteOferta(it) != true) {
                    categoriaId = null
                    personalizada = ""
                }
            },
            icono = Icons.Outlined.Inventory2, habilitado = !enviando, acento = acento,
            modifier = Modifier.fillMaxWidth(),
        )
        ViajandoSelector(
            etiqueta = if (subtipo == "BIEN") "Categoría del producto" else "Categoría del servicio",
            indicacion = "Seleccionar categoría", opciones = disponibles, seleccion = categoria,
            textoOpcion = { it.nombre },
            onSeleccionar = {
                if (categoriaId != it.id) personalizada = ""
                categoriaId = it.id
            },
            icono = Icons.Outlined.Category, habilitado = !enviando, acento = acento,
            modifier = Modifier.fillMaxWidth(),
        )
        if (categoria?.permitePersonalizada == 1) {
            ViajandoField(
                personalizada, { personalizada = it.take(80) },
                if (subtipo == "BIEN") "¿Qué producto ofreces?" else "¿Qué servicio ofreces?",
                modifier = Modifier.fillMaxWidth(), enabled = !enviando, acentoBorde = acento,
            )
        }
        SelectorUbigeo(
            estado = ubigeos, provinciaUbigeo = provincia, distritoUbigeo = distrito,
            onProvincia = {
                if (provincia != it) distrito = null
                provincia = it
            },
            onDistrito = { distrito = it },
            onReintentar = onRecargarUbigeos, habilitado = !enviando,
        )
        ViajandoField(contacto, { contacto = it.take(150) }, "Teléfono o correo de contacto",
            modifier = Modifier.fillMaxWidth(), enabled = !enviando, acentoBorde = acento)
        Text(
            "Cuando aprueben tu solicitud, podrás añadir fotos, precios y otros detalles en Mis negocios.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        ViajandoButton(
            texto = if (enviando) "Enviando…" else "Enviar solicitud",
            onClick = {
                if (completo) {
                    foco.clearFocus()
                    onEnviar(
                        DatosSolicitudNegocio(nombreLimpio, subtipo, categoria.id, distritoElegido, contactoLimpio,
                            personalizada.trim().takeIf { categoria.permitePersonalizada == 1 }),
                    )
                }
            },
            enabled = !enviando && completo,
            modifier = Modifier.fillMaxWidth(),
            acento = ViajandoButtonAcento.TURQUESA,
            icono = Icons.AutoMirrored.Outlined.Send,
        )
    }
}
