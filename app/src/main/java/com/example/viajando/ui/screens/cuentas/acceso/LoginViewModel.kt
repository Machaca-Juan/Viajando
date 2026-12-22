package com.example.viajando.ui.screens.cuentas.acceso

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import android.database.sqlite.SQLiteException
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.data.remote.ConexionApi
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.feature.explorar.data.CatalogoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.security.GeneralSecurityException

sealed interface EstadoLogin {
    object Restaurando : EstadoLogin
    object Inicial : EstadoLogin
    object Verificando : EstadoLogin
    object Cerrando : EstadoLogin
    data class Error(val mensaje: String) : EstadoLogin
    data class Autenticado(
        val usuario: Usuario,
        val aviso: String? = null,
        val guardandoNombre: Boolean = false,
        val actualizandoPerfil: Boolean = false,
    ) : EstadoLogin
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repositorio: UsuarioRepository,
    private val conexion: ConexionApi,
    private val catalogo: CatalogoRepository,
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoLogin>(EstadoLogin.Restaurando)
    val estado = _estado.asStateFlow()
    internal val sinConexion = conexion.sinConexion
    private var faltaRestaurar = false

    init {
        restaurarSesion()
    }

    private fun restaurarSesion() {
        viewModelScope.launch {
            _estado.value = try {
                val usuario = repositorio.recuperarSesion()
                if (usuario == null) {
                    EstadoLogin.Inicial
                } else {
                    EstadoLogin.Autenticado(usuario)
                }
            } catch (e: IOException) {
                faltaRestaurar = conexion.sinConexion.value
                EstadoLogin.Error(if (faltaRestaurar) "Vuelve a conectarte para recuperar tu sesión." else "No se pudo leer la sesión guardada.")
            } catch (e: SQLiteException) {
                EstadoLogin.Error("No se pudo consultar la cuenta guardada.")
            } catch (e: GeneralSecurityException) {
                EstadoLogin.Error("No se pudo recuperar la sesión segura. Inicia sesión de nuevo.")
            }
        }
    }

    internal suspend fun vigilarConexion() = conexion.vigilar()

    internal fun recuperarConexion() {
        catalogo.invalidarCatalogo()
        if (_estado.value is EstadoLogin.Autenticado) {
            actualizarPerfil()
        } else if (faltaRestaurar && (_estado.value is EstadoLogin.Error || _estado.value == EstadoLogin.Inicial)) {
            faltaRestaurar = false
            _estado.value = EstadoLogin.Restaurando
            restaurarSesion()
        }
    }

    fun establecerSesionTrasRegistro(usuario: Usuario) {
        faltaRestaurar = false
        _estado.value = EstadoLogin.Autenticado(usuario)
    }

    fun descartarError() {
        if (_estado.value is EstadoLogin.Error) _estado.value = EstadoLogin.Inicial
    }

    fun sesionVencida(usuarioId: Long) {
        val actual = _estado.value as? EstadoLogin.Autenticado
        if (actual?.usuario?.id == usuarioId) {
            _estado.value = EstadoLogin.Error("Tu sesión caducó. Inicia sesión nuevamente.")
        }
    }

    fun ingresar(correo: String, contrasena: String) {
        val actual = _estado.value
        if (actual != EstadoLogin.Inicial && actual !is EstadoLogin.Error) return

        val correoLimpio = correo.trim()
        val errorValidacion = when {
            !Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches() ->
                "Ingresa un correo electrónico válido."
            contrasena.length < 10 -> "La contraseña debe tener al menos 10 caracteres."
            contrasena.length > 128 -> "La contraseña no puede superar 128 caracteres."
            else -> null
        }
        if (errorValidacion != null) {
            _estado.value = EstadoLogin.Error(errorValidacion)
            return
        }

        _estado.value = EstadoLogin.Verificando

        viewModelScope.launch {
            _estado.value = try {
                val usuario = repositorio.iniciarSesion(correoLimpio, contrasena)
                if (usuario != null) {
                    EstadoLogin.Autenticado(usuario)
                } else {
                    EstadoLogin.Error("Correo o contraseña incorrectos.")
                }
            } catch (e: IOException) {
                EstadoLogin.Error(
                    e.message?.takeIf { it.isNotBlank() }
                        ?: "No se pudo conectar con Viajando. Revisa tu conexión e inténtalo otra vez."
                )
            } catch (e: SQLiteException) {
                EstadoLogin.Error("No se pudo consultar la cuenta en este dispositivo.")
            } catch (e: GeneralSecurityException) {
                EstadoLogin.Error("No se pudo comprobar la contraseña.")
            }
        }
    }

    fun guardarNombre(nombre: String) {
        val actual = _estado.value as? EstadoLogin.Autenticado ?: return
        if (actual.guardandoNombre || actual.actualizandoPerfil) return

        val nombreLimpio = nombre.trim()

        if (nombreLimpio.isEmpty()) {
            _estado.value = actual.copy(aviso = "Escribe tu nombre.")
            return
        }

        if (nombreLimpio == actual.usuario.nombre) return

        _estado.value = actual.copy(guardandoNombre = true, aviso = null)

        viewModelScope.launch {
            _estado.value = try {
                val actualizado = repositorio.actualizarNombreDelPerfil(
                    idPerfil = actual.usuario.id,
                    nombre = nombreLimpio
                )

                if (actualizado != null) {
                    EstadoLogin.Autenticado(usuario = actualizado)
                } else {
                    EstadoLogin.Error("Tu perfil ya no está disponible. Vuelve a iniciar sesión.")
                }
            } catch (e: SQLiteException) {
                actual.copy(aviso = "No se pudo guardar el nombre. Inténtalo otra vez.")
            } catch (e: IOException) {
                actual.copy(
                    aviso = e.message?.takeIf { it.isNotBlank() }
                        ?: "No se pudo conectar con Viajando. Revisa tu conexión e inténtalo otra vez."
                )
            }
        }
    }

    fun actualizarPerfil() {
        val actual = _estado.value as? EstadoLogin.Autenticado ?: return
        if (actual.guardandoNombre || actual.actualizandoPerfil) return
        _estado.value = actual.copy(actualizandoPerfil = true, aviso = null)

        viewModelScope.launch {
            _estado.value = try {
                val usuario = repositorio.recuperarSesion()
                if (usuario == null) EstadoLogin.Error("La sesión caducó. Inicia sesión nuevamente.")
                else EstadoLogin.Autenticado(usuario = usuario)
            } catch (e: IOException) {
                actual.copy(aviso = e.message ?: "No se pudo actualizar tu perfil.")
            } catch (e: GeneralSecurityException) {
                actual.copy(aviso = "No se pudo consultar la sesión guardada.")
            }
        }
    }

    fun cerrarSesion() {
        val actual = _estado.value as? EstadoLogin.Autenticado ?: return
        if (actual.guardandoNombre || actual.actualizandoPerfil) return

        _estado.value = EstadoLogin.Cerrando

        viewModelScope.launch {
            _estado.value = try {
                repositorio.cerrarSesion()
                EstadoLogin.Inicial
            } catch (e: IOException) {
                actual.copy(aviso = "No se pudo cerrar la sesión. Vuelve a intentarlo.")
            }
        }
    }
}
