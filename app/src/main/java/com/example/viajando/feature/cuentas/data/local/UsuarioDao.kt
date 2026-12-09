package com.example.viajando.feature.cuentas.data.local

import com.example.viajando.feature.cuentas.model.Usuario
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UsuarioDao {

    @Insert
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): UsuarioEntity?

    @Query("SELECT id, nombre, correo, rol FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun buscarPerfilPorId(id: Long): Usuario?

    @Query("UPDATE usuarios SET nombre = :nombre WHERE id = :id")
    suspend fun actualizarNombre(id: Long, nombre: String): Int

    @Query("""
    SELECT u.id, u.nombre, u.correo, u.rol
    FROM usuarios AS u
    WHERE EXISTS (
        SELECT 1
        FROM usuarios AS solicitante
        WHERE solicitante.id = :idSolicitante
          AND solicitante.rol = 'ADMINISTRADOR'
    )
    ORDER BY u.nombre COLLATE NOCASE, u.id
""")
    suspend fun listarUsuariosParaAdministrador(
        idSolicitante: Long
    ): List<Usuario>
}