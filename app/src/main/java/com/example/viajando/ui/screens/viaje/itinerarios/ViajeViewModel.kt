package com.example.viajando.ui.screens.viaje.itinerarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.SesionVencidaException
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.explorar.data.CatalogoRepository
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.feature.viaje.data.remote.dto.DetalleItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.GuardarItinerarioRequest
import com.example.viajando.feature.viaje.data.remote.dto.GuardarParadaRequest
import com.example.viajando.feature.viaje.data.remote.dto.ItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.TramoRutaDto
import com.example.viajando.feature.viaje.model.ParadaViaje
import com.example.viajando.feature.viaje.model.aParadaViaje
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class EditorViaje(
    val id: Long? = null,
    val nombre: String = "",
    val fechaInicio: String = LocalDate.now().toString(),
    val dias: String = "1",
    val presupuesto: String = "",
    val paradas: List<ParadaViaje> = emptyList(),
)

internal data class EstadoViaje(
    val itinerarios: List<ItinerarioGuardadoDto> = emptyList(),
    val listaCargada: Boolean = false,
    val editor: EditorViaje? = null,
    val operando: Boolean = false,
    val error: String? = null,
    val aviso: String? = null,
    val sesionVencida: Boolean = false,
)

@HiltViewModel
class ViajeViewModel @Inject constructor(
    private val usuarios: UsuarioRepository,
    private val catalogo: CatalogoRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoViaje())
    internal val estado = _estado.asStateFlow()
    private val _recomendados = MutableStateFlow<List<Lugar>>(emptyList())
    internal val recomendados = _recomendados.asStateFlow()
    private var usuarioId: Long? = null
    private var trabajo: Job? = null
    private var consultaRecomendados: Job? = null

    fun cargarRecomendados() {
        if (_recomendados.value.isNotEmpty() || consultaRecomendados?.isActive == true) return
        consultaRecomendados = viewModelScope.launch {
            catalogo.listarLugares().onSuccess { lugares ->
                _recomendados.value = lugares.asSequence()
                    .filter { it.tipo == TipoLugar.ATRACTIVO && !it.fotoUrl.isNullOrBlank() }
                    .distinctBy { it.id }
                    .toList().shuffled().take(3)
            }
        }
    }

    fun vincularUsuario(id: Long?) {
        if (usuarioId == id) return
        trabajo?.cancel()
        usuarioId = id
        _estado.value = EstadoViaje()
    }

    fun cargar() = operar("No se pudieron cargar tus itinerarios.") {
        val planes = usuarios.listarItinerarios()
        _estado.update { it.copy(itinerarios = planes, listaCargada = true) }
    }

    fun nuevo(lugar: Lugar? = null) {
        if (usuarioId == null || _estado.value.operando || _estado.value.editor != null) return
        _estado.update { it.copy(editor = EditorViaje(), error = null, aviso = null) }
        if (lugar != null) agregar(lugar)
    }

    fun abrir(id: Long, lugar: Lugar? = null) {
        if (_estado.value.editor != null) return
        operar("No se pudo abrir el itinerario.") {
            val plan = usuarios.obtenerItinerario(id)
            _estado.update { it.copy(editor = plan.aEditor(), aviso = null) }
            if (lugar != null) agregarParada(lugar, primerDiaDisponible(lugar.id))
        }
    }

    fun agregar(lugar: Lugar, dia: Int? = null) {
        if (_estado.value.operando) return
        agregarParada(lugar, dia ?: primerDiaDisponible(lugar.id))
    }

    private fun primerDiaDisponible(lugarId: Long): Int {
        val editor = _estado.value.editor ?: return 1
        val dias = editor.dias.toIntOrNull()?.coerceIn(1, 30) ?: 1
        return (1..dias).firstOrNull { dia ->
            editor.paradas.none { it.lugarId == lugarId && it.dia == dia }
        } ?: 1
    }

    private fun agregarParada(lugar: Lugar, dia: Int) {
        val editor = _estado.value.editor ?: return
        if (editor.paradas.size >= 90) {
            mostrarError("Un itinerario admite hasta 90 paradas.")
            return
        }
        if (editor.paradas.any { it.lugarId == lugar.id && it.dia == dia }) {
            mostrarError("Este lugar ya está en el día $dia.")
            return
        }
        val parada = ParadaViaje(lugar.id, lugar.nombre, dia, lugar.latitud, lugar.longitud)
        _estado.update {
            it.copy(
                editor = editor.copy(paradas = (editor.paradas + parada).sortedBy { it.dia }),
                error = null,
                aviso = "${lugar.nombre} se agregó al día $dia.",
            )
        }
    }

    internal fun editar(cambio: (EditorViaje) -> EditorViaje) {
        _estado.update {
            val editor = it.editor
            if (editor == null || it.operando) it
            else it.copy(editor = cambio(editor), error = null, aviso = null)
        }
    }

    fun cambiarDia(indice: Int, dia: Int) {
        val editor = _estado.value.editor ?: return
        val parada = editor.paradas.getOrNull(indice) ?: return
        if (dia == parada.dia) return
        if (editor.paradas.any { it.lugarId == parada.lugarId && it.dia == dia }) {
            mostrarError("Este lugar ya está en el día $dia.")
            return
        }
        editar { actual ->
            actual.copy(paradas = actual.paradas.toMutableList().apply {
                removeAt(indice)
                add(parada.copy(dia = dia))
            }.sortedBy { it.dia })
        }
    }

    fun mover(indice: Int, paso: Int) = editar { editor ->
        val destino = indice + paso
        val parada = editor.paradas.getOrNull(indice)
        if (parada == null || editor.paradas.getOrNull(destino)?.dia != parada.dia) editor
        else editor.copy(paradas = editor.paradas.toMutableList().apply {
            this[indice] = this[destino]
            this[destino] = parada
        })
    }

    fun quitar(indice: Int) = editar { editor ->
        editor.copy(paradas = editor.paradas.filterIndexed { posicion, _ -> posicion != indice })
    }

    fun cerrarEditor() {
        if (_estado.value.operando) return
        _estado.update { it.copy(editor = null, error = null, aviso = null) }
    }

    fun guardar() {
        val editor = _estado.value.editor ?: return
        val nombre = editor.nombre.trim()
        val fecha = editor.fechaInicio.trim()
        val dias = editor.dias.toIntOrNull()
        val presupuesto = presupuestoEnCentimos(editor.presupuesto)
        val error = when {
            nombre.isEmpty() -> "Escribe un nombre para tu itinerario."
            runCatching { LocalDate.parse(fecha) }.getOrNull()?.year !in 1000..9999 ->
                "Usa una fecha válida con el formato AAAA-MM-DD."
            dias == null || dias !in 1..30 -> "El viaje debe durar entre 1 y 30 días."
            presupuesto == null -> "Escribe un presupuesto válido, con hasta dos decimales."
            editor.paradas.isEmpty() -> "Agrega al menos una parada del catálogo."
            editor.paradas.any { it.dia > dias } -> "Reasigna las paradas que quedaron fuera de la duración del viaje."
            else -> null
        }
        if (error != null) {
            mostrarError(error)
            return
        }
        val solicitud = GuardarItinerarioRequest(
            nombre, fecha, checkNotNull(dias), checkNotNull(presupuesto),
            editor.paradas.map { GuardarParadaRequest(it.dia, it.lugarId) },
        )
        operar("No se pudo guardar el itinerario.") {
            val plan = usuarios.guardarItinerario(editor.id, solicitud)
            val resumen = ItinerarioGuardadoDto(plan.id, plan.nombre, plan.fechaInicio, plan.dias, plan.presupuestoCentimos)
            _estado.update {
                it.copy(
                    itinerarios = (it.itinerarios.filterNot { anterior -> anterior.id == plan.id } + resumen)
                        .sortedWith(compareByDescending<ItinerarioGuardadoDto> { actual -> actual.fechaInicio }.thenByDescending { actual -> actual.id }),
                    editor = null,
                    aviso = "Itinerario guardado.",
                )
            }
        }
    }

    fun eliminar(id: Long) = operar("No se pudo eliminar el itinerario.") {
        usuarios.eliminarItinerario(id)
        _estado.update {
            it.copy(itinerarios = it.itinerarios.filterNot { plan -> plan.id == id }, aviso = "Itinerario eliminado.")
        }
    }

    suspend fun buscarParadas(texto: String): Result<List<Lugar>> {
        val consulta = texto.trim()
        return if (consulta.isEmpty()) catalogo.listarLugares()
        else catalogo.buscarLugares(mapOf("q" to consulta))
    }

    internal suspend fun trazarRecorrido(tramos: List<TramoRutaDto>) = try {
        usuarios.trazarRecorrido(tramos)
    } catch (e: SesionVencidaException) {
        _estado.update { it.copy(sesionVencida = true) }
        throw e
    }

    private fun operar(error: String, accion: suspend () -> Unit) {
        if (usuarioId == null || _estado.value.operando) return
        _estado.update { it.copy(operando = true, error = null) }
        trabajo = viewModelScope.launch {
            try {
                accion()
                _estado.update { it.copy(operando = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        operando = false,
                        error = (e as? IOException)?.message ?: error,
                        sesionVencida = e is SesionVencidaException,
                    )
                }
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _estado.update { it.copy(error = mensaje, aviso = null) }
    }
}

private fun DetalleItinerarioGuardadoDto.aEditor() = EditorViaje(
    id = id,
    nombre = nombre,
    fechaInicio = fechaInicio.take(10),
    dias = dias.toString(),
    presupuesto = BigDecimal.valueOf(presupuestoCentimos, 2).toPlainString(),
    paradas = paradas.sortedWith(compareBy({ it.dia }, { it.orden })).map { it.aParadaViaje() },
)

private fun presupuestoEnCentimos(texto: String): Long? {
    val valor = texto.trim().replace(',', '.')
    if (valor.isEmpty()) return 0
    if (!valor.matches(Regex("[0-9]+(\\.[0-9]{1,2})?"))) return null
    return runCatching { BigDecimal(valor).movePointRight(2).longValueExact() }
        .getOrNull()?.takeIf { it in 0..Int.MAX_VALUE.toLong() }
}
