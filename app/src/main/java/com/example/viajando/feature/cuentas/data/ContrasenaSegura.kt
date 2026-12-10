package com.example.viajando.feature.cuentas.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object ContrasenaSegura {

    private const val ALGORITMO = "PBKDF2WithHmacSHA256"
    private const val ITERACIONES = 600_000
    private const val TAMANO_SAL_BYTES = 16
    private const val TAMANO_HASH_BITS = 256

    private val aleatorio = SecureRandom()

    fun generarHash(contrasena: String): String {
        val sal = ByteArray(TAMANO_SAL_BYTES)
        aleatorio.nextBytes(sal)

        val hash = calcularHash(contrasena, sal)
        val base64 = Base64.getEncoder()

        return listOf(
            ALGORITMO,
            ITERACIONES.toString(),
            base64.encodeToString(sal),
            base64.encodeToString(hash)
        ).joinToString(":")
    }

    fun verificar(contrasena: String, valorGuardado: String): Boolean {
        val partes = valorGuardado.split(':')
        if (partes.size != 4) return false
        if (partes[0] != ALGORITMO || partes[1] != ITERACIONES.toString()) {
            return false
        }

        val decoder = Base64.getDecoder()
        val sal: ByteArray
        val hashGuardado: ByteArray

        try {
            sal = decoder.decode(partes[2])
            hashGuardado = decoder.decode(partes[3])
        } catch (e: IllegalArgumentException) {
            return false
        }

        if (sal.size != TAMANO_SAL_BYTES || hashGuardado.size != TAMANO_HASH_BITS / 8) {
            return false
        }

        val hashIngresado = calcularHash(contrasena, sal)
        return MessageDigest.isEqual(hashGuardado, hashIngresado)
    }

    private fun calcularHash(contrasena: String, sal: ByteArray): ByteArray {
        val caracteres = contrasena.toCharArray()
        val parametros = PBEKeySpec(caracteres, sal, ITERACIONES, TAMANO_HASH_BITS)
        caracteres.fill('\u0000')

        return try {
            SecretKeyFactory.getInstance(ALGORITMO)
                .generateSecret(parametros)
                .encoded
        } finally {
            parametros.clearPassword()
        }
    }
}