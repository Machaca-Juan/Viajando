package com.example.viajando.feature.ubicacion

data class ProvinciaUbigeo(val ubigeo: String, val nombre: String, val distritos: List<DistritoUbigeo>)
data class DistritoUbigeo(val ubigeo: String, val nombre: String)
