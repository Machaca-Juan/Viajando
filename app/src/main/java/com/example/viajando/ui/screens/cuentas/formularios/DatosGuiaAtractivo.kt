package com.example.viajando.ui.screens.cuentas.formularios

import com.example.viajando.feature.cuentas.data.remote.dto.ActividadAtractivoDto
import com.example.viajando.feature.cuentas.data.remote.dto.GuiaAtractivoDto
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

internal const val MAX_ELEMENTOS_GUIA = 20

data class DatosActividadGuia(
    val titulo: String = "",
    val descripcion: String = "",
    val duracionMinutos: String = "",
) {
    internal fun solicitud(): ActividadAtractivoDto? {
        if (titulo.isBlank() && descripcion.isBlank() && duracionMinutos.isBlank()) return null
        val nombre = requireNotNull(titulo.textoGuia("El título de la actividad", 100)) {
            "Escribe un título para cada actividad que quieras guardar."
        }
        return ActividadAtractivoDto(
            titulo = nombre,
            descripcion = descripcion.textoGuia("La descripción de la actividad", 600),
            duracionMinutos = duracionMinutos.enteroGuia("La duración de la actividad", 1..1440),
        )
    }
}

data class DatosGuiaAtractivo(
    val altitudMetros: String = "",
    val temperaturaMinC: String = "",
    val temperaturaMaxC: String = "",
    val referenciaTemperatura: String = "",
    val mejorEpoca: String = "",
    val duracionVisitaMinutos: String = "",
    val comoLlegar: String = "",
    val accesibilidad: String = "",
    val reservasOPermisos: String = "",
    val fuenteUrl: String = "",
    val actividades: List<DatosActividadGuia> = emptyList(),
    val recomendaciones: List<String> = emptyList(),
) {
    internal fun solicitud(conservarVacia: Boolean): GuiaAtractivoDto? {
        val minima = temperaturaMinC.enteroGuia("La temperatura mínima", -80..60)
        val maxima = temperaturaMaxC.enteroGuia("La temperatura máxima", -80..60)
        require(minima == null || maxima == null || minima <= maxima) {
            "La temperatura mínima no puede superar a la máxima."
        }
        val fuente = fuenteUrl.textoGuia("El enlace de la fuente", 800)
        if (fuente != null) {
            val url = fuente.toHttpUrlOrNull()
            require(url?.isHttps == true && url.username.isEmpty() && url.password.isEmpty()) {
                "Ingresa un enlace HTTPS público para la fuente de la guía."
            }
        }
        val actividadesValidas = actividades.mapNotNull { it.solicitud() }
        val recomendacionesValidas = recomendaciones.mapNotNull { it.textoGuia("La recomendación", 500) }
        require(actividadesValidas.size <= MAX_ELEMENTOS_GUIA && recomendacionesValidas.size <= MAX_ELEMENTOS_GUIA) {
            "La guía admite hasta 20 actividades y 20 recomendaciones."
        }
        val guia = GuiaAtractivoDto(
            altitudMetros = altitudMetros.enteroGuia("La altitud", 0..9000),
            temperaturaMinC = minima,
            temperaturaMaxC = maxima,
            referenciaTemperatura = referenciaTemperatura.textoGuia("La referencia de temperatura", 120),
            mejorEpoca = mejorEpoca.textoGuia("La mejor época", 150),
            duracionVisitaMinutos = duracionVisitaMinutos.enteroGuia("La duración de la visita", 1..1440),
            comoLlegar = comoLlegar.textoGuia("La información para llegar", 1000),
            accesibilidad = accesibilidad.textoGuia("La información de accesibilidad", 600),
            reservasOPermisos = reservasOPermisos.textoGuia("La información de reservas o permisos", 500),
            fuenteUrl = fuente,
            actividades = actividadesValidas,
            recomendaciones = recomendacionesValidas,
        )
        return guia.takeIf { conservarVacia || it != GuiaAtractivoDto() }
    }

    companion object {
        internal fun desde(guia: GuiaAtractivoDto?) = DatosGuiaAtractivo(
            altitudMetros = guia?.altitudMetros?.toString().orEmpty(),
            temperaturaMinC = guia?.temperaturaMinC?.toString().orEmpty(),
            temperaturaMaxC = guia?.temperaturaMaxC?.toString().orEmpty(),
            referenciaTemperatura = guia?.referenciaTemperatura.orEmpty(),
            mejorEpoca = guia?.mejorEpoca.orEmpty(),
            duracionVisitaMinutos = guia?.duracionVisitaMinutos?.toString().orEmpty(),
            comoLlegar = guia?.comoLlegar.orEmpty(),
            accesibilidad = guia?.accesibilidad.orEmpty(),
            reservasOPermisos = guia?.reservasOPermisos.orEmpty(),
            fuenteUrl = guia?.fuenteUrl.orEmpty(),
            actividades = guia?.actividades.orEmpty().map {
                DatosActividadGuia(it.titulo, it.descripcion.orEmpty(), it.duracionMinutos?.toString().orEmpty())
            },
            recomendaciones = guia?.recomendaciones.orEmpty(),
        )
    }
}

private fun String.textoGuia(campo: String, maximo: Int): String? {
    val texto = trim()
    require(texto.length <= maximo) { "$campo admite hasta $maximo caracteres." }
    return texto.ifEmpty { null }
}

private fun String.enteroGuia(campo: String, valores: IntRange): Int? {
    val texto = trim()
    if (texto.isEmpty()) return null
    return requireNotNull(texto.toIntOrNull()?.takeIf { it in valores }) {
        "$campo debe ser un número entero entre ${valores.first} y ${valores.last}."
    }
}
