package com.example.viajando.ui.screens.cuentas.negocios

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.SesionVencidaException
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponse
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.DatosSolicitudNegocio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

sealed interface EstadoSolicitudResponsable {
    object Inicial : EstadoSolicitudResponsable
    object Cargando : EstadoSolicitudResponsable
    data class Enviando(val categorias: List<CategoriaResponse>) : EstadoSolicitudResponsable
    object SesionVencida : EstadoSolicitudResponsable
    data class Lista(
        val solicitudes: List<SolicitudResponse>,
        val aviso: String? = null,
        val categorias: List<CategoriaResponse> = emptyList(),
    ) : EstadoSolicitudResponsable
    data class Error(val mensaje: String) : EstadoSolicitudResponsable
}

@HiltViewModel
class SolicitudResponsableViewModel @Inject constructor(private val repositorio: UsuarioRepository) : ViewModel() {
    private val _estado = MutableStateFlow<EstadoSolicitudResponsable>(EstadoSolicitudResponsable.Inicial)
    val estado = _estado.asStateFlow()

    fun cargar() {
        if (_estado.value == EstadoSolicitudResponsable.Cargando || _estado.value is EstadoSolicitudResponsable.Enviando) return
        _estado.value = EstadoSolicitudResponsable.Cargando
        viewModelScope.launch {
            _estado.value = try {
                val solicitudes = repositorio.listarMisSolicitudes()
                val categorias = if (solicitudes.any { it.estado == "PENDIENTE" }) emptyList()
                else repositorio.listarCategorias("OFERTAS")
                EstadoSolicitudResponsable.Lista(solicitudes, categorias = categorias)
            } catch (_: SesionVencidaException) {
                EstadoSolicitudResponsable.SesionVencida
            } catch (e: IOException) {
                EstadoSolicitudResponsable.Error(e.message ?: "No se pudo consultar tu solicitud.")
            }
        }
    }

    internal fun solicitar(datos: DatosSolicitudNegocio) {
        val actual = _estado.value as? EstadoSolicitudResponsable.Lista ?: return
        if (actual.solicitudes.any { it.estado == "PENDIENTE" }) {
            _estado.value = actual.copy(aviso = "Ya tienes una solicitud pendiente.")
            return
        }
        _estado.value = EstadoSolicitudResponsable.Enviando(actual.categorias)
        viewModelScope.launch {
            try {
                val creada = repositorio.solicitarRolResponsable(datos)
                _estado.value = EstadoSolicitudResponsable.Lista(
                    listOf(SolicitudResponse(creada.id, datos.nombre, creada.estado, creado = null)) + actual.solicitudes,
                    "Solicitud enviada al administrador.",
                )
            } catch (_: SesionVencidaException) {
                _estado.value = EstadoSolicitudResponsable.SesionVencida
            } catch (e: IOException) {
                _estado.value = actual.copy(aviso = e.message ?: "No se pudo enviar la solicitud.")
            }
        }
    }
}
