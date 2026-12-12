package com.example.viajando.di

import android.content.Context
import com.example.viajando.feature.cuentas.data.local.SesionLocal
import com.example.viajando.feature.cuentas.data.remote.CuentasApi
import com.example.viajando.feature.cuentas.data.remote.CuentasApiProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CuentasModule {
    @Provides
    @Singleton
    fun proveerCuentasApi(): CuentasApi = CuentasApiProvider.api

    @Provides
    @Singleton
    fun proveerSesionLocal(@ApplicationContext context: Context): SesionLocal = SesionLocal(context)
}
