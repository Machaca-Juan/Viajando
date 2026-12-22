package com.example.viajando.ui.screens.cuentas.guardados

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.SesionVencidaException
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.viaje.data.remote.dto.DetalleItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.ItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.TramoRutaDto
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoItinerariosGuardados(
    val itinerarios: List<ItinerarioGuardadoDto> = emptyList(),
    val detalle: DetalleItinerarioGuardadoDto? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val sesionVencida: Boolean = false,
)

@HiltViewModel
class ItinerariosGuardadosViewModel @Inject constructor(
    private val repositorio: UsuarioRepository,
    estadoGuardado: SavedStateHandle,
) : ViewModel() {
    private val id = estadoGuardado.get<Long>("itinerarioId")
    private val _estado = MutableStateFlow(EstadoItinerariosGuardados())
    val estado = _estado.asStateFlow()
    private var consulta: Job? = null

    internal suspend fun trazarRecorrido(tramos: List<TramoRutaDto>) = try {
        repositorio.trazarRecorrido(tramos)
    } catch (e: SesionVencidaException) {
        _estado.update { it.copy(sesionVencida = true) }
        throw e
    }

    fun cargar() {
        if (consulta?.isActive == true) return
        _estado.update { it.copy(cargando = true, error = null) }
        consulta = viewModelScope.launch {
            try {
                _estado.value = if (id == null) {
                    EstadoItinerariosGuardados(itinerarios = repositorio.listarItinerarios(), cargando = false)
                } else {
                    EstadoItinerariosGuardados(detalle = repositorio.obtenerItinerario(id), cargando = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        cargando = false,
                        error = (e as? IOException)?.message ?: "No se pudieron cargar tus itinerarios.",
                        sesionVencida = e is SesionVencidaException,
                    )
                }
            }
        }
    }
}
