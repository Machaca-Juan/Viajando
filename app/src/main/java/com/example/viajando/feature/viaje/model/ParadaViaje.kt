package com.example.viajando.feature.viaje.model

import com.example.viajando.feature.viaje.data.remote.dto.ParadaGuardadaDto

internal data class ParadaViaje(
    val lugarId: Long,
    val nombre: String,
    val dia: Int,
    val latitud: Double?,
    val longitud: Double?,
)

internal fun ParadaGuardadaDto.aParadaViaje() =
    ParadaViaje(lugarId, nombre, dia, latitud, longitud)
