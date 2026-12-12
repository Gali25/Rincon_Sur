package com.example.rinconsurapp.data.remote

import com.example.rinconsurapp.data.remote.dto.ClimaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApi {
    @GET("v1/forecast")
    suspend fun clima(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean
    ): ClimaResponseDto
}
