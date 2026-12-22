package com.example.viajando.data.local

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class AlmacenSinConexion @Inject constructor(@ApplicationContext contexto: Context) {
    private val almacen = PreferenceDataStoreFactory.create {
        File(contexto.noBackupFilesDir, "sin_conexion.preferences_pb")
    }
    private val gson = Gson()

    internal suspend inline fun <reified T> leer(clave: String): T? =
        leer(clave, object : TypeToken<T>() {})

    internal suspend fun <T> leer(clave: String, tipo: TypeToken<T>): T? = try {
        almacen.data.first()[stringPreferencesKey(clave)]?.let { gson.fromJson(it, tipo) }
    } catch (_: IOException) {
        null
    } catch (_: JsonParseException) {
        null
    }

    internal suspend fun guardar(clave: String, datos: Any) {
        val json = gson.toJson(datos)
        almacen.edit { it[stringPreferencesKey(clave)] = json }
    }

    internal suspend fun eliminar(clave: String) {
        almacen.edit { it.remove(stringPreferencesKey(clave)) }
    }
}
