package com.example.viajando.ui.screens.cuentas.negocios

import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.ui.screens.cuentas.formularios.FotoFicha

internal val tiposOferta = mapOf("SERVICIO" to "Servicio", "BIEN" to "Producto")

private val unidadesProducto = mapOf("UNIDAD" to "Por unidad", "PAQUETE" to "Por paquete", "KILO" to "Por kilo")
private val unidadesServicio = mapOf(
    "PERSONA" to "Por persona",
    "NOCHE" to "Por noche",
    "CONSUMO" to "Por consumo",
    "ENTRADA" to "Por entrada",
    "HORA" to "Por hora",
    "VIAJE" to "Por viaje",
    "SERVICIO" to "Por servicio",
)

internal fun unidadesDeOferta(subtipo: String) = if (subtipo == "BIEN") unidadesProducto else unidadesServicio

internal fun etiquetaUnidadOferta(unidad: String?) = unidadesProducto[unidad] ?: unidadesServicio[unidad]

internal fun modalidadesDeOferta(subtipo: String) = if (subtipo == "BIEN") {
    mapOf("RECOJO" to "Recojo", "ENVIO" to "Envío", "RECOJO_Y_ENVIO" to "Recojo o envío")
} else {
    mapOf("CON_RESERVA" to "Requiere reserva", "SIN_RESERVA" to "Sin reserva")
}

internal fun CategoriaResponse.admiteOferta(subtipo: String) =
    if (subtipo == "BIEN") admiteBien == 1 else admiteServicio == 1

data class DatosFormularioNegocio(
    val nombre: String,
    val categoriaId: Long?,
    val descripcion: String,
    val direccion: String,
    val zona: String,
    val latitud: String,
    val longitud: String,
    val precio: String,
    val unidadPrecio: String,
    val horario: String,
    val contacto: String,
    val foto: FotoFicha,
    val subtipo: String,
    val categoriaPersonalizada: String,
    val modalidad: String?,
    val distritoUbigeo: String? = null,
)
