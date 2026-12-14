package com.example.viajando.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.aparienciaDataStore by preferencesDataStore(name = "apariencia")

/** Preferencia local del modo de color; no depende de que el usuario inicie sesión. */
class PreferenciaApariencia(context: Context) {
    private val almacen = context.applicationContext.aparienciaDataStore
    private val claveModo = stringPreferencesKey("modo_apariencia")

    val modo: Flow<ModoApariencia> = almacen.data
        .catch { emit(emptyPreferences()) }
        .map { preferencias ->
            when (preferencias[claveModo]) {
                "CLARO" -> ModoApariencia.CLARO
                "OSCURO" -> ModoApariencia.OSCURO
                else -> ModoApariencia.SISTEMA
            }
        }

    suspend fun guardar(modo: ModoApariencia) {
        almacen.edit { preferencias -> preferencias[claveModo] = modo.name }
    }
}
