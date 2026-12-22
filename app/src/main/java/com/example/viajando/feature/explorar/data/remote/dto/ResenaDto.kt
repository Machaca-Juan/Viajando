package com.example.viajando.feature.explorar.data.remote.dto

data class ResenaPublicaDto(val id: Long, val autor: String, val puntuacion: Int, val comentario: String)

data class GuardarResenaRequest(val puntuacion: Int, val comentario: String)

data class ResenaPropiaDto(val id: Long, val puntuacion: Int, val comentario: String, val visible: Int)
