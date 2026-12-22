package com.example.viajando.ui.screens.explorar.mapa

import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.ui.screens.cuentas.negocios.obtenerUbicacionActual
import com.example.viajando.ui.screens.cuentas.negocios.permisosUbicacion
import com.example.viajando.ui.screens.cuentas.negocios.tienePermiso
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.ui.components.*
import com.example.viajando.ui.theme.ViajandoEspacios
import com.google.android.gms.maps.model.LatLng
import java.util.Locale
import kotlinx.coroutines.launch
import com.example.viajando.ui.screens.explorar.catalogo.ExplorarViewModel

@Composable
fun MapaScreen(
    onVolver: () -> Unit,
    onAbrirLugar: (Long) -> Unit,
    viewModel: ExplorarViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var miUbicacion by remember { mutableStateOf<LatLng?>(null) }
    var buscando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }

    fun buscarUbicacion() {
        if (buscando) return
        buscando = true
        aviso = null
        scope.launch {
            try {
                val posicion = obtenerUbicacionActual(context)
                if (posicion == null) aviso = "No se pudo obtener tu ubicación. Activa el GPS."
                else miUbicacion = LatLng(posicion.latitude, posicion.longitude)
            } catch (_: SecurityException) {
                aviso = "No hay permiso de ubicación."
            } finally {
                buscando = false
            }
        }
    }

    val solicitar = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permisos ->
        if (permisos.values.any { it }) buscarUbicacion()
        else aviso = "Sin permiso: puedes seguir usando el mapa y la lista."
    }

    // Con ubicación, se ordena del más cercano al más lejano.
    val origen = miUbicacion
    val ordenados = if (origen == null) estado.lugares
    else estado.lugares.sortedBy { distanciaMetros(origen, it) }

    Column(Modifier.fillMaxSize()) {
        ViajandoPageTitle("Mapa")
        Column(
            modifier = Modifier.fillMaxSize().padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
        ) {
            ViajandoCard {
                ViajandoBackButton(texto = "Volver a Explorar", onClick = onVolver)
                ViajandoButton(
                    texto = if (buscando) "Buscando…" else "Mi ubicación",
                    enabled = !buscando,
                    onClick = {
                        if (permisosUbicacion.any { context.tienePermiso(it) }) buscarUbicacion()
                        else solicitar.launch(permisosUbicacion)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
                estado.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    ViajandoButton(texto = "Reintentar", onClick = viewModel::cargar)
                }
            }
            ViajandoCard(modifier = Modifier.weight(1.3f), contentPadding = PaddingValues(6.dp)) {
                MapaLugares(
                    marcadores = estado.lugares.map {
                        MarcadorMapa(it.id, it.nombre, it.latitud, it.longitud)
                    },
                    onMarcadorClick = onAbrirLugar,
                    miUbicacion = miUbicacion,
                    modifier = Modifier.fillMaxSize().clip(MaterialTheme.shapes.small),
                )
            }
            ViajandoCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(ordenados, key = { it.id }) { lugar ->
                        ListItem(
                            headlineContent = { Text(lugar.nombre) },
                            supportingContent = {
                                Text(origen?.let { textoDistancia(distanciaMetros(it, lugar)) } ?: lugar.categoria)
                            },
                            trailingContent = {
                                ViajandoBotonTexto(onClick = { onAbrirLugar(lugar.id) }) { Text("Ver") }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
            }
        }
    }
}

private fun distanciaMetros(origen: LatLng, lugar: Lugar): Float {
    val resultado = FloatArray(1)
    Location.distanceBetween(
        origen.latitude, origen.longitude, lugar.latitud, lugar.longitud, resultado
    )
    return resultado[0]
}

private fun textoDistancia(metros: Float): String =
    if (metros < 1000) "Aprox. ${metros.toInt()} m en línea recta"
    else String.format(Locale.US, "Aprox. %.1f km en línea recta", metros / 1000)
