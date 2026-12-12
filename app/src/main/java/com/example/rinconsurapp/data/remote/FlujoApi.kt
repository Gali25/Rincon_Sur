package com.example.rinconsurapp.data.remote

import com.example.rinconsurapp.data.remote.dto.RegistroFlujoDto
import com.example.rinconsurapp.data.remote.dto.RegistroFlujoRequestDto
import retrofit2.http.*

interface FlujoApi {
    @GET("api/flujos")
    suspend fun listar(@Query("accesoId") accesoId: Int? = null): List<RegistroFlujoDto>

    @POST("api/flujos")
    suspend fun crear(@Body request: RegistroFlujoRequestDto): RegistroFlujoDto

    @PUT("api/flujos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body request: RegistroFlujoRequestDto): RegistroFlujoDto

    @DELETE("api/flujos/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}
