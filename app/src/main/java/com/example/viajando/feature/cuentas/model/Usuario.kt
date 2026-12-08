package com.example.viajando.feature.cuentas.model

data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: Rol
)