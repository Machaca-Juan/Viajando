package com.example.viajando.ui.screens.viaje.itinerarios

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.ui.screens.explorar.catalogo.PortadasRecomendadas
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoDialogo
import com.example.viajando.ui.components.ViajandoEtiquetaDorada
import com.example.viajando.ui.components.ViajandoIcono
import com.example.viajando.ui.components.ViajandoOutlinedFieldColors
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios
import kotlinx.coroutines.delay
import com.example.viajando.ui.screens.viaje.recorrido.EncabezadoDia
import com.example.viajando.ui.screens.viaje.recorrido.MapaItinerario
import com.example.viajando.ui.screens.viaje.recorrido.TarjetaParada

@Composable
fun ViajeScreen(
    usuario: Usuario?,
    viewModel: ViajeViewModel,
    onIniciarSesion: () -> Unit,
    onAbrirLugar: (Long) -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val recomendados by viewModel.recomendados.collectAsStateWithLifecycle()
    val editor = estado.editor
    LaunchedEffect(editor == null) {
        if (editor == null) viewModel.cargarRecomendados()
    }
    LaunchedEffect(usuario?.id) {
        viewModel.vincularUsuario(usuario?.id)
        if (usuario != null && !viewModel.estado.value.listaCargada) viewModel.cargar()
    }
    var confirmarEliminar by remember(usuario?.id) { mutableStateOf<Long?>(null) }

    Column(Modifier.fillMaxSize()) {
        ViajandoPageTitle("Mis itinerarios")
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            when {
                usuario == null -> ViajandoCard(tipo = ViajandoCardTipo.DESTACADA) {
                    ViajandoIcono(Icons.Outlined.Map)
                    Text("Planifica tu viaje", style = MaterialTheme.typography.titleLarge)
                    Text("Inicia sesión para armar un itinerario con lugares de Explorar y guardarlo en tu cuenta.")
                    ViajandoButton(
                        "Iniciar sesión", onIniciarSesion,
                        modifier = Modifier.fillMaxWidth(),
                        acento = ViajandoButtonAcento.TURQUESA,
                    )
                }
                editor != null -> FormularioItinerario(editor, estado, viewModel, onAbrirLugar)
                else -> {
                    ViajandoCard(tipo = ViajandoCardTipo.DESTACADA, fondoNeutro = true) {
                        ViajandoButton(
                            "Crear itinerario", { viewModel.nuevo() },
                            modifier = Modifier.fillMaxWidth(), enabled = !estado.operando,
                            icono = Icons.Outlined.Add, acento = ViajandoButtonAcento.TURQUESA,
                        )
                        if (estado.operando) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                        estado.aviso?.let { Text(it, color = MaterialTheme.colorScheme.tertiary) }
                        estado.error?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                            ViajandoBotonTexto(onClick = viewModel::cargar) { Text("Actualizar mis itinerarios") }
                        }
                        if (estado.listaCargada && estado.itinerarios.isEmpty()) {
                            Text("Tus itinerarios guardados aparecerán aquí.")
                        }
                    }
                    estado.itinerarios.forEach { plan ->
                        val duracion = if (plan.dias == 1) "1 día" else "${plan.dias} días"
                        ViajandoCard(bordePersonalizado = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ViajandoIcono(Icons.Outlined.Map)
                                Column(Modifier.weight(1f)) {
                                    Text(plan.nombre, style = MaterialTheme.typography.titleMedium)
                                    Text(plan.fechaInicio.take(10), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                ViajandoEtiquetaDorada(duracion, Icons.Outlined.Schedule)
                            }
                            Row(
                                Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ViajandoButton(
                                    "Ver y editar", { viewModel.abrir(plan.id) },
                                    modifier = Modifier.weight(1f), enabled = !estado.operando,
                                    icono = Icons.Outlined.Edit, estilo = ViajandoButtonEstilo.BORDE,
                                    acento = ViajandoButtonAcento.TURQUESA,
                                )
                                IconButton(
                                    onClick = { confirmarEliminar = plan.id }, enabled = !estado.operando,
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    ),
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, "Eliminar ${plan.nombre}")
                                }
                            }
                        }
                    }
                }
            }
            if (editor == null && recomendados.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                ) {
                    ViajandoIcono(Icons.Outlined.Explore, tamano = 32.dp)
                    Text(
                        "Recomendados",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                ViajandoCard(
                    tipo = ViajandoCardTipo.DESTACADA, fondoNeutro = true,
                    contentPadding = PaddingValues(6.dp),
                ) {
                    PortadasRecomendadas(recomendados, onAbrirLugar, titulo = "Ideas para tu viaje")
                }
            }
        }
    }

    confirmarEliminar?.let { id ->
        ViajandoDialogo(
            titulo = "¿Eliminar este itinerario?",
            icono = Icons.Outlined.DeleteOutline,
            acento = ViajandoButtonAcento.ROSA,
            onCerrar = { confirmarEliminar = null },
            confirmar = {
                ViajandoButton("Eliminar", onClick = {
                    confirmarEliminar = null
                    viewModel.eliminar(id)
                }, acento = ViajandoButtonAcento.ROSA)
            },
            cancelar = { ViajandoBotonTexto(onClick = { confirmarEliminar = null }) { Text("Cancelar") } },
        ) { Text("Se quitará de tus viajes guardados.") }
    }
}

