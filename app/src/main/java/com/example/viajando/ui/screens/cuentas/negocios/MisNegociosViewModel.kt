package com.example.viajando.ui.screens.cuentas.negocios

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.BorradorNegocioResponse
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioRequest
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioResponse
import com.example.viajando.feature.cuentas.model.CoordenadasNegocio
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode
import com.example.viajando.ui.screens.cuentas.formularios.codificarFotoFicha
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

sealed interface EstadoMisNegocios {
    object Cargando : EstadoMisNegocios
    object SinPermiso : EstadoMisNegocios
    data class Lista(
        val negocios: List<NegocioResponse>,
        val categorias: List<CategoriaResponse>,
        val borrador: BorradorNegocioResponse? = null,
    ) : EstadoMisNegocios
    data class Error(val mensaje: String) : EstadoMisNegocios
    data class Formulario(
        val negocio: NegocioResponse?,
        val categorias: List<CategoriaResponse>,
        val guardando: Boolean = false,
        val error: String? = null,
        val vistaPrevia: NegocioRequest? = null,
        val fotoLocal: String? = null,
        val negociosAnteriores: List<NegocioResponse> = emptyList(),
        val borrador: BorradorNegocioResponse? = null,
        val completarBorrador: Boolean = false,
    ) : EstadoMisNegocios
}

@HiltViewModel
class MisNegociosViewModel @Inject constructor(private val repositorio: UsuarioRepository) : ViewModel() {
    private val _estado = MutableStateFlow<EstadoMisNegocios>(EstadoMisNegocios.Cargando)
    val estado = _estado.asStateFlow()

    private var cargaLista: Job? = null

    init { cargarLista() }

