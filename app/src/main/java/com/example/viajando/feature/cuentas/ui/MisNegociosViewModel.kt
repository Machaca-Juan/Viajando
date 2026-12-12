package com.example.viajando.feature.cuentas.ui

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.data.local.NegocioEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface EstadoMisNegocios {
    object Cargando : EstadoMisNegocios
    object SinPermiso : EstadoMisNegocios
    data class Lista(val negocios: List<NegocioEntity>) : EstadoMisNegocios
    data class Error(val mensaje: String) : EstadoMisNegocios

    data class Formulario(
        val negocio: NegocioEntity?,
        val guardando: Boolean = false,
        val error: String? = null
    ) : EstadoMisNegocios
}

class MisNegociosViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoMisNegocios>(EstadoMisNegocios.Cargando)
    val estado = _estado.asStateFlow()

    init {
        cargarLista()
    }

    private fun cargarLista() {
        _estado.value = EstadoMisNegocios.Cargando
        viewModelScope.launch {
            _estado.value = try {
                EstadoMisNegocios.Lista(repositorio.listarMisNegocios())
            } catch (e: IOException) {
                EstadoMisNegocios.Error("No se pudo leer la sesión.")
            } catch (e: SQLiteException) {
                EstadoMisNegocios.Error("No se pudieron cargar los negocios.")
            }
        }
    }

    fun nuevo() {
        if (_estado.value is EstadoMisNegocios.Lista) {
            _estado.value = EstadoMisNegocios.Formulario(negocio = null)
        }
    }

    fun editar(id: Long) {
        val lista = _estado.value as? EstadoMisNegocios.Lista ?: return
        val negocio = lista.negocios.firstOrNull { it.id == id } ?: return
        _estado.value = EstadoMisNegocios.Formulario(negocio)
    }

    fun cancelar() {
        val form = _estado.value as? EstadoMisNegocios.Formulario ?: return
        if (!form.guardando) cargarLista()
    }

    fun guardar(nombre: String, ubicacion: String, descripcion: String, precio: String) {
        val form = _estado.value as? EstadoMisNegocios.Formulario ?: return
        if (form.guardando) return

        if (nombre.isBlank()) {
            _estado.value = form.copy(error = "Escribe el nombre del negocio.")
            return
        }

        val textoPrecio = precio.trim().replace(',', '.')
        val centimos = if (textoPrecio.isEmpty()) {
            null
        } else {
            val formatoValido = textoPrecio.matches(Regex("""\d+(\.\d{1,2})?"""))
            val valor = if (formatoValido) {
                textoPrecio.replace(".", "").let {
                    // Completa los céntimos: 12 → 1200, 12.5 → 1250, 12.50 → 1250.
                    val decimales = textoPrecio.substringAfter('.', "").length
                    (it + "0".repeat(2 - decimales)).toLongOrNull()
                }
            } else null

            if (valor == null) {
                _estado.value = form.copy(error = "Escribe un precio válido, por ejemplo 12,50.")
                return
            }
            valor
        }

        _estado.value = form.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                val guardado = repositorio.guardarNegocio(
                    form.negocio?.id, nombre, ubicacion, descripcion, centimos
                )
                if (guardado) {
                    cargarLista()
                } else {
                    _estado.value = form.copy(
                        error = "No tienes permiso para guardar este negocio o ya no existe."
                    )
                }
            } catch (e: IOException) {
                _estado.value = form.copy(error = "No se pudo leer la sesión.")
            } catch (e: SQLiteException) {
                _estado.value = form.copy(error = "No se pudo guardar. Inténtalo otra vez.")
            }
        }
    }
}