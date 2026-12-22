package com.example.viajando.ui.screens.cuentas.acceso

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.model.Usuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface EstadoRegistro {
    object Inicial : EstadoRegistro
    object Guardando : EstadoRegistro
    data class CuentaCreada(
        val correo: String,
        val usuarioAutenticado: Usuario?
    ) : EstadoRegistro
    data class Error(val mensaje: String) : EstadoRegistro
}

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoRegistro>(EstadoRegistro.Inicial)
    val estado = _estado.asStateFlow()

    fun iniciarOtroRegistro() {
        _estado.value = EstadoRegistro.Inicial
    }

    fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        confirmacion: String
    ) {
        if (_estado.value == EstadoRegistro.Guardando) return

        val mensaje = when {
            nombre.isBlank() -> "Escribe tu nombre."
            nombre.trim().length > 100 -> "El nombre admite hasta 100 caracteres."
            !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() ->
                "Ingresa un correo válido."
            contrasena.length !in 10..128 -> "La contraseña debe tener entre 10 y 128 caracteres."
            contrasena != confirmacion -> "Las contraseñas no coinciden."
            else -> null
        }

        if (mensaje != null) {
            _estado.value = EstadoRegistro.Error(mensaje)
            return
        }

        _estado.value = EstadoRegistro.Guardando

        viewModelScope.launch {
            _estado.value = try {
                EstadoRegistro.CuentaCreada(correo.trim(), repositorio.registrar(nombre, correo, contrasena))
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                EstadoRegistro.Error(e.message ?: "No se pudo crear la cuenta. Inténtalo de nuevo.")
            } catch (e: Exception) {
                EstadoRegistro.Error("No se pudo crear la cuenta. Inténtalo de nuevo.")
            }
        }
    }
}
