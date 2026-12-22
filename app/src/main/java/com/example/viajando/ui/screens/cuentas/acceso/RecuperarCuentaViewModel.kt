package com.example.viajando.ui.screens.cuentas.acceso

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface EstadoRecuperarCuenta {
    object Inicial : EstadoRecuperarCuenta
    object Guardando : EstadoRecuperarCuenta
    data class Hecha(val nuevoCodigo: String) : EstadoRecuperarCuenta
    data class Error(val mensaje: String) : EstadoRecuperarCuenta
}

@HiltViewModel
class RecuperarCuentaViewModel @Inject constructor(private val repositorio: UsuarioRepository) : ViewModel() {
    private val _estado = MutableStateFlow<EstadoRecuperarCuenta>(EstadoRecuperarCuenta.Inicial)
    val estado = _estado.asStateFlow()

    fun reiniciar() { _estado.value = EstadoRecuperarCuenta.Inicial }

    fun recuperar(correo: String, codigo: String, nuevaContrasena: String, confirmar: String) {
        if (_estado.value == EstadoRecuperarCuenta.Guardando) return
        val mensaje = when {
            !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> "Ingresa un correo válido."
            codigo.isBlank() -> "Escribe el código de recuperación."
            nuevaContrasena.length !in 10..128 -> "La nueva contraseña debe tener entre 10 y 128 caracteres."
            nuevaContrasena != confirmar -> "Las contraseñas no coinciden."
            else -> null
        }
        if (mensaje != null) { _estado.value = EstadoRecuperarCuenta.Error(mensaje); return }
        _estado.value = EstadoRecuperarCuenta.Guardando
        viewModelScope.launch {
            _estado.value = try {
                EstadoRecuperarCuenta.Hecha(
                    repositorio.recuperarCuenta(correo, codigo, nuevaContrasena)
                )
            } catch (e: IOException) {
                EstadoRecuperarCuenta.Error(e.message ?: "No se pudo recuperar la cuenta.")
            }
        }
    }
}
