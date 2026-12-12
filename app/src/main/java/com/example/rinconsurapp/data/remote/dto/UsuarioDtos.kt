package com.example.rinconsurapp.data.remote.dto

data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String? = null
)

data class LoginRequestDto(
    val email: String,
    val contrasena: String
)

data class RegistroRequestDto(
    val nombre: String,
    val email: String,
    val contrasena: String
)

data class ActualizarUsuarioRequestDto(
    val nombre: String,
    val email: String
)

data class CambiarContrasenaRequestDto(
    val actual: String,
    val nueva: String
)

data class CambiarRolRequestDto(
    val rol: String
)

data class RecuperarRequestDto(
    val email: String
)

data class ConfirmarRecuperacionRequestDto(
    val email: String,
    val codigo: String,
    val nuevaContrasena: String
)

data class RecuperacionDto(
    val mensaje: String,
    val codigo: String
)
