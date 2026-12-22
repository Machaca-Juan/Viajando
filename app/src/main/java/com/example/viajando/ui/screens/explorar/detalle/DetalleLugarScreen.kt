package com.example.viajando.ui.screens.explorar.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Accessible
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.ui.screens.cuentas.guardados.ControlFavorito
import com.example.viajando.ui.screens.cuentas.guardados.FavoritosViewModel
import com.example.viajando.ui.screens.cuentas.negocios.modalidadesDeOferta
import com.example.viajando.feature.explorar.data.remote.dto.ResenaPublicaDto
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoDialogo
import com.example.viajando.ui.components.ViajandoEtiquetaDorada
import com.example.viajando.ui.components.ViajandoOutlinedFieldColors
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.components.tipoTarjetaServicio
import com.example.viajando.ui.theme.ViajandoColor
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.explorar.componentes.FotoLugarConValoracion
import com.example.viajando.ui.screens.explorar.componentes.esFestividad
import com.example.viajando.ui.screens.explorar.componentes.etiquetaTipo
import com.example.viajando.ui.screens.explorar.componentes.separarCreditoFoto
import com.example.viajando.ui.screens.explorar.componentes.textoAltitud
import com.example.viajando.ui.screens.explorar.componentes.textoDuracion
import com.example.viajando.ui.screens.explorar.componentes.textoFechas
import com.example.viajando.ui.screens.explorar.componentes.textoPrecio
import com.example.viajando.ui.screens.explorar.componentes.textoTemperatura

