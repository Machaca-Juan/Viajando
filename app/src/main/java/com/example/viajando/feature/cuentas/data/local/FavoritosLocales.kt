package com.example.viajando.feature.cuentas.data.local

import com.example.viajando.feature.explorar.model.Lugar

internal data class CambioFavorito(val lugar: Lugar, val guardar: Boolean)

internal data class FavoritosLocales(
    val lugares: List<Lugar> = emptyList(),
    val pendientes: List<CambioFavorito> = emptyList(),
) {
    fun encolar(cambio: CambioFavorito): FavoritosLocales =
        copy(pendientes = pendientes.filterNot { it.lugar.id == cambio.lugar.id } + cambio)

    fun resolver(cambio: CambioFavorito, aceptado: Boolean): FavoritosLocales =
        FavoritosLocales(
            lugares = if (aceptado) lugares.aplicar(cambio) else lugares,
            pendientes = pendientes.filterNot { it.lugar.id == cambio.lugar.id },
        )

    fun visibles(): List<Lugar> =
        pendientes.fold(lugares) { lista, cambio -> lista.aplicar(cambio) }
            .sortedBy { it.nombre.lowercase() }
}

private fun List<Lugar>.aplicar(cambio: CambioFavorito): List<Lugar> {
    val restantes = filterNot { it.id == cambio.lugar.id }
    return if (cambio.guardar) restantes + cambio.lugar else restantes
}