    fun cargarLista() {
        if (cargaLista?.isActive == true) return
        _estado.value = EstadoMisNegocios.Cargando
        cargaLista = viewModelScope.launch {
            try {
                val categorias = repositorio.listarCategorias("OFERTAS")
                val negocios = repositorio.listarMisNegocios()
                val borrador = repositorio.obtenerBorradorNegocio()
                _estado.value = EstadoMisNegocios.Lista(negocios, categorias, borrador)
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
        _estado.value = EstadoMisNegocios.Formulario(
            null, lista.categorias, negociosAnteriores = lista.negocios, borrador = lista.borrador,
        )
    }

    fun completarBorrador() {
        val lista = _estado.value as? EstadoMisNegocios.Lista ?: return
        val borrador = lista.borrador ?: return
        _estado.value = EstadoMisNegocios.Formulario(
            null, lista.categorias, negociosAnteriores = lista.negocios,
            borrador = borrador, completarBorrador = true,
        )
    }

    fun editar(id: Long) {
        val lista = _estado.value as? EstadoMisNegocios.Lista ?: return
        val negocio = lista.negocios.firstOrNull { it.id == id } ?: return
        _estado.value = EstadoMisNegocios.Formulario(
            negocio, lista.categorias, negociosAnteriores = lista.negocios, borrador = lista.borrador,
        )
    }

    fun cancelar() {
        val form = _estado.value as? EstadoMisNegocios.Formulario ?: return
        if (!form.guardando) {
            _estado.value = EstadoMisNegocios.Lista(form.negociosAnteriores, form.categorias, form.borrador)
        }
    }

    fun prepararVistaPrevia(borrador: DatosFormularioNegocio) = with(borrador) {
        val form = _estado.value as? EstadoMisNegocios.Formulario ?: return@with
        if (form.guardando) return@with

        val coordenadas = CoordenadasNegocio.desdeTexto(latitud, longitud)
        val precioLimpio = precio.trim().replace(',', '.')
        val enlaceFoto = foto.enlace.trim()
        val enlace = enlaceFoto.toHttpUrlOrNull()
        val categoria = form.categorias.firstOrNull { it.id == categoriaId && it.admiteOferta(subtipo) }
        val categoriaEscrita = categoriaPersonalizada.trim()
        val centimos = if (precioLimpio.isEmpty()) null else runCatching {
            BigDecimal(precioLimpio).setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2).longValueExact()
        }.getOrNull()
        val error = when {
            nombre.isBlank() -> "Escribe el nombre del negocio."
            nombre.trim().length > 140 -> "El nombre no puede superar 140 caracteres."
            subtipo !in listOf("BIEN", "SERVICIO") -> "Elige si ofreces un producto o un servicio."
            categoria == null -> "Selecciona una categoría de bienes y servicios."
            categoria.permitePersonalizada == 1 && categoriaEscrita.length !in 1..80 ->
                "Describe lo que ofreces en hasta 80 caracteres."
            descripcion.isBlank() -> "Escribe una descripción."
            descripcion.trim().length > 2000 -> "La descripción no puede superar 2000 caracteres."
            direccion.isBlank() -> "Escribe la dirección."
            direccion.trim().length > 200 -> "La dirección no puede superar 200 caracteres."
            distritoUbigeo == null -> "Selecciona la provincia y el distrito."
            zona.trim().length > 100 -> "La zona no puede superar 100 caracteres."
            coordenadas == null -> "Confirma el pin en el mapa o escribe coordenadas válidas en Ubicación avanzada."
            precioLimpio.isNotEmpty() && centimos == null -> "El precio debe tener máximo dos decimales."
            centimos != null && centimos < 0 -> "El precio no puede ser negativo."
            centimos != null && centimos > Int.MAX_VALUE -> "El precio ingresado es demasiado alto."
            centimos != null && unidadPrecio !in unidadesDeOferta(subtipo) &&
                !(form.negocio?.subtipo == subtipo && form.negocio.unidadPrecio == unidadPrecio) ->
                "Selecciona la unidad del precio."
            subtipo == "SERVICIO" && horario.isBlank() -> "Escribe el horario de atención."
            horario.trim().length > 200 -> "El horario no puede superar 200 caracteres."
            contacto.isBlank() -> "Escribe un dato de contacto."
            contacto.trim().length > 150 -> "El contacto no puede superar 150 caracteres."
            enlaceFoto.isNotEmpty() && (enlaceFoto.length > 800 || enlace == null || !enlace.isHttps ||
                enlace.username.isNotEmpty() || enlace.password.isNotEmpty()) ->
                "Ingresa un enlace HTTPS público para la foto (máximo 800 caracteres)."
            else -> null
        }
        if (error != null) {
            _estado.value = form.copy(error = error)
            return@with
        }

        val solicitud = NegocioRequest(
            nombre = nombre.trim(), categoriaId = categoriaId!!,
            descripcion = descripcion.trim(), direccion = direccion.trim(), zona = zona.trim().ifEmpty { null },
            distritoUbigeo = distritoUbigeo,
            latitud = coordenadas!!.latitud, longitud = coordenadas.longitud, precioCentimos = centimos,
            unidadPrecio = if (centimos == null) null else unidadPrecio,
            horario = horario.trim().ifBlank { null }, contacto = contacto.trim(),
            fotoUrl = enlaceFoto.ifBlank { null },
            quitarFotoAdjunta = true.takeIf { foto.quitarAdjunta },
            modalidad = modalidad,
            subtipo = subtipo,
            categoriaPersonalizada = categoriaEscrita.takeIf { categoria?.permitePersonalizada == 1 },
            solicitudId = form.borrador?.solicitudId.takeIf { form.completarBorrador },
        )
        _estado.value = form.copy(vistaPrevia = solicitud, fotoLocal = foto.archivo, error = null)
    }

    fun volverAEditar() {
        val form = _estado.value as? EstadoMisNegocios.Formulario ?: return
        if (!form.guardando) _estado.value = form.copy(vistaPrevia = null, error = null)
    }

    fun confirmarEnvio() {
        val form = _estado.value as? EstadoMisNegocios.Formulario ?: return
        val solicitud = form.vistaPrevia ?: return
        if (form.guardando) return

        _estado.value = form.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                val guardado = repositorio.guardarNegocio(
                    form.negocio?.id, solicitud.copy(fotoAdjunta = codificarFotoFicha(form.fotoLocal)),
                )
                val negocios = (form.negociosAnteriores.filterNot { it.id == guardado.id } + guardado)
                    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.nombre })
                _estado.value = EstadoMisNegocios.Lista(
                    negocios, form.categorias, form.borrador.takeUnless { form.completarBorrador },
                )
            } catch (e: IOException) {
                val actual = _estado.value as? EstadoMisNegocios.Formulario ?: return@launch
                _estado.value = actual.copy(guardando = false, error = e.message ?: "No se pudo guardar el negocio.")
            }
        }
    }
}
