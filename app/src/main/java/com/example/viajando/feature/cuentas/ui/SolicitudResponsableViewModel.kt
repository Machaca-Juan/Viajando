package com.example.viajando.feature.cuentas.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface EstadoSolicitudResponsable {
    object Inicial : EstadoSolicitudResponsable
    object Cargando : EstadoSolicitudResponsable
    object Enviando : EstadoSolicitudResponsable
    data class Lista(val solicitudes: List<SolicitudResponse>, val aviso: String? = null) : EstadoSolicitudResponsable
    data class Error(val mensaje: String) : EstadoSolicitudResponsable
}

@HiltViewModel
class SolicitudResponsableViewModel @Inject constructor(private val repositorio: UsuarioRepository) : ViewModel() {
    private val _estado = MutableStateFlow<EstadoSolicitudResponsable>(EstadoSolicitudResponsable.Inicial)
    val estado = _estado.asStateFlow()

    fun cargar() {
        if (_estado.value == EstadoSolicitudResponsable.Cargando || _estado.value == EstadoSolicitudResponsable.Enviando) return
        _estado.value = EstadoSolicitudResponsable.Cargando
        viewModelScope.launch {
            _estado.value = try {
                EstadoSolicitudResponsable.Lista(repositorio.listarMisSolicitudes())
            } catch (e: IOException) {
                EstadoSolicitudResponsable.Error(e.message ?: "No se pudo consultar tu solicitud.")
            }
        }
    }

    fun solicitar(motivo: String) {
        val actual = _estado.value as? EstadoSolicitudResponsable.Lista ?: return
        if (actual.solicitudes.any { it.estado == "PENDIENTE" }) {
            _estado.value = actual.copy(aviso = "Ya tienes una solicitud pendiente.")
            return
        }
        val texto = motivo.trim()
        if (texto.length !in 5..600) {
            _estado.value = actual.copy(aviso = "Explica tu solicitud en al menos 5 caracteres.")
            return
        }
        _estado.value = EstadoSolicitudResponsable.Enviando
        viewModelScope.launch {
            try {
                val creada = repositorio.solicitarRolResponsable(texto)
                _estado.value = EstadoSolicitudResponsable.Lista(
                    listOf(SolicitudResponse(creada.id, texto, creada.estado, creado = null)) + actual.solicitudes,
                    "Solicitud enviada al administrador.",
                )
            } catch (e: IOException) {
                _estado.value = EstadoSolicitudResponsable.Lista(
                    actual.solicitudes, e.message ?: "No se pudo enviar la solicitud."
                )
            }
        }
    }
}
