package com.example.viajando.feature.explorar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.explorar.data.CatalogoRepository
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

data class ExplorarUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val lugares: List<Lugar> = emptyList(),
    val busqueda: String = "",
    val tipo: TipoLugar? = null,
    val categoria: String? = null,
) {
    /** Categorías que realmente existen en el catálogo cargado. */
    val categorias: List<String>
        get() = lugares.filter { tipo == null || it.tipo == tipo }
            .map { it.categoria }.filter { it.isNotBlank() }.distinct().sorted()

    /** Lugares que cumplen la búsqueda y los filtros activos. */
    val visibles: List<Lugar>
        get() {
            val texto = busqueda.normalizar()
            return lugares.filter { lugar ->
                (tipo == null || lugar.tipo == tipo) &&
                        (categoria == null || lugar.categoria == categoria) &&
                        (texto.isBlank() ||
                                lugar.nombre.normalizar().contains(texto) ||
                                lugar.categoria.normalizar().contains(texto) ||
                                lugar.zona.normalizar().contains(texto))
            }
        }
}

/** Minúsculas y sin tildes, para que "cultura" encuentre "Cultura" y "paséo" encuentre "paseo". */
private fun String.normalizar(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

@HiltViewModel
class ExplorarViewModel @Inject constructor(
    private val repositorio: CatalogoRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(ExplorarUiState())
    val estado = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.revision.collectLatest {
                _estado.update { it.copy(cargando = true, error = null) }
                repositorio.listarLugares()
                    .onSuccess { lugares ->
                        _estado.update {
                            it.copy(
                                cargando = false,
                                lugares = lugares,
                                categoria = it.categoria?.takeIf { categoria ->
                                    lugares.any { lugar -> lugar.categoria == categoria }
                                },
                            )
                        }
                    }
                    .onFailure { e ->
                        _estado.update {
                            it.copy(cargando = false, error = e.message ?: "No se pudo cargar el catálogo.")
                        }
                    }
            }
        }
    }

    fun cargar() = repositorio.invalidarCatalogo()

    fun onBusqueda(texto: String) = _estado.update { it.copy(busqueda = texto) }

    fun onTipo(tipo: TipoLugar?) = _estado.update {
        if (it.tipo == tipo) it else it.copy(tipo = tipo, categoria = null)
    }

    fun onCategoria(categoria: String?) = _estado.update { it.copy(categoria = categoria) }
}
