package com.example.viajando.feature.cuentas.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sesionDataStore by preferencesDataStore(name = "sesion")

class SesionLocal(context: Context) {

    private val almacen = context.applicationContext.sesionDataStore
    private val claveUsuario = longPreferencesKey("usuario_activo_id")

    suspend fun guardar(usuarioId: Long) {
        almacen.edit { preferencias ->
            preferencias[claveUsuario] = usuarioId
        }
    }

    suspend fun leerUsuarioId(): Long? {
        return almacen.data.first()[claveUsuario]
    }

    suspend fun borrar() {
        almacen.edit { preferencias ->
            preferencias.remove(claveUsuario)
        }
    }
}