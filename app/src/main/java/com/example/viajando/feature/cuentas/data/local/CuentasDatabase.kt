package com.example.viajando.feature.cuentas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UsuarioEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CuentasDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao

    companion object {
        @Volatile
        private var instancia: CuentasDatabase? = null

        fun obtener(context: Context): CuentasDatabase {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    CuentasDatabase::class.java,
                    "cuentas.db"
                ).build().also { instancia = it }
            }
        }
    }
}