@Composable
private fun FormularioItinerario(
    editor: EditorViaje,
    estado: EstadoViaje,
    viewModel: ViajeViewModel,
    onAbrirLugar: (Long) -> Unit,
) {
    var elegirParada by remember { mutableStateOf(false) }
    var confirmarCerrar by remember { mutableStateOf(false) }
    val habilitado = !estado.operando
    val dias = editor.dias.toIntOrNull()?.coerceIn(1, 30) ?: 1
    val coloresCampos = ViajandoOutlinedFieldColors(MaterialTheme.colorScheme.tertiary)

    ViajandoCard(tipo = ViajandoCardTipo.DESTACADA, fondoNeutro = true) {
        Text(if (editor.id == null) "Nuevo itinerario" else "Editar itinerario", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = editor.nombre, onValueChange = { valor -> viewModel.editar { it.copy(nombre = valor.take(140)) } },
            modifier = Modifier.fillMaxWidth(), label = { Text("Nombre del viaje") },
            singleLine = true, enabled = habilitado, colors = coloresCampos,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = editor.fechaInicio, onValueChange = { valor -> viewModel.editar { it.copy(fechaInicio = valor.take(10)) } },
                modifier = Modifier.weight(1f), label = { Text("Fecha de inicio") },
                supportingText = { Text("AAAA-MM-DD") }, singleLine = true, enabled = habilitado, colors = coloresCampos,
            )
            OutlinedTextField(
                value = editor.dias, onValueChange = { valor -> viewModel.editar { it.copy(dias = valor.filter(Char::isDigit).take(2)) } },
                modifier = Modifier.weight(.55f), label = { Text("Días") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true, enabled = habilitado, colors = coloresCampos,
            )
        }
        OutlinedTextField(
            value = editor.presupuesto, onValueChange = { valor -> viewModel.editar { it.copy(presupuesto = valor.take(12)) } },
            modifier = Modifier.fillMaxWidth(), label = { Text("Presupuesto en soles (opcional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true, enabled = habilitado, colors = coloresCampos,
        )
    }

    ViajandoCard {
        Text("Paradas", style = MaterialTheme.typography.titleMedium)
        ViajandoButton(
            "Agregar del catálogo", { elegirParada = true },
            modifier = Modifier.fillMaxWidth(), enabled = habilitado, icono = Icons.Outlined.Search,
            acento = ViajandoButtonAcento.TURQUESA,
        )
    }
    MapaItinerario(editor.paradas, onAbrirLugar, viewModel::trazarRecorrido)
    editor.paradas.forEachIndexed { indice, parada ->
        val anterior = editor.paradas.getOrNull(indice - 1)
        val siguiente = editor.paradas.getOrNull(indice + 1)
        if (anterior?.dia != parada.dia) EncabezadoDia(parada.dia)
        TarjetaParada(parada, indice + 1, onAbrirLugar) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.weight(1f)) {
                    SelectorDia(parada.dia, dias, habilitado) { viewModel.cambiarDia(indice, it) }
                }
                AccionParada(Icons.Outlined.KeyboardArrowUp, "Subir ${parada.nombre}",
                    habilitado && anterior?.dia == parada.dia) { viewModel.mover(indice, -1) }
                AccionParada(Icons.Outlined.KeyboardArrowDown, "Bajar ${parada.nombre}",
                    habilitado && siguiente?.dia == parada.dia) { viewModel.mover(indice, 1) }
                AccionParada(Icons.Outlined.DeleteOutline, "Quitar ${parada.nombre}", habilitado, quitar = true) {
                    viewModel.quitar(indice)
                }
            }
        }
    }

    ViajandoCard {
        estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        estado.aviso?.let { Text(it, color = MaterialTheme.colorScheme.tertiary) }
        ViajandoButton(
            if (estado.operando) "Guardando…" else "Guardar itinerario", viewModel::guardar,
            modifier = Modifier.fillMaxWidth(), enabled = habilitado, acento = ViajandoButtonAcento.TURQUESA,
        )
        ViajandoBotonTexto(onClick = { confirmarCerrar = true }, enabled = habilitado) { Text("Cancelar edición") }
    }

    if (elegirParada) CatalogoDeParadas(viewModel, dias, estado, onCerrar = { elegirParada = false })
    if (confirmarCerrar) {
        ViajandoDialogo(
            titulo = "¿Descartar la edición?",
            icono = Icons.Outlined.Info,
            acento = ViajandoButtonAcento.ROSA,
            onCerrar = { confirmarCerrar = false },
            confirmar = {
                ViajandoButton("Descartar", onClick = {
                    confirmarCerrar = false
                    viewModel.cerrarEditor()
                }, acento = ViajandoButtonAcento.ROSA)
            },
            cancelar = { ViajandoBotonTexto(onClick = { confirmarCerrar = false }) { Text("Seguir editando") } },
        ) { Text("Los cambios de esta edición se perderán.") }
    }
}

