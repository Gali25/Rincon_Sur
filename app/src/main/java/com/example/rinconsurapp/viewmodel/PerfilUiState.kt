package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.model.Rol

data class PerfilUiState(
    val nombre: String = "",
    val email: String = "",
    val rol: Rol = Rol.OPERADOR,
    val nombreError: String? = null,
    val emailError: String? = null,
    val guardandoPerfil: Boolean = false,

    val contraseñaActual: String = "",
    val contraseñaNueva: String = "",
    val confirmacion: String = "",
    val actualError: String? = null,
    val nuevaError: String? = null,
    val confirmacionError: String? = null,
    val cambiandoContraseña: Boolean = false,

    val mensaje: String? = null
) {
    val puedeGuardarPerfil: Boolean
        get() = nombreError == null && emailError == null && nombre.isNotBlank() && email.isNotBlank() && !guardandoPerfil

    val puedeCambiarContraseña: Boolean
        get() = actualError == null && nuevaError == null && confirmacionError == null &&
                contraseñaActual.isNotBlank() && contraseñaNueva.isNotBlank() && confirmacion.isNotBlank() &&
                !cambiandoContraseña
}
