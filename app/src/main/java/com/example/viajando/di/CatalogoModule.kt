package com.example.viajando.di

import com.example.viajando.BuildConfig
import com.example.viajando.feature.explorar.data.remote.CatalogoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CatalogoModule {
    /**
     * Mismo servidor y configuración que usa Cuentas. El Retrofit queda privado
     * dentro de esta función para no chocar con otro módulo que provea uno.
     */
    @Provides
    @Singleton
    fun proveerCatalogoApi(): CatalogoApi {
        val cliente = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatalogoApi::class.java)
    }
}