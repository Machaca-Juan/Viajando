package com.example.viajando.ui.screens.cuentas.administracion

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.SesionVencidaException
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudAdminResponse
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

sealed interface EstadoAdministracionUsuarios {
    object Cargando : EstadoAdministracionUsuarios
    object SinPermiso : EstadoAdministracionUsuarios
    object SesionVencida : EstadoAdministracionUsuarios
    data class Lista(
        val usuarios: List<Usuario>,
        val solicitudes: List<SolicitudAdminResponse> = emptyList(),
        val fichas: List<NegocioResponse> = emptyList(),
        val procesandoId: Long? = null,
        val procesandoSolicitudId: Long? = null,
        val procesandoFichaId: Long? = null,
        val aviso: String? = null
    ) : EstadoAdministracionUsuarios {
        val procesando: Boolean
            get() = procesandoId != null || procesandoSolicitudId != null || procesandoFichaId != null
    }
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
                val fichas = repositorio.listarFichasParaAdministrador()
                EstadoAdministracionUsuarios.Lista(usuarios = usuarios, solicitudes = solicitudes, fichas = fichas)
            } catch (e: CancellationException) {
                throw e
            } catch (_: SesionVencidaException) {
                EstadoAdministracionUsuarios.SesionVencida
            } catch (e: Exception) {
                EstadoAdministracionUsuarios.Error(e.mensajeDeAdministracion("No se pudo cargar la lista."))
            }
        }
    }

    fun cambiarRol(usuario: Usuario) {
        val lista = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return
        if (lista.procesando || usuario.rol != Rol.RESPONSABLE_NEGOCIO) return
        ejecutarAccion(lista.copy(procesandoId = usuario.id), "No se pudo actualizar el rol.") {
            val rolActualizado = repositorio.cambiarRolDeUsuario(usuario.id, Rol.USUARIO)
            lista.copy(
                usuarios = lista.usuarios.map { if (it.id == usuario.id) it.copy(rol = rolActualizado) else it },
                aviso = "Rol actualizado para ${usuario.nombre}."
            )
        }
    }

    fun resolverSolicitud(id: Long, aprobada: Boolean) {
        val lista = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return
        if (lista.procesando) return
        val solicitud = lista.solicitudes.firstOrNull { it.id == id && it.estado == "PENDIENTE" } ?: return
        ejecutarAccion(lista.copy(procesandoSolicitudId = id), "No se pudo resolver la solicitud.") {
            repositorio.resolverSolicitudResponsable(id, aprobada)
            lista.copy(
                usuarios = lista.usuarios.map {
                    if (aprobada && it.id == solicitud.usuarioId) it.copy(rol = Rol.RESPONSABLE_NEGOCIO) else it
                },
                solicitudes = lista.solicitudes.map {
                    if (it.id == id) it.copy(estado = if (aprobada) "APROBADA" else "RECHAZADA") else it
                },
                aviso = if (aprobada) "Solicitud aprobada. La cuenta ya es responsable." else "Solicitud rechazada."
            )
        }
    }

    fun resolverFicha(id: Long, publicar: Boolean, motivo: String?) {
        val lista = _estado.value as? EstadoAdministracionUsuarios.Lista ?: return
        if (lista.procesando || lista.fichas.none { it.id == id && it.estado == "PENDIENTE" }) return
        val motivoLimpio = motivo?.trim().takeUnless { publicar }
        if (!publicar && (motivoLimpio == null || motivoLimpio.length !in 5..500)) return
        ejecutarAccion(lista.copy(procesandoFichaId = id), "No se pudo actualizar la ficha.") {
            val resultado = repositorio.resolverRevisionDeFicha(id, publicar, motivoLimpio)
            lista.copy(
                fichas = lista.fichas.map { ficha ->
                    if (ficha.id == id) ficha.copy(estado = resultado.estado, motivoRechazo = resultado.motivoRechazo)
                    else ficha
                },
                aviso = if (publicar) "Ficha publicada." else "Ficha rechazada."
            )
        }
    }

    private fun ejecutarAccion(
        estadoEnCurso: EstadoAdministracionUsuarios.Lista,
        mensajeError: String,
        accion: suspend () -> EstadoAdministracionUsuarios.Lista,
    ) {
        _estado.value = estadoEnCurso.copy(aviso = null)
        viewModelScope.launch {
            var siguiente: EstadoAdministracionUsuarios = estadoEnCurso.copy(aviso = null)
            try {
                siguiente = accion()
            } catch (e: CancellationException) {
                throw e
            } catch (_: SesionVencidaException) {
                siguiente = EstadoAdministracionUsuarios.SesionVencida
            } catch (e: Exception) {
                siguiente = estadoEnCurso.copy(aviso = e.mensajeDeAdministracion(mensajeError))
            } finally {
                _estado.value = if (siguiente is EstadoAdministracionUsuarios.Lista) siguiente.copy(
                    procesandoId = null,
                    procesandoSolicitudId = null,
                    procesandoFichaId = null,
                ) else siguiente
            }
        }
    }
}

private fun Exception.mensajeDeAdministracion(predeterminado: String): String =
    (this as? IOException)?.message ?: predeterminado
