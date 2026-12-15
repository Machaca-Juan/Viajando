package com.example.viajando.feature.explorar.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.explorar.data.CatalogoRepository
import com.example.viajando.feature.explorar.model.Lugar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetalleUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val lugar: Lugar? = null,
)

@HiltViewModel
class DetalleLugarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorio: CatalogoRepository,
) : ViewModel() {
    private val lugarId: Long = savedStateHandle.get<Long>("lugarId") ?: -1L

    private val _estado = MutableStateFlow(DetalleUiState())
    val estado = _estado.asStateFlow()

    init { cargar() }

    fun cargar() {
        if (lugarId < 0) {
            _estado.value = DetalleUiState(cargando = false, error = "No se encontró el lugar.")
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repositorio.obtenerLugar(lugarId)
                .onSuccess { lugar ->
                    _estado.update { it.copy(cargando = false, lugar = lugar) }
                }
                .onFailure { e ->
                    _estado.update {
                        it.copy(cargando = false, error = e.message ?: "No se pudo cargar el lugar.")
                    }
                }
        }
    }
}