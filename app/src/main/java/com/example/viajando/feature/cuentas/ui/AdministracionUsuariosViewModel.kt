package com.example.viajando.feature.cuentas.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudAdminResponse
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface EstadoAdministracionUsuarios {
    object Cargando : EstadoAdministracionUsuarios
    object SinPermiso : EstadoAdministracionUsuarios
    data class Lista(
        val usuarios: List<Usuario>,
        val solicitudes: List<SolicitudAdminResponse> = emptyList(),
        val fichasPendientes: List<NegocioResponse> = emptyList(),
        val procesandoId: Long? = null,
        val procesandoSolicitudId: Long? = null,
        val procesandoFichaId: Long? = null,
        val aviso: String? = null
    ) : EstadoAdministracionUsuarios
    data class Error(val mensaje: String) : EstadoAdministracionUsuarios
}

@HiltViewModel
class AdministracionUsuariosViewModel @Inject constructor(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoAdministracionUsuarios>(
        EstadoAdministracionUsuarios.Cargando
    )
    val estado = _estado.asStateFlow()

    init { cargar() }

    fun cargar() {
        _estado.value = EstadoAdministracionUsuarios.Cargando
        viewModelScope.launch {
            _estado.value = try {
                val usuarios = repositorio.listarUsuariosParaAdministrador()
                val solicitudes = repositorio.listarSolicitudesParaAdministrador()
                val fichas = repositorio.listarFichasPendientesParaAdministrador()
                EstadoAdministracionUsuarios.Lista(usuarios, solicitudes, fichas)
            } catch (e: IOException) {
                EstadoAdministracionUsuarios.Error(e.message ?: "No se pudo cargar la lista.")
            }
        }
    }

    fun cambiarRol(usuario: Usuario) {
        val lista = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return
        if (lista.procesandoId != null || lista.procesandoSolicitudId != null || lista.procesandoFichaId != null || usuario.rol == com.example.viajando.feature.cuentas.model.Rol.ADMINISTRADOR) return
        val nuevoRol = if (usuario.rol == com.example.viajando.feature.cuentas.model.Rol.RESPONSABLE_NEGOCIO) {
            com.example.viajando.feature.cuentas.model.Rol.USUARIO
        } else {
            com.example.viajando.feature.cuentas.model.Rol.RESPONSABLE_NEGOCIO
        }
        _estado.value = lista.copy(procesandoId = usuario.id, aviso = null)
        viewModelScope.launch {
            try {
                val rolActualizado = repositorio.cambiarRolDeUsuario(usuario.id, nuevoRol)
                val actual = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return@launch
                val actualizado = usuario.copy(rol = rolActualizado)
                _estado.value = actual.copy(
                    usuarios = actual.usuarios.map { if (it.id == actualizado.id) actualizado else it },
                    procesandoId = null,
                    aviso = "Rol actualizado para ${actualizado.nombre}."
                )
            } catch (e: IOException) {
                val actual = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return@launch
                _estado.value = actual.copy(
                    procesandoId = null,
                    aviso = e.message ?: "No se pudo actualizar el rol."
                )
            }
        }
    }

    fun resolverSolicitud(id: Long, aprobada: Boolean) {
        val lista = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return
        if (lista.procesandoId != null || lista.procesandoSolicitudId != null || lista.procesandoFichaId != null) return
        _estado.value = lista.copy(procesandoSolicitudId = id, aviso = null)
        viewModelScope.launch {
            try {
                repositorio.resolverSolicitudResponsable(id, aprobada)
                val actual = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return@launch
                val solicitudes = repositorio.listarSolicitudesParaAdministrador()
                val usuarios = repositorio.listarUsuariosParaAdministrador()
                _estado.value = actual.copy(
                    usuarios = usuarios,
                    solicitudes = solicitudes,
                    procesandoSolicitudId = null,
                    aviso = if (aprobada) "Solicitud aprobada; la cuenta ya es responsable." else "Solicitud rechazada."
                )
            } catch (e: IOException) {
                val actual = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return@launch
                _estado.value = actual.copy(
                    procesandoSolicitudId = null,
                    aviso = e.message ?: "No se pudo resolver la solicitud."
                )
            }
        }
    }

    fun resolverFicha(id: Long, publicar: Boolean) {
        val lista = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return
        if (lista.procesandoId != null || lista.procesandoSolicitudId != null || lista.procesandoFichaId != null) return
        _estado.value = lista.copy(procesandoFichaId = id, aviso = null)
        viewModelScope.launch {
            try {
                repositorio.resolverRevisionDeFicha(id, publicar)
                val fichas = repositorio.listarFichasPendientesParaAdministrador()
                val actual = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return@launch
                _estado.value = actual.copy(
                    fichasPendientes = fichas,
                    procesandoFichaId = null,
                    aviso = if (publicar) "Ficha publicada." else "Ficha rechazada."
                )
            } catch (e: IOException) {
                val actual = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return@launch
                _estado.value = actual.copy(
                    procesandoFichaId = null,
                    aviso = e.message ?: "No se pudo actualizar la ficha."
                )
            }
        }
    }
}
