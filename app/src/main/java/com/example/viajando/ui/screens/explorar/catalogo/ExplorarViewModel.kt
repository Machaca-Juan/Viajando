package com.example.viajando.ui.screens.explorar.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.explorar.data.CatalogoRepository
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject
import com.example.viajando.ui.screens.explorar.filtros.FiltrosAvanzados

data class ExplorarUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val lugares: List<Lugar> = emptyList(),
    val recomendados: List<Lugar> = emptyList(),
    val busqueda: String = "",
    val tipo: TipoLugar? = null,
    val categoria: String? = null,
    val avanzados: FiltrosAvanzados = FiltrosAvanzados(),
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
                                lugar.zona.normalizar().contains(texto) ||
                                lugar.distrito.orEmpty().normalizar().contains(texto) ||
                                lugar.provincia.orEmpty().normalizar().contains(texto))
            }
        }
}

/** Minúsculas y sin tildes, para que "cultura" encuentre "Cultura" y "paséo" encuentre "paseo". */
private fun String.normalizar(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

private val ordenPortada = listOf(
    "Islas flotantes de los Uros",
    "Complejo arqueológico de Sillustani",
    "Isla Taquile",
    "Catedral de Puno",
    "Festividad de la Virgen de la Candelaria",
).map { it.normalizar() }

internal fun elegirPortadas(lugares: List<Lugar>): List<Lugar> =
    lugares.filter { it.tipo == TipoLugar.ATRACTIVO && !it.fotoUrl.isNullOrBlank() }
        .distinctBy { it.id }
        .sortedWith(compareBy { ordenPortada.indexOf(it.nombre.normalizar()).takeIf { puesto -> puesto >= 0 } ?: ordenPortada.size })
        .take(5)

@HiltViewModel
class ExplorarViewModel @Inject constructor(
    private val repositorio: CatalogoRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(ExplorarUiState())
    val estado = _estado.asStateFlow()
    private val consulta = MutableStateFlow<Map<String, String>>(emptyMap())

    init {
        viewModelScope.launch {
            combine(repositorio.revision, consulta) { _, parametros -> parametros }.collectLatest { parametros ->
                _estado.update { it.copy(cargando = true, error = null) }
                val resultado = if (parametros.isEmpty()) repositorio.listarLugares() else repositorio.buscarLugares(parametros)
                resultado
                    .onSuccess { lugares ->
                        _estado.update {
                            it.copy(
                                cargando = false,
                                lugares = lugares,
                                recomendados = if (parametros.isEmpty()) elegirPortadas(lugares) else it.recomendados,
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

    fun onTipo(tipo: TipoLugar?) {
        val actual = _estado.value
        if (actual.tipo != tipo) aplicarFiltros(tipo, actual.avanzados.comunes())
    }

    fun aplicarFiltros(tipo: TipoLugar?, filtros: FiltrosAvanzados) {
        val parametros = filtros.parametros(tipo)
        val actualizando = consulta.value != parametros
        _estado.update {
            it.copy(
                tipo = tipo,
                categoria = it.categoria.takeIf { _ -> it.tipo == tipo },
                avanzados = filtros,
                cargando = it.cargando || actualizando,
                error = it.error.takeUnless { actualizando },
            )
        }
        consulta.value = parametros
    }

    fun limpiarAvanzados() = aplicarFiltros(_estado.value.tipo, FiltrosAvanzados())

    fun onCategoria(categoria: String?) = _estado.update { it.copy(categoria = categoria) }
}
