package com.example.viajando.feature.cuentas.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "negocios",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["responsableId"]
        )
    ],
    indices = [Index(value = ["responsableId"])]
)
data class NegocioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val responsableId: Long,
    val ubicacion: String? = null,
    val descripcion: String? = null,
    val precioCentimos: Long? = null
)