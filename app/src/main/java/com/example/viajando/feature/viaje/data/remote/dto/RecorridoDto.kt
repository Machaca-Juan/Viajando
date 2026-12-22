package com.example.viajando.feature.viaje.data.remote.dto

data class PuntoRutaDto(val latitud: Double, val longitud: Double, val muellePuno: Boolean)

data class TramoRutaDto(val origen: PuntoRutaDto, val destino: PuntoRutaDto)

data class SolicitudRecorrido(val tramos: List<TramoRutaDto>)

data class TrazoRutaDto(val puntos: List<List<Double>>, val noDisponible: Boolean = false)
