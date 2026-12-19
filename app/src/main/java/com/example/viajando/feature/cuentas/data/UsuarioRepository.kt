package com.example.viajando.feature.cuentas.data

import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.feature.cuentas.data.local.SesionLocal
import java.util.Locale
import com.example.viajando.feature.cuentas.data.remote.CuentasApi
import com.example.viajando.feature.cuentas.data.remote.dto.ActualizarPerfilRequest
import com.example.viajando.feature.cuentas.data.remote.dto.ErrorApiResponse
import com.example.viajando.feature.cuentas.data.remote.dto.InicioSesionRequest
import com.example.viajando.feature.cuentas.data.remote.dto.PerfilResponse
import com.example.viajando.feature.cuentas.data.remote.dto.CrearCuentaRequest
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioRequest
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioResponse
import com.example.viajando.feature.cuentas.data.remote.dto.PropuestaLugarRequest
import com.example.viajando.feature.cuentas.data.remote.dto.PropuestaLugarResponse
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponsableRequest
import com.example.viajando.feature.cuentas.data.remote.dto.DatosSolicitudNegocio
import com.example.viajando.feature.cuentas.data.remote.dto.BorradorNegocioResponse
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponsableResponse
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponse
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudAdminResponse
import com.example.viajando.feature.cuentas.data.remote.dto.ResolverSolicitudRequest
import com.example.viajando.feature.cuentas.data.remote.dto.RecuperarCuentaRequest
import com.example.viajando.feature.cuentas.data.remote.dto.PublicacionLugarRequest
import com.example.viajando.feature.cuentas.data.remote.dto.PublicacionLugarResponse
import com.example.viajando.feature.cuentas.data.remote.ActualizarRolRequest
import com.example.viajando.feature.explorar.data.CatalogoRepository
import com.example.viajando.feature.explorar.data.remote.dto.aLugar
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.viaje.data.remote.dto.DetalleItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.ItinerarioGuardadoDto
import java.security.GeneralSecurityException
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.IOException
import javax.inject.Inject
import retrofit2.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

private const val TAMANO_PAGINA = 100
private val jsonPropuestas = GsonBuilder().serializeNulls().create()
private val tipoJson = "application/json".toMediaType()

internal fun serializarPropuesta(solicitud: PropuestaLugarRequest): String {
    // Las fechas nulas limpian valores anteriores. Los campos de adjuntos y guía se omiten si no se usan.
    val datos = jsonPropuestas.toJsonTree(solicitud).asJsonObject
    listOf("fotoAdjunta", "quitarFotoAdjunta", "distritoUbigeo", "guia").forEach { campo ->
        if (datos.get(campo)?.isJsonNull == true) datos.remove(campo)
    }
    return jsonPropuestas.toJson(datos)
}

internal class SesionVencidaException : IOException("Tu sesión caducó. Inicia sesión nuevamente.")

