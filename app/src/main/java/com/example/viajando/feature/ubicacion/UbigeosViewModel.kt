package com.example.viajando.feature.ubicacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.explorar.data.CatalogoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoUbigeos(
    val provincias: List<ProvinciaUbigeo> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class UbigeosViewModel @Inject constructor(private val catalogo: CatalogoRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoUbigeos())
    val estado = _estado.asStateFlow()

    init { cargar() }

    fun cargar() {
        if (_estado.value.cargando) return
        _estado.value = EstadoUbigeos(cargando = true)
        viewModelScope.launch {
            _estado.value = catalogo.listarProvincias().fold(
                onSuccess = { EstadoUbigeos(provincias = it) },
                onFailure = { EstadoUbigeos(error = it.message ?: "No se pudieron cargar las ubicaciones.") },
            )
        }
    }
}
