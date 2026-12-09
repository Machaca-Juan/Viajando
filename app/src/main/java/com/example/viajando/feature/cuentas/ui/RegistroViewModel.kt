package com.example.viajando.feature.cuentas.ui

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.GeneralSecurityException

sealed interface EstadoRegistro {
    object Inicial : EstadoRegistro
    object Guardando : EstadoRegistro
    object CuentaCreada : EstadoRegistro
    data class Error(val mensaje: String) : EstadoRegistro
}

class RegistroViewModel(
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
            !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() ->
                "Ingresa un correo válido."
            contrasena.isBlank() -> "Escribe una contraseña."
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
                repositorio.registrar(nombre, correo, contrasena)
                EstadoRegistro.CuentaCreada
            } catch (e: SQLiteConstraintException) {
                EstadoRegistro.Error("Ya existe una cuenta con ese correo.")
            } catch (e: SQLiteException) {
                EstadoRegistro.Error("No se pudo guardar la cuenta en este dispositivo.")
            } catch (e: GeneralSecurityException) {
                EstadoRegistro.Error("No se pudo procesar la contraseña. Inténtalo de nuevo.")
            }
        }
    }
}