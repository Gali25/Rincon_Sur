package com.example.rinconsurapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rinconsurapp.di.ServiceLocator
import com.example.rinconsurapp.repository.UsuarioRepository
import com.example.rinconsurapp.sesion.SesionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Modificación de perfil: datos personales y cambio de contraseña del usuario con sesión activa. */
class PerfilViewModel(
    private val repository: UsuarioRepository = ServiceLocator.usuarioRepository,
    private val sesion: SesionManager = SesionManager.global
) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado

    init {
        sesion.usuario.value?.let { u ->
            _estado.value = PerfilUiState(nombre = u.nombre, email = u.email, rol = u.rol)
        }
    }

    fun onNombreChange(valor: String) =
        _estado.update { it.copy(nombre = valor, nombreError = validarNombre(valor)) }

    fun onEmailChange(valor: String) =
        _estado.update { it.copy(email = valor, emailError = validarEmail(valor)) }

    fun onActualChange(valor: String) =
        _estado.update { it.copy(contraseñaActual = valor, actualError = validarContraseñaActual(valor)) }

    fun onNuevaChange(valor: String) {
        _estado.update {
            it.copy(
                contraseñaNueva = valor,
                nuevaError = validarContraseña(valor),
                confirmacionError = if (it.confirmacion.isBlank()) null else validarConfirmacion(valor, it.confirmacion)
            )
        }
    }

    fun onConfirmacionChange(valor: String) =
        _estado.update { it.copy(confirmacion = valor, confirmacionError = validarConfirmacion(it.contraseñaNueva, valor)) }

    fun guardarPerfil() {
        val s = _estado.value
        val actual = sesion.usuario.value ?: return
        if (!s.puedeGuardarPerfil) return
        viewModelScope.launch {
            _estado.update { it.copy(guardandoPerfil = true) }
            val resultado = repository.actualizarPerfil(actual.id, s.nombre.trim(), s.email.trim())
            resultado.onSuccess { actualizado ->
                sesion.iniciar(actualizado)
                _estado.update {
                    it.copy(guardandoPerfil = false, rol = actualizado.rol, mensaje = "Perfil actualizado")
                }
            }.onFailure { error ->
                _estado.update {
                    it.copy(guardandoPerfil = false, mensaje = error.message ?: "No se pudo actualizar el perfil")
                }
            }
        }
    }

    fun cambiarContraseña() {
        val s = _estado.value
        val actual = sesion.usuario.value ?: return
        if (!s.puedeCambiarContraseña) return
        viewModelScope.launch {
            _estado.update { it.copy(cambiandoContraseña = true) }
            val resultado = repository.cambiarContrasena(actual.id, s.contraseñaActual, s.contraseñaNueva)
            resultado.onSuccess {
                _estado.update {
                    it.copy(
                        cambiandoContraseña = false,
                        contraseñaActual = "", contraseñaNueva = "", confirmacion = "",
                        actualError = null, nuevaError = null, confirmacionError = null,
                        mensaje = "Contraseña actualizada"
                    )
                }
            }.onFailure { error ->
                _estado.update {
                    it.copy(cambiandoContraseña = false, mensaje = error.message ?: "No se pudo cambiar la contraseña")
                }
            }
        }
    }

    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }
}
