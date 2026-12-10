package com.example.viajando.feature.cuentas.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.viajando.feature.cuentas.model.Rol

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["correo"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nombre: String,

    @ColumnInfo(collate = ColumnInfo.NOCASE)
    val correo: String,

    val rol: Rol = Rol.USUARIO,

    val contrasenaHash: String
)