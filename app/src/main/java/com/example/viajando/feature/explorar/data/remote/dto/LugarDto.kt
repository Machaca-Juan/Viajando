package com.example.viajando.feature.explorar.data.remote.dto

import com.example.viajando.BuildConfig
import com.example.viajando.feature.cuentas.data.remote.dto.GuiaAtractivoDto
import okhttp3.HttpUrl.Companion.toHttpUrl
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar

/**
 * Gson no respeta la nulabilidad de Kotlin: todo lo que el servidor puede
 * enviar como null se declara opcional aquí y se valida al convertir.
 */
data class LugarDto(
    val id: Long?,
    val tipo: String?,
    val nombre: String?,
    val categoriaId: Long?,
    val descripcion: String?,
    val direccion: String?,
    val zona: String?,
    val latitud: Double?,
    val longitud: Double?,
    val precioCentimos: Long?,
    val unidadPrecio: String?,
    val horario: String?,
    val contacto: String?,
    val fotoUrl: String?,
    val fotoRuta: String? = null,
    val modalidad: String? = null,
    val subtipo: String? = null,
    val responsableId: Long?,
    val estado: String?,
    val categoria: String?,
    val promedio: Double?,
    val totalResenas: Int?,
    val provincia: String? = null,
    val distrito: String? = null,
    val fechaInicio: String? = null,
    val fechaFin: String? = null,
    val guia: GuiaAtractivoDto? = null,
)

/** Devuelve null si el lugar no es público o le faltan datos esenciales. */
fun LugarDto.aLugar(): Lugar? {
    if (estado != "PUBLICADO") return null
    val tipoLugar = runCatching { TipoLugar.valueOf(tipo.orEmpty()) }.getOrNull() ?: return null
    if (id == null || nombre.isNullOrBlank() || latitud == null || longitud == null) return null

    return Lugar(
        id = id,
        tipo = tipoLugar,
        nombre = nombre,
        descripcion = descripcion.orEmpty(),
        categoriaId = categoriaId ?: 0L,
        categoria = categoria.orEmpty(),
        direccion = direccion.orEmpty(),
        zona = zona.orEmpty(),
        latitud = latitud,
        longitud = longitud,
        precioCentimos = precioCentimos,
        unidadPrecio = unidadPrecio,
        horario = horario,
        contacto = contacto,
        fotoUrl = fotoRuta?.let { BuildConfig.API_BASE_URL.toHttpUrl().resolve(it)?.toString() } ?: fotoUrl,
        subtipo = subtipo,
        modalidad = modalidad,
        promedio = promedio,
        totalResenas = totalResenas ?: 0,
        provincia = provincia,
        distrito = distrito,
        fechaInicio = fechaInicio,
        fechaFin = fechaFin,
        guia = guia,
    )
}