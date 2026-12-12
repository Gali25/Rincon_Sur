package com.example.rinconsurapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ClimaResponseDto(
    @SerializedName("current_weather")
    val actual: ClimaActualDto?
)

data class ClimaActualDto(
    val temperature: Double,
    val windspeed: Double,
    val weathercode: Int
)
