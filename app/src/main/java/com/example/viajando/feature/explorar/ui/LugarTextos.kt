package com.example.viajando.feature.explorar.ui

import com.example.viajando.feature.explorar.model.EstadoPrecio
import com.example.viajando.feature.explorar.model.Lugar
import java.math.BigDecimal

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