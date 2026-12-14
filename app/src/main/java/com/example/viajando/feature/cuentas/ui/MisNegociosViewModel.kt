package com.example.viajando.feature.cuentas.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioRequest
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode

sealed interface EstadoMisNegocios {
    object Cargando : EstadoMisNegocios
    object SinPermiso : EstadoMisNegocios
    data class Lista(
        val negocios: List<NegocioResponse>,
        val categorias: List<CategoriaResponse>
    ) : EstadoMisNegocios
    data class Error(val mensaje: String) : EstadoMisNegocios
    data class Formulario(
        val negocio: NegocioResponse?,
        val categorias: List<CategoriaResponse>,
        val guardando: Boolean = false,
        val error: String? = null
    ) : EstadoMisNegocios
}

@HiltViewModel
class MisNegociosViewModel @Inject constructor(private val repositorio: UsuarioRepository) : ViewModel() {
    private val _estado = MutableStateFlow<EstadoMisNegocios>(EstadoMisNegocios.Cargando)
    val estado = _estado.asStateFlow()

    init { cargarLista() }

    fun cargarLista() {
        _estado.value = EstadoMisNegocios.Cargando
        viewModelScope.launch {
            try {
                val categorias = repositorio.listarCategorias()
                val negocios = repositorio.listarMisNegocios()
                _estado.value = EstadoMisNegocios.Lista(negocios, categorias)
            } catch (e: IOException) {
                val mensaje = e.message ?: "No se pudieron cargar tus negocios."
                _estado.value = if (mensaje.contains("permiso", ignoreCase = true) ||
                    mensaje.contains("responsable", ignoreCase = true)) {
                    EstadoMisNegocios.SinPermiso
                } else EstadoMisNegocios.Error(mensaje)
            }
        }
    }

    fun nuevo() {
        val lista = _estado.value as? EstadoMisNegocios.Lista ?: return
        _estado.value = EstadoMisNegocios.Formulario(null, lista.categorias)
    }

    fun editar(id: Long) {
        val lista = _estado.value as? EstadoMisNegocios.Lista ?: return
        val negocio = lista.negocios.firstOrNull { it.id == id } ?: return
        _estado.value = EstadoMisNegocios.Formulario(negocio, lista.categorias)
    }

    fun cancelar() {
        val form = _estado.value as? EstadoMisNegocios.Formulario ?: return
        if (!form.guardando) cargarLista()
    }

    fun guardar(
        nombre: String,
        categoriaId: Long?,
        descripcion: String,
        direccion: String,
        zona: String,
        latitud: String,
        longitud: String,
        precio: String,
        unidadPrecio: String,
        horario: String,
        contacto: String,
        fotoUrl: String
    ) {
        val form = _estado.value as? EstadoMisNegocios.Formulario ?: return
        if (form.guardando) return

        val lat = latitud.trim().replace(',', '.').toDoubleOrNull()
        val lon = longitud.trim().replace(',', '.').toDoubleOrNull()
        val precioLimpio = precio.trim().replace(',', '.')
        val centimos = if (precioLimpio.isEmpty()) null else runCatching {
            BigDecimal(precioLimpio).setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2).longValueExact()
        }.getOrNull()
        val error = when {
            nombre.isBlank() -> "Escribe el nombre del negocio."
            nombre.trim().length > 140 -> "El nombre no puede superar 140 caracteres."
            categoriaId == null -> "Selecciona una categoría."
            descripcion.isBlank() -> "Escribe una descripción."
            descripcion.trim().length > 2000 -> "La descripción no puede superar 2000 caracteres."
            direccion.isBlank() -> "Escribe la dirección."
            direccion.trim().length > 200 -> "La dirección no puede superar 200 caracteres."
            zona.isBlank() -> "Escribe la zona o distrito."
            zona.trim().length > 100 -> "La zona no puede superar 100 caracteres."
            lat == null || lat !in -90.0..90.0 -> "Escribe una latitud válida entre -90 y 90."
            lon == null || lon !in -180.0..180.0 -> "Escribe una longitud válida entre -180 y 180."
            precioLimpio.isNotEmpty() && centimos == null -> "El precio debe tener máximo dos decimales."
            centimos != null && centimos < 0 -> "El precio no puede ser negativo."
            centimos != null && centimos > Int.MAX_VALUE -> "El precio ingresado es demasiado alto."
            precioLimpio.isNotEmpty() && unidadPrecio.isBlank() -> "Selecciona la unidad del precio."
            horario.isBlank() -> "Escribe el horario de atención."
            horario.trim().length > 200 -> "El horario no puede superar 200 caracteres."
            contacto.isBlank() -> "Escribe un dato de contacto."
            contacto.trim().length > 150 -> "El contacto no puede superar 150 caracteres."
            fotoUrl.isNotBlank() && (!android.util.Patterns.WEB_URL.matcher(fotoUrl.trim()).matches() || fotoUrl.trim().length > 800) ->
                "Ingresa una URL válida para la foto (máximo 800 caracteres)."
            else -> null
        }
        if (error != null) {
            _estado.value = form.copy(error = error)
            return
        }

        val solicitud = NegocioRequest(
            nombre = nombre.trim(), categoriaId = categoriaId!!,
            descripcion = descripcion.trim(), direccion = direccion.trim(), zona = zona.trim(),
            latitud = lat!!, longitud = lon!!, precioCentimos = centimos,
            unidadPrecio = if (centimos == null) null else unidadPrecio,
            horario = horario.trim(), contacto = contacto.trim(),
            fotoUrl = fotoUrl.trim().ifBlank { null }
        )
        _estado.value = form.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                repositorio.guardarNegocio(form.negocio?.id, solicitud)
                cargarLista()
            } catch (e: IOException) {
                val actual = _estado.value as? EstadoMisNegocios.Formulario ?: return@launch
                _estado.value = actual.copy(guardando = false, error = e.message ?: "No se pudo guardar el negocio.")
            }
        }
    }
}
