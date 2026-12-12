package com.example.rinconsurapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RegistroFlujoDto(
    val id: Long,
    val accesoId: Int,
    @SerializedName("tipoFlujo")
    val tipoFlujo: String,
    @SerializedName("rangoEtario")
    val rangoEtario: String,
    val timestamp: Long
)

data class RegistroFlujoRequestDto(
    val accesoId: Int,
    @SerializedName("tipoFlujo")
    val tipoFlujo: String,
    @SerializedName("rangoEtario")
    val rangoEtario: String
)
