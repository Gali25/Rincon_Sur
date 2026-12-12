package com.example.rinconsurapp.viewmodel

data class RegistroPersonalUiState(
    val nombre: String = "",
    val email: String = "",
    val contraseña: String = "",
    val confirmacion: String = "",
    val nombreError: String? = null,
    val emailError: String? = null,
    val contraseñaError: String? = null,
    val confirmacionError: String? = null,
    val cargando: Boolean = false,
    val puedeEnviar: Boolean = false,
    val exito: Boolean = false,
    val mensajeError: String? = null
)
