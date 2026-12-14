package com.example.viajando.feature.cuentas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UsuarioEntity::class, NegocioEntity::class],
    version = 3,
    exportSchema = false
)
abstract class CuentasDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun negocioDao(): NegocioDao

    companion object {
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE negocios (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nombre TEXT NOT NULL,
                        responsableId INTEGER NOT NULL,
                        FOREIGN KEY(responsableId) REFERENCES usuarios(id)
                            ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE INDEX index_negocios_responsableId
                    ON negocios(responsableId)
                """.trimIndent())
            }
        }

        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE negocios ADD COLUMN ubicacion TEXT")
                db.execSQL("ALTER TABLE negocios ADD COLUMN descripcion TEXT")
                db.execSQL("ALTER TABLE negocios ADD COLUMN precioCentimos INTEGER")
            }
        }

        @Volatile
        private var instancia: CuentasDatabase? = null

        fun obtener(context: Context): CuentasDatabase {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    CuentasDatabase::class.java,
                    "cuentas.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3)
                    .build()
                    .also { instancia = it }
            }
        }
    }
}