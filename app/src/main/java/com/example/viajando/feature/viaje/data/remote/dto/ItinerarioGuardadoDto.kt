package com.example.viajando.feature.viaje.data.remote.dto

data class ItinerarioGuardadoDto(
    val id: Long,
    val nombre: String,
    val fechaInicio: String,
    val dias: Int,
    val presupuestoCentimos: Long,
)

data class DetalleItinerarioGuardadoDto(
    val id: Long,
    val nombre: String,
    val fechaInicio: String,
    val dias: Int,
    val presupuestoCentimos: Long,
    val paradas: List<ParadaGuardadaDto>,
    val totalConocidoCentimos: Long,
    val preciosPendientes: Int,
)

data class ParadaGuardadaDto(
    val dia: Int,
    val orden: Int,
    val lugarId: Long,
    val nombre: String,
    val costoCentimos: Long?,
    val latitud: Double? = null,
    val longitud: Double? = null,
)

data class GuardarItinerarioRequest(
    val nombre: String,
    val fechaInicio: String,
    val dias: Int,
    val presupuestoCentimos: Long,
    val paradas: List<GuardarParadaRequest>,
)

data class GuardarParadaRequest(val dia: Int, val lugarId: Long)
