package com.example.viajando.ui.screens.cuentas.propuestas

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.PropuestaLugarRequest
import com.example.viajando.feature.cuentas.data.remote.dto.PropuestaLugarResponse
import com.example.viajando.feature.cuentas.model.CoordenadasNegocio
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import com.example.viajando.ui.screens.cuentas.formularios.DatosGuiaAtractivo
import com.example.viajando.ui.screens.cuentas.formularios.codificarFotoFicha

enum class SubtipoPropuesta(val etiqueta: String, val admiteFechas: Boolean = false) {
    ATRACTIVO_TURISTICO("Atractivo turístico"),
    FESTIVIDAD("Fiestas y eventos", admiteFechas = true);

    companion object {
        fun deApi(valor: String): SubtipoPropuesta =
            if (valor == "EVENTO_CULTURAL") FESTIVIDAD
            else entries.firstOrNull { it.name == valor } ?: ATRACTIVO_TURISTICO
    }
}

data class FormularioPropuestaLugar(
    val original: PropuestaLugarResponse? = null,
    val nombre: String = original?.nombre.orEmpty(),
    val categoriaId: Long? = original?.categoriaId,
    val subtipo: SubtipoPropuesta = SubtipoPropuesta.deApi(original?.subtipo.orEmpty()),
    val descripcion: String = original?.descripcion.orEmpty(),
    val direccion: String = original?.direccion.orEmpty(),
    val zona: String = original?.zona?.takeUnless { it.equals(original.distrito, ignoreCase = true) }.orEmpty(),
    val provinciaUbigeo: String? = original?.provinciaUbigeo,
    val distritoUbigeo: String? = original?.distritoUbigeo,
    val latitud: String = original?.latitud?.toString().orEmpty(),
    val longitud: String = original?.longitud?.toString().orEmpty(),
    val fechaInicio: String = original?.fechaInicio.orEmpty(),
    val fechaFin: String = original?.fechaFin.orEmpty(),
    val horario: String = original?.horario.orEmpty(),
    val contacto: String = original?.contacto.orEmpty(),
    val fotoUrl: String = original?.fotoUrl.orEmpty(),
    val fotoLocal: String? = null,
    val quitarFotoAdjunta: Boolean = false,
    val mostrarCredito: Boolean = original?.mostrarCredito == 1,
    val guia: DatosGuiaAtractivo = DatosGuiaAtractivo.desde(original?.guia),
    val enviando: Boolean = false,
    val error: String? = null,
)

data class EstadoPropuestasLugar(
    val propuestas: List<PropuestaLugarResponse> = emptyList(),
    val categorias: List<CategoriaResponse> = emptyList(),
    val cargando: Boolean = false,
    val errorLista: String? = null,
    val aviso: String? = null,
    val formulario: FormularioPropuestaLugar? = null,
)

