package com.example.viajando.feature.ubicacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoSelector
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
internal fun SelectorUbigeo(
    estado: EstadoUbigeos,
    provinciaUbigeo: String?,
    distritoUbigeo: String?,
    onProvincia: (String?) -> Unit,
    onDistrito: (String?) -> Unit,
    onReintentar: () -> Unit,
    habilitado: Boolean = true,
    esFiltro: Boolean = false,
    acento: Color = MaterialTheme.colorScheme.tertiary,
) {
    val provincia = estado.provincias.firstOrNull { it.ubigeo == provinciaUbigeo }
    val provincias = estado.provincias.map { it.ubigeo to it.nombre }
    val distritos = provincia?.distritos.orEmpty().map { it.ubigeo to it.nombre }
    Column(verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
        ViajandoSelector(
            etiqueta = "Provincia",
            indicacion = when {
                estado.cargando -> "Cargando provincias…"
                esFiltro -> "Todas las provincias"
                else -> "Seleccionar provincia"
            },
            opciones = if (esFiltro && provincias.isNotEmpty()) listOf("" to "Todas las provincias") + provincias else provincias,
            seleccion = provincias.firstOrNull { it.first == provinciaUbigeo },
            textoOpcion = { it.second },
            onSeleccionar = { onProvincia(it.first.ifEmpty { null }) },
            icono = Icons.Outlined.Map,
            modifier = Modifier.fillMaxWidth(),
            habilitado = habilitado,
            acento = acento,
        )
        ViajandoSelector(
            etiqueta = "Distrito",
            indicacion = when {
                provincia == null -> "Primero elige una provincia"
                esFiltro -> "Todos los distritos"
                else -> "Seleccionar distrito"
            },
            opciones = if (esFiltro && distritos.isNotEmpty()) listOf("" to "Todos los distritos") + distritos else distritos,
            seleccion = distritos.firstOrNull { it.first == distritoUbigeo },
            textoOpcion = { it.second },
            onSeleccionar = { onDistrito(it.first.ifEmpty { null }) },
            icono = Icons.Outlined.Place,
            modifier = Modifier.fillMaxWidth(),
            habilitado = habilitado,
            acento = acento,
        )
        estado.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            ViajandoBotonTexto(onClick = onReintentar, enabled = habilitado) { Text("Reintentar ubicaciones") }
        }
    }
}
