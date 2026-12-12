package com.example.viajando.feature.cuentas.data

import com.example.viajando.feature.cuentas.data.local.UsuarioDao
import com.example.viajando.feature.cuentas.data.local.UsuarioEntity
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.feature.cuentas.data.local.SesionLocal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import com.example.viajando.feature.cuentas.data.local.NegocioDao
import com.example.viajando.feature.cuentas.data.local.NegocioEntity


class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val sesionLocal: SesionLocal,
    private val negocioDao: NegocioDao
) {

    suspend fun listarMisNegocios(): List<NegocioEntity> {
        val usuarioActivoId = sesionLocal.leerUsuarioId() ?: return emptyList()
        return negocioDao.listarMisNegocios(usuarioActivoId)
    }

    suspend fun guardarNegocio(
        negocioId: Long?,
        nombre: String,
        ubicacion: String,
        descripcion: String,
        precioCentimos: Long?
    ): Boolean {
        val usuarioId = sesionLocal.leerUsuarioId() ?: return false
        val nombreLimpio = nombre.trim()
        require(nombreLimpio.isNotEmpty()) { "Escribe el nombre del negocio." }
        require(precioCentimos == null || precioCentimos >= 0) {
            "El precio debe ser cero o mayor."
        }

        val lugar = ubicacion.trim().ifEmpty { null }
        val detalle = descripcion.trim().ifEmpty { null }

        if (negocioId == null) {
            return negocioDao.crearComoResponsable(
                NegocioEntity(
                    nombre = nombreLimpio,
                    responsableId = usuarioId,
                    ubicacion = lugar,
                    descripcion = detalle,
                    precioCentimos = precioCentimos
                )
            )
        }

        return negocioDao.editarPropio(
            negocioId, usuarioId, nombreLimpio, lugar, detalle, precioCentimos
        ) == 1
    }
    suspend fun registrar(
        nombre: String,
        correo: String,
        contrasena: String
    ): Long {
        require(contrasena.isNotBlank()) {
            "Ingresa una contraseña."
        }

        val hash = withContext(Dispatchers.Default) {
            ContrasenaSegura.generarHash(contrasena)
        }

        val usuario = UsuarioEntity(
            nombre = nombre.trim(),
            correo = correo.trim().lowercase(Locale.ROOT),
            contrasenaHash = hash
        )

        return usuarioDao.insertar(usuario)
    }

    suspend fun iniciarSesion(correo: String, contrasena: String): Usuario? {
        val correoNormalizado = correo.trim().lowercase(Locale.ROOT)
        val cuenta = usuarioDao.buscarPorCorreo(correoNormalizado) ?: return null

        val coincide = withContext(Dispatchers.Default) {
            ContrasenaSegura.verificar(contrasena, cuenta.contrasenaHash)
        }

        if (!coincide) return null

        sesionLocal.guardar(cuenta.id)

        return Usuario(
            id = cuenta.id,
            nombre = cuenta.nombre,
            correo = cuenta.correo,
            rol = cuenta.rol
        )
    }

    suspend fun recuperarSesion(): Usuario? {
        val id = sesionLocal.leerUsuarioId() ?: return null
        val usuario = usuarioDao.buscarPerfilPorId(id)

        if (usuario == null) {
            sesionLocal.borrar()
        }

        return usuario
    }

    suspend fun actualizarNombreDelPerfil(idPerfil: Long, nombre: String): Usuario? {
        val nombreLimpio = nombre.trim()
        require(nombreLimpio.isNotEmpty()) { "Escribe tu nombre." }

        val idActivo = sesionLocal.leerUsuarioId() ?: return null
        if (idActivo != idPerfil) return null

        val filasActualizadas = usuarioDao.actualizarNombre(idActivo, nombreLimpio)
        if (filasActualizadas != 1) return null

        return usuarioDao.buscarPerfilPorId(idActivo)
    }

    suspend fun listarUsuariosParaAdministrador(): List<Usuario> {
        val idActivo = sesionLocal.leerUsuarioId() ?: return emptyList()
        return usuarioDao.listarUsuariosParaAdministrador(idActivo)
    }

    suspend fun cerrarSesion() {
        sesionLocal.borrar()
    }
}