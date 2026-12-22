package com.example.viajando.ui.screens.cuentas.formularios

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.viajando.ui.components.ViajandoBotonConBorde
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoField
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_FOTO_BYTES = 450_000
private const val MAX_LADO = 1280

data class FotoFicha(
    val enlace: String = "",
    val archivo: String? = null,
    val quitarAdjunta: Boolean = false,
)

@Composable
internal fun FotoFichaField(
    foto: FotoFicha,
    tieneAdjunta: Boolean,
    onCambiar: (FotoFicha) -> Unit,
    onProcesando: (Boolean) -> Unit,
    habilitado: Boolean,
    acento: Color,
) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    var mostrarEnlace by rememberSaveable { mutableStateOf(foto.enlace.isNotBlank()) }
    var preparando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val seleccionar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            preparando = true
            onProcesando(true)
            error = false
            scope.launch {
                try {
                    val ruta = withContext(Dispatchers.IO) { copiarFotoFicha(contexto, uri) }
                    mostrarEnlace = false
                    onCambiar(FotoFicha(archivo = ruta))
                } catch (_: IOException) {
                    error = true
                } catch (_: RuntimeException) {
                    error = true
                } finally {
                    preparando = false
                    onProcesando(false)
                }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Foto (opcional)", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ViajandoBotonConBorde(
                onClick = { seleccionar.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                enabled = habilitado && !preparando,
                icono = Icons.Outlined.PhotoLibrary,
            ) { Text("Del teléfono") }
            ViajandoBotonTexto(
                onClick = { mostrarEnlace = !mostrarEnlace },
                enabled = habilitado && !preparando,
                icono = Icons.Outlined.Link,
            ) { Text("Usar enlace") }
        }
        if (mostrarEnlace) {
            ViajandoField(
                value = foto.enlace,
                onValueChange = { enlace ->
                    onCambiar(if (enlace.isBlank()) foto.copy(enlace = enlace) else FotoFicha(enlace = enlace))
                },
                label = "Enlace HTTPS de la foto",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                enabled = habilitado && !preparando,
                acentoBorde = acento,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        foto.archivo?.let {
            AsyncImage(
                model = File(it), contentDescription = "Foto seleccionada",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.small),
            )
        }
        val hayFotoGuardada = tieneAdjunta && !foto.quitarAdjunta && foto.archivo == null && foto.enlace.isBlank()
        if (hayFotoGuardada) Text("Foto del teléfono guardada")
        if (foto.archivo != null || foto.enlace.isNotBlank() || hayFotoGuardada) {
            ViajandoBotonTexto(
                onClick = { onCambiar(FotoFicha(quitarAdjunta = tieneAdjunta)) },
                enabled = habilitado && !preparando,
                icono = Icons.Outlined.Close,
            ) { Text("Quitar foto") }
        }
        if (preparando) Text("Preparando foto…")
        if (error) Text("No se pudo abrir la foto. Elige otra imagen.", color = MaterialTheme.colorScheme.error)
    }
}

private fun copiarFotoFicha(contexto: Context, uri: Uri): String {
    val origen = ImageDecoder.createSource(contexto.contentResolver, uri)
    val bitmap = ImageDecoder.decodeBitmap(origen) { decoder, info, _ ->
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val escala = minOf(1.0, MAX_LADO.toDouble() / maxOf(info.size.width, info.size.height))
        decoder.setTargetSize(
            (info.size.width * escala).toInt().coerceAtLeast(1),
            (info.size.height * escala).toInt().coerceAtLeast(1),
        )
    }
    val bytes = try {
        val salida = ByteArrayOutputStream()
        for (calidad in listOf(86, 72, 58, 45, 32)) {
            salida.reset()
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, salida)) throw IOException()
            if (salida.size() <= MAX_FOTO_BYTES) break
        }
        if (salida.size() > MAX_FOTO_BYTES) throw IOException()
        salida.toByteArray()
    } finally {
        bitmap.recycle()
    }
    val archivo = File.createTempFile("ficha-", ".jpg", contexto.cacheDir)
    try {
        archivo.writeBytes(bytes)
        return archivo.absolutePath
    } catch (e: IOException) {
        archivo.delete()
        throw e
    }
}

internal suspend fun codificarFotoFicha(ruta: String?): String? = withContext(Dispatchers.IO) {
    ruta?.let {
        val archivo = File(it)
        if (archivo.length() !in 1..MAX_FOTO_BYTES.toLong()) {
            throw IOException("Vuelve a seleccionar la foto del teléfono.")
        }
        try {
            Base64.encodeToString(archivo.readBytes(), Base64.NO_WRAP)
        } catch (_: IOException) {
            throw IOException("Vuelve a seleccionar la foto del teléfono.")
        }
    }
}
