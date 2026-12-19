package com.example.viajando.feature.explorar.data.remote

import com.example.viajando.feature.explorar.data.remote.dto.LugarDto
import com.example.viajando.feature.ubicacion.ProvinciaUbigeo
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.QueryMap

/** Consultas públicas: no requieren sesión. */
interface CatalogoApi {
    @GET("lugares")
    suspend fun listarLugares(): Response<List<LugarDto>>

    @GET("lugares")
    suspend fun buscarLugares(@QueryMap filtros: Map<String, String>): Response<List<LugarDto>>

    @GET("ubicaciones/provincias")
    suspend fun listarProvincias(): Response<List<ProvinciaUbigeo>>

    @GET("lugares/{id}")
    suspend fun obtenerLugar(@Path("id") id: Long): Response<LugarDto>
}