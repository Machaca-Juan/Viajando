package com.example.viajando.feature.cuentas.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Insert
import androidx.room.Transaction

@Dao
interface NegocioDao {

    @Query("""
        SELECT n.*
        FROM negocios AS n
        JOIN usuarios AS u ON u.id = n.responsableId
        WHERE u.id = :usuarioActivoId
          AND u.rol = 'RESPONSABLE_NEGOCIO'
        ORDER BY n.nombre COLLATE NOCASE, n.id
    """)
    suspend fun listarMisNegocios(usuarioActivoId: Long): List<NegocioEntity>

    @Query("""
    SELECT EXISTS(
        SELECT 1 FROM usuarios
        WHERE id = :usuarioId AND rol = 'RESPONSABLE_NEGOCIO'
    )
""")
    suspend fun esResponsable(usuarioId: Long): Boolean

    @Insert
    suspend fun insertar(negocio: NegocioEntity): Long

    @Transaction
    suspend fun crearComoResponsable(negocio: NegocioEntity): Boolean {
        if (!esResponsable(negocio.responsableId)) return false
        insertar(negocio)
        return true
    }

    @Query("""
    UPDATE negocios
    SET nombre = :nombre,
        ubicacion = :ubicacion,
        descripcion = :descripcion,
        precioCentimos = :precioCentimos
    WHERE id = :negocioId
      AND responsableId = :usuarioId
      AND EXISTS (
          SELECT 1 FROM usuarios
          WHERE id = :usuarioId AND rol = 'RESPONSABLE_NEGOCIO'
      )
""")
    suspend fun editarPropio(
        negocioId: Long,
        usuarioId: Long,
        nombre: String,
        ubicacion: String?,
        descripcion: String?,
        precioCentimos: Long?
    ): Int
}