@Composable
private fun CatalogoDeParadas(viewModel: ViajeViewModel, dias: Int, estado: EstadoViaje, onCerrar: () -> Unit) {
    var consulta by remember { mutableStateOf("") }
    var dia by remember { mutableStateOf(1) }
    var lugares by remember { mutableStateOf(emptyList<Lugar>()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reintentos by remember { mutableStateOf(0) }
    LaunchedEffect(consulta, reintentos) {
        cargando = true
        error = null
        if (consulta.isNotBlank()) delay(300)
        viewModel.buscarParadas(consulta)
            .onSuccess { lugares = it }
            .onFailure { error = it.message ?: "No se pudo buscar en el catálogo." }
        cargando = false
    }
    ViajandoDialogo(
        titulo = "Agregar paradas",
        icono = Icons.Outlined.Search,
        onCerrar = onCerrar,
        contenido = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = consulta, onValueChange = { consulta = it.take(140) },
                    label = { Text("Buscar un lugar o negocio") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ViajandoOutlinedFieldColors(MaterialTheme.colorScheme.tertiary),
                )
                SelectorDia(dia, dias, true) { dia = it }
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                estado.aviso?.let { Text(it, color = MaterialTheme.colorScheme.tertiary) }
                when {
                    cargando -> CircularProgressIndicator()
                    error != null -> {
                        Text(error.orEmpty())
                        TextButton(onClick = { reintentos++ }) { Text("Reintentar") }
                    }
                    lugares.isEmpty() -> Text("Sin resultados.")
                    else -> LazyColumn(
                        Modifier.weight(1f, fill = false).heightIn(max = 252.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(lugares, key = { it.id }) { lugar ->
                            val yaAgregado = estado.editor?.paradas.orEmpty().any { it.lugarId == lugar.id && it.dia == dia }
                            OpcionDialogoRuta(
                                titulo = lugar.nombre,
                                detalle = if (yaAgregado) "Ya está en el día $dia"
                                    else listOfNotNull(lugar.categoria, lugar.distrito).joinToString(" · "),
                                habilitado = !yaAgregado,
                                onClick = { viewModel.agregar(lugar, dia) },
                            )
                        }
                    }
                }
            }
        },
        confirmar = { ViajandoButton("Listo", onCerrar, acento = ViajandoButtonAcento.TURQUESA) },
    )
}

@Composable
private fun SelectorDia(dia: Int, dias: Int, habilitado: Boolean, onElegir: (Int) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        val esquema = MaterialTheme.colorScheme
        FilledTonalButton(
            onClick = { abierto = true },
            enabled = habilitado && (dias > 1 || dia > dias),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = esquema.tertiaryContainer, contentColor = esquema.onTertiaryContainer,
                disabledContainerColor = esquema.tertiaryContainer.copy(alpha = 0.58f),
                disabledContentColor = esquema.onTertiaryContainer,
            ),
        ) {
            Text("Día $dia")
            Icon(Icons.Outlined.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false },
            shape = MaterialTheme.shapes.medium,
            containerColor = esquema.surfaceContainerLow,
            border = BorderStroke(1.dp, esquema.tertiary.copy(alpha = .45f)),
        ) {
            (1..dias).forEach { opcion ->
                DropdownMenuItem(text = { Text("Día $opcion") }, onClick = {
                    abierto = false
                    onElegir(opcion)
                })
            }
        }
    }
}

