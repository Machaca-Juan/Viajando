package com.example.viajando.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import com.example.viajando.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

internal class ApiNoDisponibleException : IOException("No hay conexión con Viajando.")

@Singleton
class ConexionApi @Inject constructor(@ApplicationContext contexto: Context) {
    private val conectividad = contexto.getSystemService(ConnectivityManager::class.java)
    private val cliente = OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build()
    private val _sinConexion = MutableStateFlow(false)
    val sinConexion = _sinConexion.asStateFlow()

    internal fun exigirConexion() {
        if (_sinConexion.value || conectividad.activeNetwork == null) {
            marcarSinConexion()
            throw ApiNoDisponibleException()
        }
    }

    internal fun marcarSinConexion() {
        _sinConexion.value = true
    }

    internal suspend fun vigilar() {
        val cambiosRed = object : ConnectivityManager.NetworkCallback() {
            override fun onLost(network: Network) {
                val activa = conectividad.activeNetwork
                if (activa == null || activa == network) marcarSinConexion()
            }
        }
        conectividad.registerDefaultNetworkCallback(cambiosRed)
        if (conectividad.activeNetwork == null) marcarSinConexion()
        try {
            comprobarAlReconectar()
        } finally {
            conectividad.unregisterNetworkCallback(cambiosRed)
        }
    }

    private suspend fun comprobarAlReconectar() {
        _sinConexion.collectLatest { desconectado ->
            if (!desconectado) return@collectLatest
            var intervalo = 4_000L
            while (true) {
                delay(intervalo)
                if (conectividad.activeNetwork == null) continue
                val listo = withContext(Dispatchers.IO) {
                    val solicitud = Request.Builder().url(BuildConfig.API_BASE_URL + "ready").build()
                    try {
                        cliente.newCall(solicitud).execute().use { it.isSuccessful }
                    } catch (_: IOException) {
                        false
                    }
                }
                if (listo) {
                    _sinConexion.value = false
                    return@collectLatest
                }
                intervalo = (intervalo * 2).coerceAtMost(30_000L)
            }
        }
    }
}
