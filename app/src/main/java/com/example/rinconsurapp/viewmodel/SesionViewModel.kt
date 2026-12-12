package com.example.rinconsurapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.rinconsurapp.model.Usuario
import com.example.rinconsurapp.sesion.SesionManager
import kotlinx.coroutines.flow.StateFlow

/** Expone el usuario de la sesión activa (con su rol) a la navegación y a las pantallas. */
class SesionViewModel(
    private val sesion: SesionManager = SesionManager.global
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = sesion.usuario

    fun cerrarSesion() = sesion.cerrar()
}
