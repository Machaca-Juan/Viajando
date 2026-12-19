package com.example.viajando.feature.cuentas.data.remote.dto

data class InicioSesionRequest(
    val correo: String,
    val contrasena: String
)

data class InicioSesionResponse(
    val token: String,
    val expiresIn: Long,
    val usuario: PerfilResponse
)

data class PerfilResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class ActualizarPerfilRequest(
    val nombre: String
)

data class CrearCuentaRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String
)

data class CrearCuentaResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String,
)

data class UsuarioAdminResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class ActualizarRolResponse(val id: Long, val rol: String)

data class CategoriaResponse(
    val id: Long,
    val nombre: String,
    val permitePersonalizada: Int = 0,
    val admiteBien: Int = 0,
    val admiteServicio: Int = 0,
)

data class ActividadAtractivoDto(
    val titulo: String,
    val descripcion: String? = null,
    val duracionMinutos: Int? = null,
)

data class GuiaAtractivoDto(
    val altitudMetros: Int? = null,
    val temperaturaMinC: Int? = null,
    val temperaturaMaxC: Int? = null,
    val referenciaTemperatura: String? = null,
    val mejorEpoca: String? = null,
    val duracionVisitaMinutos: Int? = null,
    val comoLlegar: String? = null,
    val accesibilidad: String? = null,
    val reservasOPermisos: String? = null,
    val fuenteUrl: String? = null,
    val actividades: List<ActividadAtractivoDto> = emptyList(),
    val recomendaciones: List<String> = emptyList(),
)

data class PropuestaLugarRequest(
    val nombre: String,
    val categoriaId: Long,
    val descripcion: String,
    val direccion: String,
    val zona: String?,
    val latitud: Double,
    val longitud: Double,
    val subtipo: String,
    val fechaInicio: String?,
    val fechaFin: String?,
    val mostrarCredito: Boolean,
    val horario: String?,
    val contacto: String?,
    val fotoUrl: String?,
    val precioCentimos: Long?,
    val unidadPrecio: String?,
    val fotoAdjunta: String? = null,
    val quitarFotoAdjunta: Boolean? = null,
    val distritoUbigeo: String? = null,
    val guia: GuiaAtractivoDto? = null,
)

data class PropuestaLugarResponse(
    val id: Long,
    val nombre: String,
    val categoriaId: Long,
    val categoria: String,
    val descripcion: String,
    val direccion: String,
    val zona: String,
    val latitud: Double,
    val longitud: Double,
    val subtipo: String,
    val fechaInicio: String?,
    val fechaFin: String?,
    val mostrarCredito: Int,
    val horario: String?,
    val contacto: String?,
    val fotoUrl: String?,
    val precioCentimos: Long?,
    val unidadPrecio: String?,
    val estado: String,
    val motivoRechazo: String?,
    val tieneFotoAdjunta: Int = 0,
    val distritoUbigeo: String? = null,
    val provinciaUbigeo: String? = null,
    val distrito: String? = null,
    val provincia: String? = null,
    val guia: GuiaAtractivoDto? = null,
)

data class NegocioRequest(
    val nombre: String,
    val categoriaId: Long,
    val descripcion: String,
    val direccion: String,
    val zona: String?,
    val latitud: Double,
    val longitud: Double,
    val precioCentimos: Long?,
    val unidadPrecio: String?,
    val horario: String?,
    val contacto: String,
    val fotoUrl: String? = null,
    val subtipo: String = "SERVICIO",
    val categoriaPersonalizada: String? = null,
    val modalidad: String? = null,
    val fotoAdjunta: String? = null,
    val quitarFotoAdjunta: Boolean? = null,
    val distritoUbigeo: String? = null,
    val solicitudId: Long? = null,
)

data class NegocioResponse(
    val id: Long,
    val nombre: String,
    val categoriaId: Long,
    val descripcion: String,
    val direccion: String,
    val zona: String,
    val latitud: Double,
    val longitud: Double,
    val precioCentimos: Long?,
    val unidadPrecio: String?,
    val horario: String?,
    val contacto: String?,
    val fotoUrl: String?,
    val estado: String,
    val categoria: String?,
    val tipo: String,
    val responsableId: Long?,
    val motivoRechazo: String? = null,
    val subtipo: String? = null,
    val categoriaPersonalizada: String? = null,
    val modalidad: String? = null,
    val tieneFotoAdjunta: Int = 0,
    val distritoUbigeo: String? = null,
    val provinciaUbigeo: String? = null,
    val distrito: String? = null,
    val provincia: String? = null,
)

data class DatosSolicitudNegocio(
    val nombre: String,
    val subtipo: String,
    val categoriaId: Long,
    val distritoUbigeo: String,
    val contacto: String,
    val categoriaPersonalizada: String? = null,
)

data class BorradorNegocioResponse(
    val solicitudId: Long,
    val nombre: String,
    val contacto: String,
    val subtipo: String? = null,
    val categoriaId: Long? = null,
    val categoriaNombre: String? = null,
    val categoriaPersonalizada: String? = null,
    val distritoUbigeo: String? = null,
    val provinciaUbigeo: String? = null,
    val distrito: String? = null,
    val provincia: String? = null,
    val tipoAnterior: String? = null,
    val distritoAnterior: String? = null,
)

data class BorradorNegocioEnvelope(val borrador: BorradorNegocioResponse?)
data class SolicitudResponsableRequest(val datosNegocio: DatosSolicitudNegocio)
data class SolicitudResponsableResponse(val id: Long, val estado: String)
data class SolicitudResponse(
    val id: Long,
    val motivo: String,
    val estado: String,
    val creado: String?
)

data class SolicitudAdminResponse(
    val id: Long,
    val usuarioId: Long,
    val motivo: String,
    val estado: String,
    val creado: String?,
    val nombre: String,
    val correo: String
)

data class ResolverSolicitudRequest(val estado: String)

data class PublicacionLugarRequest(val estado: String, val motivoRechazo: String? = null)
data class PublicacionLugarResponse(val estado: String, val motivoRechazo: String?)

data class RecuperarCuentaRequest(
    val correo: String,
    val codigo: String,
    val nuevaContrasena: String
)

data class RecuperarCuentaResponse(val codigoRecuperacion: String)

data class ErrorApiResponse(
    val error: String? = null
)
