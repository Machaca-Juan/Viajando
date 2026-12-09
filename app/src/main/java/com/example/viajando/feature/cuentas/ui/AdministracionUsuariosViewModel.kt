package com.example.viajando.feature.cuentas.ui

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface EstadoAdministracionUsuarios {
    object Cargando : EstadoAdministracionUsuarios
    object SinPermiso : EstadoAdministracionUsuarios
    data class Lista(val usuarios: List<Usuario>) : EstadoAdministracionUsuarios
    data class Error(val mensaje: String) : EstadoAdministracionUsuarios
}

class AdministracionUsuariosViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoAdministracionUsuarios>(
        EstadoAdministracionUsuarios.Cargando
    )
    val estado = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            _estado.value = try {
                val usuarios = repositorio.listarUsuariosParaAdministrador()

                if (usuarios.isEmpty()) {
                    EstadoAdministracionUsuarios.SinPermiso
                } else {
                    EstadoAdministracionUsuarios.Lista(usuarios)
                }
            } catch (e: IOException) {
                EstadoAdministracionUsuarios.Error("No se pudo leer la sesión activa.")
            } catch (e: SQLiteException) {
                EstadoAdministracionUsuarios.Error("No se pudo cargar la lista de usuarios.")
            }
        }
    }
}