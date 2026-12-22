package com.example.viajando.ui.screens.explorar.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.data.remote.ConexionApi
import com.example.viajando.feature.cuentas.data.SesionVencidaException
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.explorar.data.CatalogoRepository
import com.example.viajando.feature.explorar.data.remote.dto.GuardarResenaRequest
import com.example.viajando.feature.explorar.data.remote.dto.ResenaPropiaDto
import com.example.viajando.feature.explorar.data.remote.dto.ResenaPublicaDto
import com.example.viajando.feature.explorar.model.Lugar
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val RESENAS_POR_PAGINA = 10

data class DetalleUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val lugar: Lugar? = null,
    val resenas: List<ResenaPublicaDto> = emptyList(),
    val cargandoResenas: Boolean = true,
    val masResenas: Boolean = false,
    val errorResenas: String? = null,
    val guardandoResena: Boolean = false,
    val errorAlPublicar: String? = null,
    val avisoResena: String? = null,
    val resenaPropia: ResenaPropiaDto? = null,
    val sesionVencida: Boolean = false,
)

@HiltViewModel
class DetalleLugarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorio: CatalogoRepository,
    private val usuarios: UsuarioRepository,
    conexion: ConexionApi,
) : ViewModel() {
    private val lugarId: Long = savedStateHandle.get<Long>("lugarId") ?: -1L

    private val _estado = MutableStateFlow(DetalleUiState())
    val estado = _estado.asStateFlow()
    private var consulta: Job? = null
    private var consultaResenas: Job? = null
    private var publicacion: Job? = null
    private var usuarioId: Long? = null
    private var siguienteOffset = 0

    init {
        cargar()
        viewModelScope.launch {
            conexion.sinConexion.dropWhile { !it }.filter { !it }.collect { cargar() }
        }
    }

    fun vincularUsuario(id: Long?) {
        if (usuarioId == id) return
        publicacion?.cancel()
        usuarioId = id
        _estado.update {
            it.copy(
                guardandoResena = false, resenaPropia = null, errorAlPublicar = null,
                avisoResena = null, sesionVencida = false,
            )
        }
    }

    fun cargar() {
        if (lugarId < 0) {
            _estado.value = DetalleUiState(cargando = false, error = "No se encontró el lugar.")
            return
        }
        if (consulta?.isActive == true) return
        _estado.update { it.copy(cargando = true, error = null) }
        consulta = viewModelScope.launch {
            repositorio.obtenerLugar(lugarId)
                .onSuccess { lugar ->
                    _estado.update { it.copy(cargando = false, lugar = lugar) }
                    cargarResenas()
                }
                .onFailure { e ->
                    _estado.update {
                        it.copy(cargando = false, error = e.message ?: "No se pudo cargar el lugar.")
                    }
                }
        }
    }

    fun cargarResenas(desdeInicio: Boolean = true) {
        if (_estado.value.lugar == null || consultaResenas?.isActive == true) return
        val offset = if (desdeInicio) 0 else siguienteOffset
        _estado.update { it.copy(cargandoResenas = true, errorResenas = null) }
        consultaResenas = viewModelScope.launch {
            try {
                val resultados = usuarios.listarResenas(lugarId, RESENAS_POR_PAGINA + 1, offset)
                val pagina = resultados.take(RESENAS_POR_PAGINA)
                siguienteOffset = offset + pagina.size
                _estado.update {
                    val resenas = if (desdeInicio) pagina else (it.resenas + pagina).distinctBy { resena -> resena.id }
                    it.copy(
                        cargandoResenas = false,
                        resenas = resenas,
                        masResenas = resultados.size > RESENAS_POR_PAGINA,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update {
                    it.copy(cargandoResenas = false, errorResenas = (e as? IOException)?.message ?: "No se pudieron cargar las reseñas.")
                }
            }
        }
    }

    fun publicarResena(puntuacion: Int, comentario: String) {
        if (usuarioId == null || _estado.value.guardandoResena || puntuacion !in 1..5 || comentario.trim().length !in 1..1000) return
        _estado.update { it.copy(guardandoResena = true, errorAlPublicar = null, avisoResena = null) }
        publicacion = viewModelScope.launch {
            try {
                val resena = usuarios.guardarResena(lugarId, GuardarResenaRequest(puntuacion, comentario.trim()))
                consultaResenas?.cancel()
                consultaResenas = null
                siguienteOffset = 0
                _estado.update {
                    it.copy(
                        resenaPropia = resena,
                        resenas = emptyList(),
                        masResenas = false,
                        avisoResena = if (resena.visible > 0) "Reseña guardada." else "Tu reseña se guardó y su visibilidad está en revisión.",
                    )
                }
                repositorio.invalidarCatalogo()
                cargarResenas()
                repositorio.obtenerLugar(lugarId, actualizar = true)
                    .onSuccess { lugar -> _estado.update { it.copy(lugar = lugar) } }
                    .onFailure {
                        _estado.update { estado ->
                            estado.copy(avisoResena = "${estado.avisoResena} La puntuación se actualizará al volver a abrir la ficha.")
                        }
                    }
                _estado.update { it.copy(guardandoResena = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        guardandoResena = false,
                        sesionVencida = e is SesionVencidaException,
                        errorAlPublicar = (e as? IOException)?.message ?: "No se pudo guardar la reseña.",
                    )
                }
            }
        }
    }
}
