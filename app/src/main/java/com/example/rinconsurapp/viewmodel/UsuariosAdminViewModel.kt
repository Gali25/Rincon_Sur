package com.example.rinconsurapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rinconsurapp.di.ServiceLocator
import com.example.rinconsurapp.model.Rol
import com.example.rinconsurapp.model.Usuario
import com.example.rinconsurapp.repository.UsuarioRepository
import com.example.rinconsurapp.sesion.SesionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Gestión de usuarios (solo ADMINISTRADOR): listar, cambiar rol y eliminar cuentas. */
class UsuariosAdminViewModel(
    private val repository: UsuarioRepository = ServiceLocator.usuarioRepository,
    private val sesion: SesionManager = SesionManager.global
) : ViewModel() {

    private val _estado = MutableStateFlow(UsuariosAdminUiState())
    val estado: StateFlow<UsuariosAdminUiState> = _estado

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            val resultado = repository.listar()
            _estado.update {
                resultado.fold(
                    onSuccess = { lista -> it.copy(cargando = false, usuarios = lista.sortedBy { u -> u.nombre.lowercase() }) },
                    onFailure = { e -> it.copy(cargando = false, mensaje = e.message ?: "No se pudo cargar la lista") }
                )
            }
        }
    }

    fun cambiarRol(usuario: Usuario, nuevoRol: Rol) {
        val admin = sesion.usuario.value ?: return
        if (usuario.rol == nuevoRol) return
        viewModelScope.launch {
            val resultado = repository.cambiarRol(admin.id, usuario.id, nuevoRol)
            resultado.onSuccess { actualizado ->
                // Si el admin se cambió el rol a sí mismo, la sesión debe reflejarlo.
                if (actualizado.id == admin.id) sesion.iniciar(actualizado)
                _estado.update { it.copy(mensaje = "Rol de ${actualizado.nombre}: ${actualizado.rol.etiqueta}") }
                cargar()
            }.onFailure { e ->
                _estado.update { it.copy(mensaje = e.message ?: "No se pudo cambiar el rol") }
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        val admin = sesion.usuario.value ?: return
        if (usuario.id == admin.id) {
            _estado.update { it.copy(mensaje = "No puedes eliminar tu propia cuenta") }
            return
        }
        viewModelScope.launch {
            val resultado = repository.eliminar(usuario.id)
            resultado.onSuccess {
                _estado.update { it.copy(mensaje = "Cuenta de ${usuario.nombre} eliminada") }
                cargar()
            }.onFailure { e ->
                _estado.update { it.copy(mensaje = e.message ?: "No se pudo eliminar la cuenta") }
            }
        }
    }

    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }
}