class UsuarioRepository @Inject constructor(
    private val sesionLocal: SesionLocal,
    private val cuentasApi: CuentasApi,
    private val catalogo: CatalogoRepository,
) {

    suspend fun listarFavoritos(): List<Lugar> {
        val autorizacion = "Bearer ${tokenActivo()}"
        return paginar { limite, offset -> cuentasApi.listarFavoritos(autorizacion, limite, offset) }
            .mapNotNull { it.aLugar() }.distinctBy { it.id }
    }

    suspend fun cambiarFavorito(id: Long, guardar: Boolean) {
        val autorizacion = "Bearer ${tokenActivo()}"
        val respuesta = if (guardar) cuentasApi.guardarFavorito(autorizacion, id)
            else cuentasApi.quitarFavorito(autorizacion, id)
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
    }

    suspend fun listarItinerarios(): List<ItinerarioGuardadoDto> {
        val autorizacion = "Bearer ${tokenActivo()}"
        return paginar { limite, offset -> cuentasApi.listarItinerarios(autorizacion, limite, offset) }
            .distinctBy { it.id }
    }

    suspend fun obtenerItinerario(id: Long): DetalleItinerarioGuardadoDto {
        val respuesta = cuentasApi.obtenerItinerario("Bearer ${tokenActivo()}", id)
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body() ?: throw IOException("La API devolvió un itinerario vacío.")
    }

    suspend fun listarCategorias(grupo: String): List<CategoriaResponse> {
        val respuesta = cuentasApi.listarCategorias(grupo)
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body().orEmpty()
    }

    suspend fun listarMisNegocios(): List<NegocioResponse> {
        val token = tokenActivo()
        val respuesta = cuentasApi.listarMisNegocios("Bearer $token")
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body().orEmpty()
    }

    suspend fun obtenerBorradorNegocio(): BorradorNegocioResponse? {
        val respuesta = cuentasApi.obtenerBorradorNegocio("Bearer ${tokenActivo()}")
        comprobarAutorizacion(respuesta.code())
        if (respuesta.code() == 404) return null
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body()?.borrador
    }

    suspend fun listarMisPropuestas(): List<PropuestaLugarResponse> {
        val autorizacion = "Bearer ${tokenActivo()}"
        return paginar { limite, offset ->
            cuentasApi.listarMisPropuestas(autorizacion, limite, offset)
        }
    }

    suspend fun obtenerMiPropuesta(id: Long): PropuestaLugarResponse {
        val respuesta = cuentasApi.obtenerMiPropuesta("Bearer ${tokenActivo()}", id)
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body() ?: throw IOException("La API devolvió una propuesta vacía.")
    }

    suspend fun guardarPropuesta(id: Long?, solicitud: PropuestaLugarRequest): PropuestaLugarResponse {
        val autorizacion = "Bearer ${tokenActivo()}"
        val cuerpo = serializarPropuesta(solicitud).toRequestBody(tipoJson)
        val respuesta = if (id == null) cuentasApi.crearPropuesta(autorizacion, cuerpo)
            else cuentasApi.actualizarPropuesta(autorizacion, id, cuerpo)
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body() ?: throw IOException("La API devolvió una propuesta vacía.")
    }

    suspend fun guardarNegocio(negocioId: Long?, solicitud: NegocioRequest): NegocioResponse {
        val token = tokenActivo()
        val respuesta = if (negocioId == null) {
            cuentasApi.crearNegocio("Bearer $token", solicitud)
        } else {
            cuentasApi.actualizarNegocio("Bearer $token", negocioId, solicitud)
        }
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        if (negocioId != null) catalogo.invalidarCatalogo()
        return respuesta.body() ?: throw IOException("La API devolvió una respuesta vacía.")
    }

    suspend fun solicitarRolResponsable(datos: DatosSolicitudNegocio): SolicitudResponsableResponse {
        val token = tokenActivo()
        val respuesta = cuentasApi.solicitarRolResponsable(
            "Bearer $token", SolicitudResponsableRequest(datos)
        )
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body() ?: throw IOException("La API devolvió una solicitud vacía.")
    }

    suspend fun listarMisSolicitudes(): List<SolicitudResponse> {
        val token = tokenActivo()
        val respuesta = cuentasApi.listarMisSolicitudes("Bearer $token")
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body().orEmpty()
    }

    suspend fun listarSolicitudesParaAdministrador(): List<SolicitudAdminResponse> {
        val token = tokenActivo()
        val respuesta = cuentasApi.listarSolicitudesAdministrador("Bearer $token")
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body().orEmpty()
    }

    suspend fun listarFichasParaAdministrador(): List<NegocioResponse> {
        val token = tokenActivo()
        return paginar { limite, offset ->
            cuentasApi.listarFichasAdministrador("Bearer $token", limite, offset)
        }
    }

    suspend fun resolverRevisionDeFicha(id: Long, publicar: Boolean, motivo: String?): PublicacionLugarResponse {
        val token = tokenActivo()
        val estado = if (publicar) "PUBLICADO" else "RECHAZADO"
        val respuesta = cuentasApi.actualizarPublicacionLugar(
            "Bearer $token", id, PublicacionLugarRequest(estado, motivo)
        )
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        catalogo.invalidarCatalogo()
        return respuesta.body() ?: throw IOException("La API devolvió una revisión vacía.")
    }

    suspend fun resolverSolicitudResponsable(id: Long, aprobada: Boolean) {
        val token = tokenActivo()
        val estado = if (aprobada) "APROBADA" else "RECHAZADA"
        val respuesta = cuentasApi.resolverSolicitud(
            "Bearer $token", id, ResolverSolicitudRequest(estado)
        )
        comprobarAutorizacion(respuesta.code())
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
    }

    private suspend fun tokenActivo(): String = sesionLocal.leerToken()
        ?.takeIf { it.isNotBlank() } ?: throw SesionVencidaException()

    private suspend fun comprobarAutorizacion(codigo: Int) {
        if (codigo == 401) {
            sesionLocal.borrar()
            throw SesionVencidaException()
        }
    }
    suspend fun registrar(
        nombre: String,
        correo: String,
        contrasena: String
    ): Usuario? {
        require(contrasena.isNotBlank()) {
            "Ingresa una contraseña."
        }
        val respuesta = cuentasApi.registrar(
            CrearCuentaRequest(
                nombre = nombre.trim(),
                correo = correo.trim().lowercase(Locale.ROOT),
                contrasena = contrasena
            )
        )
        if (!respuesta.isSuccessful) {
            throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        }
        // Al crear la cuenta, la sesión se solicita y se persiste con el flujo de acceso habitual.
        return try {
            iniciarSesion(correo.trim().lowercase(Locale.ROOT), contrasena)
        } catch (_: IOException) {
            null
        } catch (_: GeneralSecurityException) {
            null
        }
    }

    suspend fun recuperarCuenta(correo: String, codigo: String, nuevaContrasena: String): String {
        val respuesta = cuentasApi.recuperarCuenta(
            RecuperarCuentaRequest(correo.trim().lowercase(Locale.ROOT), codigo.trim(), nuevaContrasena)
        )
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        return respuesta.body()?.codigoRecuperacion
            ?: throw IOException("La API no devolvió el nuevo código de recuperación.")
    }

    suspend fun iniciarSesion(correo: String, contrasena: String): Usuario? {
        val correoNormalizado = correo.trim().lowercase(Locale.ROOT)
        val respuesta = cuentasApi.iniciarSesion(
            InicioSesionRequest(correoNormalizado, contrasena)
        )
        if (!respuesta.isSuccessful) {
            if (respuesta.code() == 401) return null
            throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        }

        val cuerpo = respuesta.body() ?: throw IOException("La API devolvió una respuesta vacía.")
        val usuario = cuerpo.usuario.aModelo()
        sesionLocal.guardar(usuario.id, cuerpo.token)
        return usuario
    }

    suspend fun recuperarSesion(): Usuario? {
        val token = sesionLocal.leerToken()
        if (token.isNullOrBlank()) {
            sesionLocal.borrar()
            return null
        }

        val respuesta = cuentasApi.obtenerPerfil("Bearer $token")
        if (respuesta.code() == 401) {
            sesionLocal.borrar()
            return null
        }
        if (!respuesta.isSuccessful) {
            throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        }

        val perfil = respuesta.body() ?: throw IOException("La API devolvió un perfil vacío.")
        return perfil.aModelo()
    }

    suspend fun actualizarNombreDelPerfil(idPerfil: Long, nombre: String): Usuario? {
        val nombreLimpio = nombre.trim()
        require(nombreLimpio.isNotEmpty()) { "Escribe tu nombre." }

        val token = sesionLocal.leerToken() ?: return null
        if (sesionLocal.leerUsuarioId() != idPerfil) return null

        val respuesta = cuentasApi.actualizarPerfil(
            "Bearer $token",
            ActualizarPerfilRequest(nombreLimpio)
        )
        if (respuesta.code() == 401) {
            sesionLocal.borrar()
            return null
        }
        if (!respuesta.isSuccessful) {
            throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        }

        return respuesta.body()?.aModelo()
            ?: throw IOException("La API devolvió un perfil vacío.")
    }

    suspend fun listarUsuariosParaAdministrador(): List<Usuario> {
        val token = tokenActivo()
        return paginar { limite, offset ->
            cuentasApi.listarUsuariosAdministrador("Bearer $token", limite, offset)
        }.map { it.aModelo() }
    }

    private suspend fun <T> paginar(
        cargar: suspend (limite: Int, offset: Int) -> Response<List<T>>,
    ): List<T> = buildList {
        var offset = 0
        while (true) {
            val respuesta = cargar(TAMANO_PAGINA, offset)
            comprobarAutorizacion(respuesta.code())
            if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
            val pagina = respuesta.body() ?: throw IOException("La API devolvió una lista vacía.")
            addAll(pagina)
            if (pagina.size < TAMANO_PAGINA) break
            offset += pagina.size
        }
    }

    suspend fun cambiarRolDeUsuario(id: Long, rol: Rol): Rol {
        require(rol == Rol.USUARIO || rol == Rol.RESPONSABLE_NEGOCIO)
        val token = sesionLocal.leerToken() ?: throw IOException("Inicia sesión nuevamente.")
        val rolApi = if (rol == Rol.RESPONSABLE_NEGOCIO) "RESPONSABLE_NEGOCIO" else "USUARIO"
        val respuesta = cuentasApi.actualizarRol(
            "Bearer $token", id, ActualizarRolRequest(rolApi)
        )
        if (respuesta.code() == 401) {
            sesionLocal.borrar()
            throw IOException("La sesión caducó. Inicia sesión nuevamente.")
        }
        if (!respuesta.isSuccessful) throw errorDeApi(respuesta.code(), respuesta.errorBody()?.string())
        val rolDevuelto = respuesta.body()?.rol
            ?: throw IOException("La API devolvió una respuesta vacía.")
        return rolDevuelto.toRol()
            ?: throw IOException("La API devolvió un rol de usuario desconocido.")
    }

    suspend fun cerrarSesion() {
        val token = sesionLocal.leerToken()
        try {
            if (!token.isNullOrBlank()) cuentasApi.cerrarSesion("Bearer $token")
        } catch (_: IOException) {
            // El cierre local debe funcionar aunque el dispositivo esté sin conexión.
        } finally {
            sesionLocal.borrar()
        }
    }

    private fun PerfilResponse.aModelo(): Usuario {
        val rolValido = rol.toRol()
            ?: throw IOException("La API devolvió un rol de usuario desconocido.")
        return Usuario(id = id, nombre = nombre, correo = correo, rol = rolValido)
    }

    private fun com.example.viajando.feature.cuentas.data.remote.dto.UsuarioAdminResponse.aModelo(): Usuario {
        val rolValido = rol.toRol()
            ?: throw IOException("La API devolvió un rol de usuario desconocido.")
        return Usuario(id = id, nombre = nombre, correo = correo, rol = rolValido)
    }

    private fun String.toRol(): Rol? = when (this) {
        "ADMIN", "ADMINISTRADOR" -> Rol.ADMINISTRADOR
        "USUARIO" -> Rol.USUARIO
        "RESPONSABLE_NEGOCIO" -> Rol.RESPONSABLE_NEGOCIO
        else -> null
    }

    private fun errorDeApi(codigo: Int, cuerpo: String?): IOException {
        val mensaje = runCatching {
            Gson().fromJson(cuerpo, ErrorApiResponse::class.java)?.error
        }.getOrNull()
        return IOException(mensaje ?: "La API respondió con el código $codigo.")
    }
}
