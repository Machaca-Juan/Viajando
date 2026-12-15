package com.example.viajando.feature.cuentas.model

internal data class CoordenadasNegocio(val latitud: Double, val longitud: Double) {
    companion object {
        fun desdeTexto(latitud: String, longitud: String): CoordenadasNegocio? {
            val lat = latitud.trim().replace(',', '.').toDoubleOrNull() ?: return null
            val lon = longitud.trim().replace(',', '.').toDoubleOrNull() ?: return null
            return if (lat in -90.0..90.0 && lon in -180.0..180.0) CoordenadasNegocio(lat, lon) else null
        }
    }
}
