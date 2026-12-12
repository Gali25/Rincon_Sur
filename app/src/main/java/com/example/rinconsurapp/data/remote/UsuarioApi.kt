package com.example.rinconsurapp.data.remote

import com.example.rinconsurapp.data.remote.dto.*
import retrofit2.http.*

interface UsuarioApi {
    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequestDto): UsuarioDto

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body request: RegistroRequestDto): UsuarioDto

    @GET("api/usuarios")
    suspend fun listar(): List<UsuarioDto>

    @GET("api/usuarios/{id}")
    suspend fun obtener(@Path("id") id: Long): UsuarioDto

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body request: ActualizarUsuarioRequestDto): UsuarioDto

    @PUT("api/usuarios/{id}/contrasena")
    suspend fun cambiarContrasena(@Path("id") id: Long, @Body request: CambiarContrasenaRequestDto)

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Long,
        @Header("X-Usuario-Id") solicitanteId: Long,
        @Body request: CambiarRolRequestDto
    ): UsuarioDto

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long)

    @POST("api/usuarios/recuperar")
    suspend fun recuperar(@Body request: RecuperarRequestDto): RecuperacionDto

    @POST("api/usuarios/recuperar/confirmar")
    suspend fun confirmarRecuperacion(@Body request: ConfirmarRecuperacionRequestDto)
}