@Composable
fun DetalleLugarScreen(
    onVolver: () -> Unit,
    usuarioId: Long? = null,
    textoVolver: String = "Volver al catálogo",
    onSesionVencida: () -> Unit = {},
    onIniciarSesion: () -> Unit = {},
    onAgregarAItinerario: (Lugar) -> Unit = {},
    favoritos: FavoritosViewModel? = null,
    viewModel: DetalleLugarViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val lugar = estado.lugar
    val estadoFavoritos = favoritos?.estado?.collectAsStateWithLifecycle()?.value
    LaunchedEffect(usuarioId) { viewModel.vincularUsuario(usuarioId) }
    LaunchedEffect(estado.sesionVencida) { if (estado.sesionVencida) onSesionVencida() }

    Column(modifier = Modifier.fillMaxSize()) {
        ViajandoPageTitle("Detalle del lugar")
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            ViajandoBackButton(texto = textoVolver, onClick = onVolver)
            when {
                estado.cargando -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                estado.error != null -> ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                    Text(estado.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    ViajandoButton(
                        texto = "Reintentar", onClick = viewModel::cargar,
                        estilo = ViajandoButtonEstilo.BORDE, icono = Icons.Outlined.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                lugar != null -> {
                    PortadaLugar(
                        lugar, onAgregar = { onAgregarAItinerario(lugar) },
                        errorFavorito = estadoFavoritos?.errorAlGuardar ?: estadoFavoritos?.error,
                    ) {
                        ControlFavorito(lugar, estadoFavoritos, favoritos, onIniciarSesion)
                    }
                    InformacionLugar(lugar)
                    GuiaLugar(lugar)
                    ResenasLugar(estado, usuarioId, onIniciarSesion, viewModel)
                    UbicacionLugar(lugar)
                }
            }
        }
    }
}

@Composable
private fun PortadaLugar(
    lugar: Lugar,
    onAgregar: () -> Unit,
    errorFavorito: String?,
    favorito: @Composable () -> Unit,
) {
    val negocio = lugar.tipo == TipoLugar.NEGOCIO
    val texto = remember(lugar.descripcion) { separarCreditoFoto(lugar.descripcion) }
    var mostrarCredito by rememberSaveable(lugar.id) { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    if (mostrarCredito) texto.creditoFoto?.let { credito ->
        ViajandoDialogo(
            titulo = credito.titulo,
            icono = Icons.Outlined.Info,
            onCerrar = { mostrarCredito = false },
            confirmar = {
                ViajandoButton(
                    "Ver en Wikimedia Commons", onClick = { uriHandler.openUri(credito.fuente) },
                    acento = ViajandoButtonAcento.TURQUESA,
                )
            },
            cancelar = {
                ViajandoBotonTexto(onClick = { mostrarCredito = false }) { Text("Cerrar") }
            },
        ) { Text(credito.atribucion) }
    }
    ViajandoCard(
        modifier = Modifier.fillMaxWidth(),
        tipo = tipoTarjetaServicio(lugar.categoria, if (negocio) ViajandoCardTipo.DESTACADA else ViajandoCardTipo.CULTURA),
        contentPadding = PaddingValues(0.dp),
        fondoNeutro = true,
    ) {
        FotoLugarConValoracion(
            lugar, Modifier.fillMaxWidth().height(224.dp),
            onVerCredito = if (texto.creditoFoto != null) ({ mostrarCredito = true }) else null,
            favorito = favorito,
        )
        Column(
            modifier = Modifier.padding(horizontal = ViajandoEspacios.seccion, vertical = ViajandoEspacios.contenido),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ViajandoStatusChip(
                    lugar.etiquetaTipo(),
                    acento = if (negocio) ViajandoButtonAcento.TURQUESA else ViajandoButtonAcento.ROSA,
                )
                lugar.categoria.takeIf { it.isNotBlank() }?.let { ViajandoStatusChip(it) }
            }
            Text(lugar.nombre, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            val ubicacion = listOfNotNull(lugar.distrito, lugar.provincia)
                .filter(String::isNotBlank).distinctBy { it.lowercase() }.joinToString(" · ")
            if (ubicacion.isNotEmpty()) {
                Text(ubicacion, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            }
            if (texto.descripcion.isNotBlank()) Text(texto.descripcion, style = MaterialTheme.typography.bodyMedium)
            errorFavorito?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            ViajandoButton(
                texto = "Agregar a un itinerario", onClick = onAgregar,
                modifier = Modifier.fillMaxWidth(), icono = Icons.Outlined.Add,
                acento = if (negocio) ViajandoButtonAcento.TURQUESA else ViajandoButtonAcento.ROSA,
            )
        }
    }
}

@Composable
private fun InformacionLugar(lugar: Lugar) {
    val negocio = lugar.tipo == TipoLugar.NEGOCIO
    val tipoOferta = lugar.subtipo ?: "SERVICIO"
    val datos = buildList {
        add(DatoFicha("Precio", lugar.textoPrecio(), Icons.Outlined.Payments, destacado = true))
        if (lugar.esFestividad) add(DatoFicha("Fechas", lugar.textoFechas(), Icons.Outlined.CalendarMonth))
        if (negocio) {
            add(DatoFicha("Horario", lugar.horario, Icons.Outlined.Schedule))
            add(DatoFicha("Contacto", lugar.contacto, Icons.Outlined.Call))
            val modalidad = modalidadesDeOferta(tipoOferta)[lugar.modalidad]
            add(if (tipoOferta == "BIEN") DatoFicha("Entrega", modalidad, Icons.Outlined.LocalShipping)
                else DatoFicha("Reserva", modalidad, Icons.Outlined.ConfirmationNumber))
        }
    }
    ViajandoCard(modifier = Modifier.fillMaxWidth(), tipo = ViajandoCardTipo.COMPRAS, fondoNeutro = true) {
        TituloFicha(if (negocio) "Información del negocio" else "Datos para tu visita", Icons.Outlined.Info)
        DatosEnCuadricula(datos)
    }
}

private data class DatoFicha(
    val etiqueta: String,
    val valor: String?,
    val icono: ImageVector,
    val nota: String? = null,
    val destacado: Boolean = false,
)

@Composable
private fun DatosEnCuadricula(datos: List<DatoFicha>) {
    val esquema = MaterialTheme.colorScheme
    val oscuro = esquema.background == ViajandoColor.FondoOscuro
    datos.filterNot { it.valor.isNullOrBlank() }.chunked(2).forEach { fila ->
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            fila.forEach { dato ->
                val fondo = if (!dato.destacado) lerp(esquema.surface, esquema.tertiaryContainer, .50f)
                    else if (oscuro) ViajandoColor.FondoDoradoNoche else ViajandoColor.DoradoSuave
                val tinta = if (!dato.destacado) esquema.onSurface
                    else if (oscuro) ViajandoColor.TintaDoradaNoche else ViajandoColor.TintaDorada
                Surface(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    color = fondo,
                    contentColor = tinta,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconoFicha(dato.icono)
                            Text(dato.etiqueta, style = MaterialTheme.typography.labelLarge)
                        }
                        Text(dato.valor.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                        dato.nota?.takeIf(String::isNotBlank)?.let {
                            Text(it, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuiaLugar(lugar: Lugar) {
    val guia = lugar.guia ?: return
    val esquema = MaterialTheme.colorScheme
    val dorado = if (esquema.background == ViajandoColor.FondoOscuro) ViajandoColor.DoradoNoche else ViajandoColor.Dorado
    ViajandoCard(modifier = Modifier.fillMaxWidth(), tipo = ViajandoCardTipo.NATURALEZA, fondoNeutro = true) {
        TituloFicha("Guía para tu visita", Icons.AutoMirrored.Outlined.MenuBook)
        DatosEnCuadricula(
            listOf(
                DatoFicha("Altitud", lugar.textoAltitud(), Icons.Outlined.Terrain),
                DatoFicha("Clima", lugar.textoTemperatura(conReferencia = false), Icons.Outlined.Thermostat,
                    nota = guia.referenciaTemperatura),
                DatoFicha("Mejor época", guia.mejorEpoca, Icons.Outlined.WbSunny),
                DatoFicha("Duración", lugar.textoDuracion(), Icons.Outlined.Schedule),
            ),
        )
        listOf(
            DatoFicha("Cómo llegar", guia.comoLlegar, Icons.AutoMirrored.Outlined.DirectionsWalk) to esquema.tertiary,
            DatoFicha("Accesibilidad", guia.accesibilidad, Icons.AutoMirrored.Outlined.Accessible) to esquema.tertiary,
            DatoFicha("Reservas o permisos", guia.reservasOPermisos, Icons.Outlined.ConfirmationNumber) to esquema.secondary,
        ).forEach { (dato, acento) ->
            dato.valor?.takeIf(String::isNotBlank)?.let { valor ->
                SeccionGuia(dato.etiqueta, dato.icono, acento)
                Text(valor, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (guia.actividades.isNotEmpty()) {
            SeccionGuia("Qué hacer", Icons.Outlined.Explore, esquema.tertiary)
            guia.actividades.forEach { actividad ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconoFicha(Icons.Outlined.Place, 17.dp, Modifier.padding(top = 2.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            actividad.titulo + actividad.duracionMinutos?.let { " · $it min" }.orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        actividad.descripcion?.takeIf(String::isNotBlank)?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        if (guia.recomendaciones.isNotEmpty()) {
            SeccionGuia("Recomendaciones", Icons.Outlined.Lightbulb, dorado)
            guia.recomendaciones.forEach {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconoFicha(Icons.Outlined.CheckCircleOutline, 17.dp, Modifier.padding(top = 2.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        guia.fuenteUrl?.takeIf { it.startsWith("https://") }?.let { fuente ->
            val uriHandler = LocalUriHandler.current
            TextButton(onClick = { uriHandler.openUri(fuente) }) {
                IconoFicha(Icons.AutoMirrored.Outlined.OpenInNew, 17.dp, Modifier.padding(end = 7.dp))
                Text("Consultar fuente")
            }
        }
    }
}

@Composable
private fun SeccionGuia(titulo: String, icono: ImageVector, acento: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(Modifier.width(28.dp), thickness = 2.dp, color = acento)
        HorizontalDivider(Modifier.weight(1f), color = acento.copy(alpha = .28f))
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconoFicha(icono, 21.dp)
        Text(titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
    }
}

@Composable
private fun IconoFicha(icono: ImageVector, tamano: Dp = 18.dp, modifier: Modifier = Modifier) {
    val oscuro = MaterialTheme.colorScheme.background == ViajandoColor.FondoOscuro
    Icon(
        icono, contentDescription = null,
        modifier = modifier.size(tamano),
        tint = if (oscuro) Color.White else Color.Black,
    )
}

@Composable
private fun ResenasLugar(
    estado: DetalleUiState,
    usuarioId: Long?,
    onIniciarSesion: () -> Unit,
    viewModel: DetalleLugarViewModel,
) {
    var mostrarFormulario by rememberSaveable(usuarioId) { mutableStateOf(false) }
    var mostrarTodas by rememberSaveable { mutableStateOf(false) }
    var puntuacion by rememberSaveable(usuarioId) { mutableIntStateOf(0) }
    var comentario by rememberSaveable(usuarioId) { mutableStateOf("") }
    LaunchedEffect(estado.avisoResena) {
        if (estado.avisoResena != null) mostrarFormulario = false
    }
    ViajandoCard(modifier = Modifier.fillMaxWidth(), tipo = ViajandoCardTipo.CULTURA, fondoNeutro = true) {
        TituloFicha("Reseñas", Icons.Outlined.RateReview, acento = ViajandoButtonAcento.ROSA)
        if (mostrarFormulario && usuarioId != null) {
            Text("Tu puntuación", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                (1..5).forEach { estrellas ->
                    IconButton(onClick = { puntuacion = estrellas }, enabled = !estado.guardandoResena) {
                        Icon(
                            if (estrellas <= puntuacion) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (estrellas == 1) "1 estrella" else "$estrellas estrellas",
                            tint = if (MaterialTheme.colorScheme.background == ViajandoColor.FondoOscuro)
                                ViajandoColor.DoradoNoche else ViajandoColor.BordeCompras,
                        )
                    }
                }
            }
            OutlinedTextField(
                value = comentario, onValueChange = { comentario = it.take(1000) },
                modifier = Modifier.fillMaxWidth(), label = { Text("Cuenta tu experiencia") },
                supportingText = { Text("${comentario.length}/1000") }, minLines = 3, maxLines = 6,
                enabled = !estado.guardandoResena,
                colors = ViajandoOutlinedFieldColors(MaterialTheme.colorScheme.secondary),
            )
            estado.errorAlPublicar?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            ViajandoButton(
                texto = if (estado.guardandoResena) "Guardando reseña…" else "Guardar reseña",
                onClick = { viewModel.publicarResena(puntuacion, comentario) },
                enabled = puntuacion > 0 && comentario.isNotBlank() && !estado.guardandoResena,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = { mostrarFormulario = false }, enabled = !estado.guardandoResena) { Text("Cancelar") }
        } else {
            ViajandoButton(
                texto = when {
                    usuarioId == null -> "Iniciar sesión para reseñar"
                    estado.resenaPropia != null -> "Editar mi reseña"
                    else -> "Escribir una reseña"
                },
                onClick = {
                    if (usuarioId == null) onIniciarSesion()
                    else {
                        estado.resenaPropia?.let {
                            puntuacion = it.puntuacion
                            comentario = it.comentario
                        }
                        mostrarFormulario = true
                    }
                },
                acento = ViajandoButtonAcento.ROSA, modifier = Modifier.fillMaxWidth(),
                enabled = !estado.guardandoResena,
            )
        }
        estado.avisoResena?.let { Text(it, color = MaterialTheme.colorScheme.tertiary) }
        if (!estado.cargandoResenas && estado.errorResenas == null && estado.resenas.isEmpty()) {
            Text("Aún no hay reseñas.", style = MaterialTheme.typography.bodyMedium)
        }
        estado.resenas.take(2).forEach { resena ->
            TarjetaResena(resena, maxLineas = 3)
        }
        if (estado.resenas.isNotEmpty()) {
            ViajandoButton(
                texto = if (estado.resenas.size == 1 && !estado.masResenas) "Ver reseña completa" else "Ver todas las reseñas",
                onClick = { mostrarTodas = true },
                modifier = Modifier.fillMaxWidth(),
                estilo = ViajandoButtonEstilo.BORDE,
                acento = ViajandoButtonAcento.ROSA,
                icono = Icons.Outlined.Forum,
            )
        } else {
            EstadoCargaResenas(estado, { viewModel.cargarResenas() })
        }
    }
    if (mostrarTodas) {
        ViajandoDialogo(
            titulo = "Todas las reseñas",
            icono = Icons.Outlined.RateReview,
            acento = ViajandoButtonAcento.ROSA,
            onCerrar = { mostrarTodas = false },
            confirmar = {
                ViajandoButton("Cerrar", onClick = { mostrarTodas = false }, acento = ViajandoButtonAcento.ROSA)
            },
        ) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(estado.resenas, key = { it.id }) { resena -> TarjetaResena(resena) }
                item {
                    when {
                        estado.cargandoResenas || estado.errorResenas != null ->
                            EstadoCargaResenas(estado, { viewModel.cargarResenas(desdeInicio = estado.resenas.isEmpty()) })
                        estado.masResenas -> ViajandoButton(
                            "Cargar más reseñas", onClick = { viewModel.cargarResenas(desdeInicio = false) },
                            modifier = Modifier.fillMaxWidth(),
                            estilo = ViajandoButtonEstilo.BORDE,
                            acento = ViajandoButtonAcento.ROSA,
                            icono = Icons.Outlined.KeyboardArrowDown,
                        )
                        estado.resenas.isEmpty() -> Text("Aún no hay reseñas.")
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaResena(resena: ResenaPublicaDto, maxLineas: Int = Int.MAX_VALUE) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = lerp(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.colorScheme.secondaryContainer, .45f),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(resena.autor, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                ViajandoEtiquetaDorada("${resena.puntuacion} / 5", Icons.Filled.Star)
            }
            Text(
                resena.comentario, style = MaterialTheme.typography.bodyMedium,
                maxLines = maxLineas, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EstadoCargaResenas(estado: DetalleUiState, onReintentar: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (estado.cargandoResenas) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        }
        estado.errorResenas?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            ViajandoBotonTexto(onClick = onReintentar, icono = Icons.Outlined.Refresh) { Text("Reintentar") }
        }
    }
}

@Composable
internal fun TituloFicha(
    titulo: String,
    icono: ImageVector,
    acento: ViajandoButtonAcento = ViajandoButtonAcento.TURQUESA,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = MaterialTheme.shapes.small,
            color = if (acento == ViajandoButtonAcento.ROSA) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.tertiaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) { IconoFicha(icono, 20.dp) }
        }
        Text(titulo, style = MaterialTheme.typography.titleLarge)
    }
}
