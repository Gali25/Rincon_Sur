package com.example.rinconsurapp.viewmodel

data class RecuperarContrasenaUiState(
    /** 1 = pedir código, 2 = ingresar código y nueva contraseña. */
    val paso: Int = 1,
    val email: String = "",
    val emailError: String? = null,
    val codigo: String = "",
    val codigoError: String? = null,
    val contraseñaNueva: String = "",
    val nuevaError: String? = null,
    val confirmacion: String = "",
    val confirmacionError: String? = null,
    /** Código mostrado en pantalla (modo demostración: no hay servidor de correo). */
    val codigoDemo: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val exito: Boolean = false
) {
    val puedeSolicitar: Boolean get() = emailError == null && email.isNotBlank() && !cargando

    val puedeRestablecer: Boolean
        get() = codigoError == null && nuevaError == null && confirmacionError == null &&
                codigo.isNotBlank() && contraseñaNueva.isNotBlank() && confirmacion.isNotBlank() && !cargando
}
