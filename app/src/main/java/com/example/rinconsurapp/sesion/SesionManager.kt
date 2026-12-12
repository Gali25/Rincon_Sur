package com.example.rinconsurapp.sesion

import com.example.rinconsurapp.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Dónde se recuerda el último usuario que inició sesión (para entrar con huella). Nunca guarda contraseñas. */
interface SesionAlmacen {
    fun leerUltimo(): Usuario?
    fun guardarUltimo(usuario: Usuario)
}

/**
 * Estado de la sesión activa. Es independiente de Android para poder probarlo en JVM:
 * el almacenamiento persistente se conecta al iniciar la app (ver ServiceLocator.init).
 */
class SesionManager(var almacen: SesionAlmacen? = null) {

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    fun iniciar(usuario: Usuario) {
        _usuario.value = usuario
        almacen?.guardarUltimo(usuario)
    }

    fun cerrar() {
        _usuario.value = null
    }

    fun ultimoUsuario(): Usuario? = almacen?.leerUltimo()

    companion object {
        val global = SesionManager()
    }
}
