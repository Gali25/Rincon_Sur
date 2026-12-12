package com.example.rinconsurapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registros_flujo")
data class RegistroFlujoEntity(
    @PrimaryKey
    val id: Long,
    val accesoId: Int,
    val tipoFlujo: String,
    val rangoEtario: String,
    val timestamp: Long
)
