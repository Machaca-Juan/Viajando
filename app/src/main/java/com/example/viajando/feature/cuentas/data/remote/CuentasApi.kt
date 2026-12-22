package com.example.viajando.feature.cuentas.data.remote

import com.example.viajando.BuildConfig
import com.example.viajando.feature.cuentas.data.remote.dto.InicioSesionRequest
import com.example.viajando.feature.cuentas.data.remote.dto.InicioSesionResponse
import com.example.viajando.feature.cuentas.data.remote.dto.PerfilResponse
import com.example.viajando.feature.cuentas.data.remote.dto.ActualizarPerfilRequest
import com.example.viajando.feature.cuentas.data.remote.dto.CrearCuentaRequest
import com.example.viajando.feature.cuentas.data.remote.dto.CrearCuentaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.UsuarioAdminResponse
import com.example.viajando.feature.cuentas.data.remote.dto.ActualizarRolResponse
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioRequest
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioResponse
import com.example.viajando.feature.cuentas.data.remote.dto.PropuestaLugarResponse
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponsableRequest
import com.example.viajando.feature.cuentas.data.remote.dto.BorradorNegocioEnvelope
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponsableResponse
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponse
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudAdminResponse
import com.example.viajando.feature.cuentas.data.remote.dto.ResolverSolicitudRequest
import com.example.viajando.feature.cuentas.data.remote.dto.RecuperarCuentaRequest
import com.example.viajando.feature.cuentas.data.remote.dto.RecuperarCuentaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.PublicacionLugarRequest
import com.example.viajando.feature.cuentas.data.remote.dto.PublicacionLugarResponse
import com.example.viajando.feature.explorar.data.remote.dto.LugarDto
import com.example.viajando.feature.explorar.data.remote.dto.GuardarResenaRequest
import com.example.viajando.feature.explorar.data.remote.dto.ResenaPropiaDto
import com.example.viajando.feature.explorar.data.remote.dto.ResenaPublicaDto
import com.example.viajando.feature.viaje.data.remote.dto.DetalleItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.GuardarItinerarioRequest
import com.example.viajando.feature.viaje.data.remote.dto.ItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.SolicitudRecorrido
import com.example.viajando.feature.viaje.data.remote.dto.TrazoRutaDto
import retrofit2.http.Query
import retrofit2.http.PUT
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface CuentasApi {
    @POST("auth/registro")
    suspend fun registrar(
        @Body solicitud: CrearCuentaRequest
    ): Response<CrearCuentaResponse>

    @POST("auth/recuperar")
    suspend fun recuperarCuenta(
        @Body solicitud: RecuperarCuentaRequest
    ): Response<RecuperarCuentaResponse>

    @POST("auth/login")
    suspend fun iniciarSesion(
        @Body solicitud: InicioSesionRequest
    ): Response<InicioSesionResponse>

    @GET("me")
    suspend fun obtenerPerfil(
        @Header("Authorization") autorizacion: String
    ): Response<PerfilResponse>

    @PATCH("me")
    suspend fun actualizarPerfil(
        @Header("Authorization") autorizacion: String,
        @Body solicitud: ActualizarPerfilRequest
    ): Response<PerfilResponse>

    @POST("auth/logout")
    suspend fun cerrarSesion(
        @Header("Authorization") autorizacion: String
    ): Response<Unit>

    @GET("admin/usuarios")
    suspend fun listarUsuariosAdministrador(
        @Header("Authorization") autorizacion: String,
        @Query("limite") limite: Int,
        @Query("offset") offset: Int,
    ): Response<List<UsuarioAdminResponse>>

    @PATCH("admin/usuarios/{id}/rol")
    suspend fun actualizarRol(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body solicitud: ActualizarRolRequest
    ): Response<ActualizarRolResponse>

    @GET("me/favoritos")
    suspend fun listarFavoritos(
        @Header("Authorization") autorizacion: String,
        @Query("limite") limite: Int,
        @Query("offset") offset: Int,
    ): Response<List<LugarDto>>

    @PUT("me/favoritos/{id}")
    suspend fun guardarFavorito(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
    ): Response<Unit>

    @DELETE("me/favoritos/{id}")
    suspend fun quitarFavorito(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
    ): Response<Unit>

    @POST("itinerarios/recorrido")
    suspend fun trazarRecorrido(
        @Header("Authorization") autorizacion: String,
        @Body solicitud: SolicitudRecorrido,
    ): Response<List<TrazoRutaDto>>

    @GET("itinerarios")
    suspend fun listarItinerarios(
        @Header("Authorization") autorizacion: String,
        @Query("limite") limite: Int,
        @Query("offset") offset: Int,
    ): Response<List<ItinerarioGuardadoDto>>

    @GET("itinerarios/{id}")
    suspend fun obtenerItinerario(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
    ): Response<DetalleItinerarioGuardadoDto>

    @POST("itinerarios")
    suspend fun crearItinerario(
        @Header("Authorization") autorizacion: String,
        @Body solicitud: GuardarItinerarioRequest,
    ): Response<DetalleItinerarioGuardadoDto>

    @PUT("itinerarios/{id}")
    suspend fun actualizarItinerario(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body solicitud: GuardarItinerarioRequest,
    ): Response<DetalleItinerarioGuardadoDto>

    @DELETE("itinerarios/{id}")
    suspend fun eliminarItinerario(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
    ): Response<Unit>

    @GET("lugares/{id}/resenas")
    suspend fun listarResenas(
        @Path("id") id: Long,
        @Query("limite") limite: Int,
        @Query("offset") offset: Int,
    ): Response<List<ResenaPublicaDto>>

    @PUT("lugares/{id}/mi-resena")
    suspend fun guardarResena(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body solicitud: GuardarResenaRequest,
    ): Response<ResenaPropiaDto>

    @GET("categorias")
    suspend fun listarCategorias(@Query("grupo") grupo: String): Response<List<CategoriaResponse>>

    @GET("me/propuestas-lugares")
    suspend fun listarMisPropuestas(
        @Header("Authorization") autorizacion: String,
        @Query("limite") limite: Int,
        @Query("offset") offset: Int,
    ): Response<List<PropuestaLugarResponse>>

    @GET("me/propuestas-lugares/{id}")
    suspend fun obtenerMiPropuesta(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
    ): Response<PropuestaLugarResponse>

    @POST("me/propuestas-lugares")
    suspend fun crearPropuesta(
        @Header("Authorization") autorizacion: String,
        @Body propuesta: RequestBody,
    ): Response<PropuestaLugarResponse>

    @PUT("me/propuestas-lugares/{id}")
    suspend fun actualizarPropuesta(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body propuesta: RequestBody,
    ): Response<PropuestaLugarResponse>

    @GET("me/negocios")
    suspend fun listarMisNegocios(
        @Header("Authorization") autorizacion: String
    ): Response<List<NegocioResponse>>

    @GET("me/borrador-negocio")
    suspend fun obtenerBorradorNegocio(
        @Header("Authorization") autorizacion: String,
    ): Response<BorradorNegocioEnvelope>

    @POST("me/negocios")
    suspend fun crearNegocio(
        @Header("Authorization") autorizacion: String,
        @Body solicitud: NegocioRequest
    ): Response<NegocioResponse>

    @PUT("me/negocios/{id}")
    suspend fun actualizarNegocio(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body solicitud: NegocioRequest
    ): Response<NegocioResponse>

    @POST("me/solicitudes")
    suspend fun solicitarRolResponsable(
        @Header("Authorization") autorizacion: String,
        @Body solicitud: SolicitudResponsableRequest
    ): Response<SolicitudResponsableResponse>

    @GET("me/solicitudes")
    suspend fun listarMisSolicitudes(
        @Header("Authorization") autorizacion: String
    ): Response<List<SolicitudResponse>>

    @GET("admin/solicitudes")
    suspend fun listarSolicitudesAdministrador(
        @Header("Authorization") autorizacion: String
    ): Response<List<SolicitudAdminResponse>>

    @GET("admin/lugares")
    suspend fun listarFichasAdministrador(
        @Header("Authorization") autorizacion: String,
        @Query("limite") limite: Int,
        @Query("offset") offset: Int,
    ): Response<List<NegocioResponse>>

    @PATCH("admin/lugares/{id}/publicacion")
    suspend fun actualizarPublicacionLugar(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body solicitud: PublicacionLugarRequest
    ): Response<PublicacionLugarResponse>

    @PATCH("admin/solicitudes/{id}")
    suspend fun resolverSolicitud(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body solicitud: ResolverSolicitudRequest
    ): Response<SolicitudResponsableResponse>
}

data class ActualizarRolRequest(val rol: String)

object CuentasApiProvider {
    val api: CuentasApi by lazy {
        val cliente = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CuentasApi::class.java)
    }
}
