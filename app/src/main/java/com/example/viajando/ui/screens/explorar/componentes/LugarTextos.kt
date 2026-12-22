package com.example.viajando.ui.screens.explorar.componentes

import com.example.viajando.feature.explorar.model.EstadoPrecio
import com.example.viajando.feature.explorar.model.Lugar
import java.math.BigDecimal
import com.example.viajando.feature.explorar.model.TipoLugar
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Texto de precio que usan la tarjeta de la lista y la ficha del lugar. */
internal fun Lugar.textoPrecio(): String = when (estadoPrecio) {
    EstadoPrecio.GRATIS -> "Gratis"
    EstadoPrecio.PENDIENTE -> "Precio por confirmar"
    EstadoPrecio.ESTIMADO -> {
        val importe = BigDecimal.valueOf(precioCentimos ?: 0L, 2).toPlainString()
        val porUnidad = unidadPrecio?.lowercase()?.let { " por $it" }.orEmpty()
        "Desde S/ $importe$porUnidad"
    }
}


internal val Lugar.esFestividad: Boolean get() = subtipo == "FESTIVIDAD"

internal fun Lugar.etiquetaTipo(): String = when {
    tipo == TipoLugar.NEGOCIO -> "Negocio"
    esFestividad -> "Festividad"
    else -> "Atractivo"
}

private val formatoFecha = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-PE"))

private fun String?.comoFecha(): String? = this?.takeIf { it.isNotBlank() }?.let {
    runCatching { LocalDate.parse(it.take(10)).format(formatoFecha) }.getOrDefault(it)
}

internal fun Lugar.textoFechas(): String? {
    val inicio = fechaInicio.comoFecha() ?: return null
    val fin = fechaFin.comoFecha()
    return if (fin == null || fin == inicio) inicio else "$inicio – $fin"
}

internal fun Lugar.textoAltitud(): String? = guia?.altitudMetros?.let { "$it m s. n. m." }

internal fun Lugar.textoTemperatura(conReferencia: Boolean = true): String? {
    val g = guia ?: return null
    val min = g.temperaturaMinC
    val max = g.temperaturaMaxC
    val rango = when {
        min != null && max != null -> "$min–$max °C"
        max != null -> "Hasta $max °C"
        min != null -> "Desde $min °C"
        else -> return null
    }
    val referencia = g.referenciaTemperatura?.takeIf { conReferencia && it.isNotBlank() }
    return if (referencia == null) rango else "$rango ($referencia)"
}

internal fun Lugar.textoDuracion(): String? = guia?.duracionVisitaMinutos?.let { m ->
    if (m < 60) "$m min" else "${m / 60} h${if (m % 60 > 0) " ${m % 60} min" else ""}"
}

/** Datos que se resumen en la tarjeta de la lista. */
internal fun Lugar.datosClave(): List<String> = when {
    tipo == TipoLugar.NEGOCIO -> listOfNotNull(horario?.takeIf { it.isNotBlank() })
    esFestividad -> listOfNotNull(textoFechas())
    else -> listOfNotNull(
        textoAltitud(),
        textoTemperatura(conReferencia = false),
        textoDuracion()?.let { "Visita $it" },
    )
}
internal data class CreditoFoto(val titulo: String, val atribucion: String, val fuente: String)

internal data class TextoFicha(val descripcion: String, val creditoFoto: CreditoFoto? = null)

internal fun separarCreditoFoto(descripcion: String): TextoFicha {
    val inicio = descripcion.lastIndexOf("\n\n")
    if (inicio < 0) return TextoFicha(descripcion)

    val partes = descripcion.substring(inicio + 2).trim().split(" · ", limit = 3)
    if (partes.size != 3 ||
        partes[0] !in listOf("Foto", "Foto ilustrativa") ||
        partes[1].isBlank() ||
        !partes[2].startsWith("https://commons.wikimedia.org/wiki/File:") ||
        partes[2].any(Char::isWhitespace)
    ) return TextoFicha(descripcion)

    return TextoFicha(
        descripcion.substring(0, inicio).trimEnd(),
        CreditoFoto(partes[0], partes[1], partes[2]),
    )
}