@Composable
internal fun AgregarDesdeFicha(
    lugar: Lugar,
    viewModel: ViajeViewModel,
    onIrAViaje: () -> Unit,
    onCerrar: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        if (estado.editor == null && !estado.listaCargada) viewModel.cargar()
    }
    ViajandoDialogo(
        titulo = "Agregar a un itinerario",
        icono = Icons.Outlined.Map,
        onCerrar = onCerrar,
        contenido = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(lugar.nombre, style = MaterialTheme.typography.titleSmall)
                if (estado.editor != null) {
                    Text("Agrégalo al itinerario que tienes abierto.")
                } else {
                    if (estado.operando) CircularProgressIndicator()
                    estado.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = viewModel::cargar) { Text("Reintentar") }
                    }
                    if (estado.itinerarios.isNotEmpty()) {
                        Text("Elige uno de tus itinerarios guardados.")
                        LazyColumn(
                            Modifier.weight(1f, fill = false).heightIn(max = 232.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(estado.itinerarios, key = { it.id }) { plan ->
                                OpcionDialogoRuta(
                                    titulo = plan.nombre,
                                    detalle = plan.fechaInicio.take(10),
                                    habilitado = !estado.operando,
                                    onClick = {
                                        viewModel.abrir(plan.id, lugar)
                                        onIrAViaje()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmar = {
            ViajandoButton(
                texto = if (estado.editor == null) "Crear itinerario" else "Agregar al abierto",
                onClick = {
                    if (estado.editor == null) viewModel.nuevo(lugar) else viewModel.agregar(lugar)
                    onIrAViaje()
                },
                enabled = !estado.operando,
                acento = ViajandoButtonAcento.TURQUESA,
                icono = Icons.Outlined.Add,
            )
        },
        cancelar = { ViajandoBotonTexto(onClick = onCerrar) { Text("Cancelar") } },
    )
}

@Composable
private fun AccionParada(
    icono: ImageVector,
    descripcion: String,
    habilitado: Boolean,
    quitar: Boolean = false,
    onClick: () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    FilledTonalIconButton(
        onClick = onClick,
        enabled = habilitado,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = if (quitar) esquema.secondaryContainer else esquema.tertiaryContainer,
            contentColor = if (quitar) esquema.onSecondaryContainer else esquema.onTertiaryContainer,
        ),
    ) { Icon(icono, descripcion) }
}

@Composable
private fun OpcionDialogoRuta(titulo: String, detalle: String, habilitado: Boolean, onClick: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    ListItem(
        headlineContent = { Text(titulo) },
        supportingContent = { if (detalle.isNotBlank()) Text(detalle) },
        trailingContent = {
            if (habilitado) Icon(Icons.Outlined.Add, contentDescription = null, tint = esquema.onTertiaryContainer)
        },
        colors = ListItemDefaults.colors(containerColor = if (habilitado) esquema.tertiaryContainer else esquema.surfaceVariant),
        modifier = Modifier.clip(MaterialTheme.shapes.small).clickable(enabled = habilitado, onClick = onClick),
    )
}
