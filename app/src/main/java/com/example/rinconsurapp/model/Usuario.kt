package com.example.rinconsurapp.model

data class Usuario(
    val nombre: String,
    val email: String,
    val contraseña: String,
    val id: Long = 0L,
    val rol: Rol = Rol.OPERADOR
)

/** Resultado de "olvidé mi contraseña". Sin servidor de correo, el código llega en la respuesta (modo demostración). */
data class RecuperacionResultado(val mensaje: String, val codigo: String)
