package com.example.viajando.ui.screens.explorar.filtros

import com.example.viajando.feature.explorar.model.TipoLugar
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId

data class FiltrosAvanzados(
    val provinciaUbigeo: String? = null,
    val distritoUbigeo: String? = null,
    val subtipo: String? = null,
    val precioMinCentimos: Int? = null,
    val precioMaxCentimos: Int? = null,
    val unidadPrecio: String? = null,
    val puntuacionMinima: Int? = null,
    val fiestasProximas: Boolean = false,
) {
    val activo: Boolean
        get() = this != FiltrosAvanzados()

    internal fun comunes() = FiltrosAvanzados(
        provinciaUbigeo = provinciaUbigeo,
        distritoUbigeo = distritoUbigeo,
        puntuacionMinima = puntuacionMinima,
    )

    internal fun parametros(
        tipo: TipoLugar?,
        hoy: LocalDate = LocalDate.now(ZoneId.of("America/Lima")),
    ): Map<String, String> = buildMap {
        if (!activo) return@buildMap
        tipo?.let { put("tipo", it.name) }
        provinciaUbigeo?.let { put("provinciaUbigeo", it) }
        distritoUbigeo?.let { put("distritoUbigeo", it) }
        puntuacionMinima?.let { put("puntuacionMinima", it.toString()) }
        subtipo?.let { put("subtipo", it) }
        if (tipo == TipoLugar.NEGOCIO) {
            precioMinCentimos?.let { put("precioMinCentimos", it.toString()) }
            precioMaxCentimos?.let { put("precioMaxCentimos", it.toString()) }
            unidadPrecio?.let { put("unidadPrecio", it) }
        }
        if (tipo == TipoLugar.ATRACTIVO && fiestasProximas) {
            put("fechaDesde", hoy.toString())
            put("fechaHasta", hoy.plusDays(29).toString())
        }
    }
}

internal fun precioDeFiltro(texto: String): Int? {
    val precio = texto.trim().replace(',', '.')
    if (!precio.matches(Regex("[0-9]{1,8}([.][0-9]{1,2})?"))) return null
    return try {
        BigDecimal(precio).movePointRight(2).intValueExact()
    } catch (_: ArithmeticException) {
        null
    }
}

internal fun Int.enSolesParaFiltro(): String = BigDecimal.valueOf(toLong(), 2).stripTrailingZeros().toPlainString()
