package com.example.viajando.ui.screens.cuentas.guardados

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.SesionVencidaException
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.explorar.model.Lugar
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoFavoritos(
    val lugares: List<Lugar> = emptyList(),
    val cargando: Boolean = true,
    val guardandoId: Long? = null,
    val error: String? = null,
    val errorAlGuardar: String? = null,
    val sesionVencida: Boolean = false,
    val pendientes: Int = 0,
)

@HiltViewModel
class FavoritosViewModel @Inject constructor(private val repositorio: UsuarioRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoFavoritos())
    val estado = _estado.asStateFlow()
    private var consulta: Job? = null

    fun cargar() {
        if (consulta?.isActive == true || _estado.value.guardandoId != null) return
        _estado.update { it.copy(cargando = true, error = null, errorAlGuardar = null, sesionVencida = false) }
        consulta = viewModelScope.launch {
            try {
                val favoritos = repositorio.listarFavoritos()
                _estado.value = EstadoFavoritos(lugares = favoritos.lugares, cargando = false, pendientes = favoritos.pendientes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        cargando = false,
                        error = (e as? IOException)?.message ?: "No se pudieron cargar tus favoritos.",
                        sesionVencida = e is SesionVencidaException,
                    )
                }
            }
        }
    }

    fun alternar(lugar: Lugar) {
        val actual = _estado.value
        if (actual.cargando || actual.guardandoId != null || actual.error != null) return
        val guardar = actual.lugares.none { it.id == lugar.id }
        _estado.value = actual.copy(guardandoId = lugar.id, errorAlGuardar = null)
        viewModelScope.launch {
            try {
                val favoritos = repositorio.cambiarFavorito(lugar, guardar)
                _estado.value = EstadoFavoritos(lugares = favoritos.lugares, cargando = false, pendientes = favoritos.pendientes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.value = actual.copy(
                    errorAlGuardar = (e as? IOException)?.message ?: "No se pudo actualizar el favorito.",
                    sesionVencida = e is SesionVencidaException,
                )
            }
        }
    }
}
