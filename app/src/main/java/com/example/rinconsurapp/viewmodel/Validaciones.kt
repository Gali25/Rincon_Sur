package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.model.Accesos
import com.example.rinconsurapp.model.RangosEtarios

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun validarEmail(email: String): String? {
    if (email.isBlank()) return "El email es obligatorio"
    val ok = EMAIL_REGEX.matches(email.trim())
    return if (!ok) "Formato de email inválido" else null
}

fun validarContraseña(contraseña: String): String? {
    if (contraseña.isBlank()) return "La contraseña es obligatoria"
    if (contraseña.length < 6) return "Mínimo 6 caracteres"
    return null
}

fun validarAcceso(id: Int?): String? {
    if (id == null) return "Selecciona un acceso"
    if (Accesos.porId(id) == null) return "El acceso debe ser entre 1 y 4"
    return null
}

fun validarNombre(nombre: String): String? {
    if (nombre.isBlank()) return "El nombre es obligatorio"
    if (nombre.trim().length < 3) return "Mínimo 3 caracteres"
    return null
}

fun validarConfirmacion(contraseña: String, confirmacion: String): String? {
    if (confirmacion.isBlank()) return "Confirma la contraseña"
    if (contraseña != confirmacion) return "Las contraseñas no coinciden"
    return null
}

fun validarRangoEtario(rango: String?): String? {
    if (rango == null) return "Selecciona un rango etario"
    if (rango !in RangosEtarios.lista) return "Rango etario no válido"
    return null
}

fun validarCodigoRecuperacion(codigo: String): String? {
    if (codigo.isBlank()) return "El código es obligatorio"
    if (codigo.length != 6 || !codigo.all { it.isDigit() }) return "El código tiene 6 dígitos"
    return null
}

fun validarContraseñaActual(contraseña: String): String? =
    if (contraseña.isBlank()) "Ingresa tu contraseña actual" else null
