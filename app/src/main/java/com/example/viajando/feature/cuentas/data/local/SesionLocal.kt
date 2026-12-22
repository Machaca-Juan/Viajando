package com.example.viajando.feature.cuentas.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.viajando.feature.cuentas.model.Usuario
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.sesionDataStore by preferencesDataStore(name = "sesion")

internal data class SesionGuardada(val usuarioId: Long, val token: String, val perfil: Usuario?)

class SesionLocal(context: Context) {

    private val almacen = context.applicationContext.sesionDataStore
    private val claveUsuario = longPreferencesKey("usuario_activo_id")
    private val claveTokenCifrado = stringPreferencesKey("token_cifrado")
    private val clavePerfilCifrado = stringPreferencesKey("perfil_cifrado")
    private val claveVencimiento = longPreferencesKey("sesion_vence_en")

    suspend fun guardar(usuario: Usuario, token: String, vigenciaSegundos: Long) {
        val tokenCifrado = cifrar(token)
        val perfilCifrado = cifrar(Gson().toJson(usuario))
        almacen.edit { preferencias ->
            preferencias[claveUsuario] = usuario.id
            preferencias[claveTokenCifrado] = tokenCifrado
            preferencias[clavePerfilCifrado] = perfilCifrado
            preferencias[claveVencimiento] = System.currentTimeMillis() + vigenciaSegundos.coerceIn(0, 604800) * 1000
        }
    }

    internal suspend fun leerSesion(): SesionGuardada? {
        val preferencias = almacen.data.first()
        val usuarioId = preferencias[claveUsuario] ?: return null
        val tokenCifrado = preferencias[claveTokenCifrado] ?: return null
        val token = try {
            descifrar(tokenCifrado)
        } catch (_: Exception) {
            borrar()
            return null
        }
        val vencimiento = preferencias[claveVencimiento]
        val perfil = preferencias[clavePerfilCifrado]?.takeIf { vencimiento == null || vencimiento > System.currentTimeMillis() }?.let { dato ->
            runCatching { Gson().fromJson(descifrar(dato), Usuario::class.java) }.getOrNull()
        }?.takeIf { it.id == usuarioId }
        return SesionGuardada(usuarioId, token, perfil)
    }

    internal suspend fun guardarPerfil(usuario: Usuario) {
        val perfilCifrado = cifrar(Gson().toJson(usuario))
        almacen.edit { preferencias ->
            if (preferencias[claveUsuario] == usuario.id) preferencias[clavePerfilCifrado] = perfilCifrado
        }
    }

    suspend fun leerUsuarioId(): Long? {
        return almacen.data.first()[claveUsuario]
    }

    suspend fun leerToken(): String? {
        val tokenCifrado = almacen.data.first()[claveTokenCifrado] ?: return null
        return try {
            descifrar(tokenCifrado)
        } catch (error: Exception) {
            borrar()
            null
        }
    }

    suspend fun borrar() {
        almacen.edit { preferencias ->
            preferencias.remove(claveUsuario)
            preferencias.remove(claveTokenCifrado)
            preferencias.remove(clavePerfilCifrado)
            preferencias.remove(claveVencimiento)
        }
    }

    private fun cifrar(valor: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, obtenerClave())
        val cifrado = cipher.doFinal(valor.toByteArray(Charsets.UTF_8))
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val texto = Base64.encodeToString(cifrado, Base64.NO_WRAP)
        return "$iv:$texto"
    }

    private fun descifrar(valor: String): String {
        val partes = valor.split(':', limit = 2)
        require(partes.size == 2) { "Sesión inválida" }
        val iv = Base64.decode(partes[0], Base64.NO_WRAP)
        val cifrado = Base64.decode(partes[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, obtenerClave(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(cifrado), Charsets.UTF_8)
    }

    private fun obtenerClave(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(ALIAS_CLAVE, null) as? SecretKey)?.let { return it }

        val generador = KeyGenerator.getInstance("AES", "AndroidKeyStore")
        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS_CLAVE,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generador.generateKey()
    }

    private companion object {
        const val ALIAS_CLAVE = "viajando_sesion_aes_gcm"
    }
}
