package com.example.viajando.feature.explorar.model


import com.example.viajando.feature.cuentas.data.remote.dto.GuiaAtractivoDto
enum class TipoLugar { ATRACTIVO, NEGOCIO }

enum class EstadoPrecio { GRATIS, ESTIMADO, PENDIENTE }

/**
 * Contrato de lugar compartido con Viaje (paradas) y con el mapa.
 * Los importes van en céntimos para sumar y comparar con precisión.
 */
data class Lugar(
    val id: Long,
    val tipo: TipoLugar,
    val nombre: String,
    val descripcion: String,
    val categoriaId: Long,
    val categoria: String,
    val direccion: String,
    val zona: String,
    val latitud: Double,
    val longitud: Double,
    val precioCentimos: Long?,
    val unidadPrecio: String?,
    val horario: String?,
    val contacto: String?,
    val fotoUrl: String?,
    val promedio: Double?,
    val totalResenas: Int,
    val subtipo: String? = null,
    val modalidad: String? = null,
    val provincia: String? = null,
    val distrito: String? = null,
    val fechaInicio: String? = null,
    val fechaFin: String? = null,
    val guia: GuiaAtractivoDto? = null,
) {
    val estadoPrecio: EstadoPrecio
        get() = when {
            precioCentimos == null -> EstadoPrecio.PENDIENTE
            precioCentimos == 0L -> EstadoPrecio.GRATIS
            else -> EstadoPrecio.ESTIMADO
        }
}
