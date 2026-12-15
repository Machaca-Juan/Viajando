package com.example.viajando.feature.explorar.data.remote

import com.example.viajando.feature.explorar.data.remote.dto.LugarDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/** Consultas públicas: no requieren sesión. */
interface CatalogoApi {
    @GET("lugares")
    suspend fun listarLugares(): Response<List<LugarDto>>

    @GET("lugares/{id}")
    suspend fun obtenerLugar(@Path("id") id: Long): Response<LugarDto>
}