@HiltViewModel
class PropuestasLugarViewModel @Inject constructor(
    private val repositorio: UsuarioRepository,
    estadoGuardado: SavedStateHandle,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoPropuestasLugar())
    val estado = _estado.asStateFlow()
    private var abrirAlCargar = estadoGuardado.get<Boolean>("nueva") == true

    init { actualizar() }

    fun actualizar() {
        val actual = _estado.value
        if (actual.cargando || actual.formulario != null) return
        _estado.value = actual.copy(cargando = true, errorLista = null)
        viewModelScope.launch {
            try {
                val propuestas = repositorio.listarMisPropuestas()
                val categorias = repositorio.listarCategorias("LUGARES")
                val formulario = if (abrirAlCargar && categorias.isNotEmpty()) FormularioPropuestaLugar() else null
                abrirAlCargar = false
                _estado.update { it.copy(propuestas = propuestas, categorias = categorias, formulario = formulario) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val mensaje = (e as? IOException)?.message ?: "No se pudieron cargar tus propuestas."
                _estado.update { it.copy(errorLista = mensaje) }
            } finally {
                _estado.update { it.copy(cargando = false) }
            }
        }
    }

    fun nueva() {
        _estado.update {
            if (it.cargando || it.formulario != null || it.categorias.isEmpty()) it
            else it.copy(formulario = FormularioPropuestaLugar(), aviso = null)
        }
    }

    fun editar(id: Long) {
        val actual = _estado.value
        if (actual.cargando || actual.formulario != null || actual.categorias.isEmpty()) return
        val propuesta = actual.propuestas.firstOrNull { it.id == id } ?: return
        if (!propuesta.puedeEditar()) return
        _estado.value = actual.copy(cargando = true, errorLista = null, aviso = null)
        viewModelScope.launch {
            try {
                val detalle = repositorio.obtenerMiPropuesta(id)
                _estado.update {
                    it.copy(
                        propuestas = it.propuestas.map { fila -> if (fila.id == id) detalle else fila },
                        formulario = if (detalle.puedeEditar()) FormularioPropuestaLugar(original = detalle) else null,
                        errorLista = if (detalle.puedeEditar()) null else "La propuesta ya fue publicada.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val mensaje = (e as? IOException)?.message ?: "No se pudo abrir la propuesta."
                _estado.update { it.copy(errorLista = mensaje) }
            } finally {
                _estado.update { it.copy(cargando = false) }
            }
        }
    }

    private fun PropuestaLugarResponse.puedeEditar() = estado == "PENDIENTE" || estado == "RECHAZADO"

    fun volverAPropuestas() {
        _estado.update {
            if (it.formulario?.enviando == true) it else it.copy(formulario = null)
        }
    }

    fun cambiarFormulario(cambio: (FormularioPropuestaLugar) -> FormularioPropuestaLugar) {
        _estado.update { actual ->
            val formulario = actual.formulario ?: return@update actual
            if (formulario.enviando) actual else actual.copy(formulario = cambio(formulario).copy(error = null))
        }
    }

    fun enviar() {
        val actual = _estado.value
        val formulario = actual.formulario ?: return
        if (formulario.enviando) return
        val solicitud = try {
            formulario.solicitud(actual.categorias)
        } catch (e: IllegalArgumentException) {
            _estado.value = actual.copy(formulario = formulario.copy(error = e.message))
            return
        }
        _estado.value = actual.copy(formulario = formulario.copy(enviando = true, error = null))
        viewModelScope.launch {
            try {
                val guardada = repositorio.guardarPropuesta(
                    formulario.original?.id,
                    solicitud.copy(fotoAdjunta = codificarFotoFicha(formulario.fotoLocal)),
                )
                _estado.update { estado ->
                    estado.copy(
                        propuestas = (estado.propuestas.filterNot { it.id == guardada.id } + guardada)
                            .sortedByDescending { it.id },
                        aviso = "Tu propuesta se envió a revisión.",
                        formulario = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val mensaje = (e as? IOException)?.message ?: "No se pudo enviar la propuesta."
                _estado.update {
                    it.copy(formulario = formulario.copy(error = mensaje))
                }
            }
        }
    }
}

internal fun FormularioPropuestaLugar.solicitud(categorias: List<CategoriaResponse>): PropuestaLugarRequest {
    val nombreLimpio = nombre.trim()
    val descripcionLimpia = descripcion.trim()
    val direccionLimpia = direccion.trim()
    val zonaLimpia = zona.trim()
    val horarioLimpio = horario.trim().ifEmpty { null }
    val contactoLimpio = contacto.trim().ifEmpty { null }
    require(nombreLimpio.length in 1..140) { "Escribe un nombre de hasta 140 caracteres." }
    val categoria = requireNotNull(categorias.firstOrNull { it.id == categoriaId }) { "Selecciona una categoría." }
    require(descripcionLimpia.length in 1..2000) { "Escribe una descripción de hasta 2000 caracteres." }
    require(direccionLimpia.length in 1..200) { "Escribe una dirección de hasta 200 caracteres." }
    val distrito = requireNotNull(distritoUbigeo?.takeIf { provinciaUbigeo != null && it.startsWith(provinciaUbigeo) }) {
        "Selecciona la provincia y el distrito."
    }
    require(zonaLimpia.length <= 100) { "La referencia admite hasta 100 caracteres." }
    val coordenadas = requireNotNull(CoordenadasNegocio.desdeTexto(latitud, longitud)) {
        "Confirma el pin o introduce coordenadas válidas en Ubicación avanzada."
    }
    val inicio = if (subtipo.admiteFechas) leerFecha(fechaInicio, "inicial") else null
    val fin = if (subtipo.admiteFechas) leerFecha(fechaFin, "final") else null
    require(fin == null || (inicio != null && !fin.isBefore(inicio))) {
        "Indica una fecha inicial y verifica que la fecha final sea igual o posterior."
    }
    require((horarioLimpio?.length ?: 0) <= 200) { "El horario admite hasta 200 caracteres." }
    require((contactoLimpio?.length ?: 0) <= 150) { "El contacto admite hasta 150 caracteres." }
    val foto = fotoUrl.trim().ifEmpty { null }
    if (foto != null) {
        val enlace = foto.toHttpUrlOrNull()
        require(foto.length <= 800 && enlace?.isHttps == true && enlace.username.isEmpty() && enlace.password.isEmpty()) {
            "Ingresa un enlace HTTPS público para la foto."
        }
    }
    return PropuestaLugarRequest(
        nombre = nombreLimpio, categoriaId = categoria.id, descripcion = descripcionLimpia,
        direccion = direccionLimpia, zona = zonaLimpia.ifEmpty { null }, latitud = coordenadas.latitud,
        distritoUbigeo = distrito,
        longitud = coordenadas.longitud, subtipo = subtipo.name, fechaInicio = inicio?.toString(),
        fechaFin = fin?.toString(), mostrarCredito = mostrarCredito,
        horario = horarioLimpio, contacto = contactoLimpio, fotoUrl = foto,
        quitarFotoAdjunta = true.takeIf { quitarFotoAdjunta },
        precioCentimos = original?.precioCentimos, unidadPrecio = original?.unidadPrecio,
        guia = guia.solicitud(conservarVacia = original?.guia != null),
    )
}

private fun leerFecha(texto: String, etiqueta: String): LocalDate? {
    val valor = texto.trim().ifEmpty { return null }
    val fecha = runCatching { LocalDate.parse(valor) }.getOrNull()
    require(fecha != null && fecha.year in 1000..9999 && fecha.toString() == valor) {
        "Escribe la fecha $etiqueta con el formato AAAA-MM-DD."
    }
    return fecha
}
