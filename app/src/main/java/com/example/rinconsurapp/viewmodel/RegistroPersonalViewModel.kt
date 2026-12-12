package com.example.rinconsurapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rinconsurapp.di.ServiceLocator
import com.example.rinconsurapp.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroPersonalViewModel(
    private val repository: UsuarioRepository = ServiceLocator.usuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroPersonalUiState())
    val estado: StateFlow<RegistroPersonalUiState> = _estado

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, nombreError = validarNombre(valor), mensajeError = null) }
        recalcularPuedeEnviar()
    }

    fun onEmailChange(valor: String) {
        _estado.update { it.copy(email = valor, emailError = validarEmail(valor), mensajeError = null) }
        recalcularPuedeEnviar()
    }

    fun onContrasenaChange(valor: String) {
        _estado.update {
            it.copy(
                contraseña = valor,
                contraseñaError = validarContraseña(valor),
                confirmacionError = if (it.confirmacion.isBlank()) null
                else validarConfirmacion(valor, it.confirmacion),
                mensajeError = null
            )
        }
        recalcularPuedeEnviar()
    }

    fun onConfirmacionChange(valor: String) {
        _estado.update {
            it.copy(
                confirmacion = valor,
                confirmacionError = validarConfirmacion(it.contraseña, valor),
                mensajeError = null
            )
        }
        recalcularPuedeEnviar()
    }

    private fun recalcularPuedeEnviar() {
        val s = _estado.value
        val puede = s.nombreError == null && s.emailError == null &&
                s.contraseñaError == null && s.confirmacionError == null &&
                s.nombre.isNotBlank() && s.email.isNotBlank() &&
                s.contraseña.isNotBlank() && s.confirmacion.isNotBlank()
        _estado.update { it.copy(puedeEnviar = puede) }
    }

    fun registrar() {
        val s = _estado.value
        if (!s.puedeEnviar || s.cargando) return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            val resultado = repository.registrar(s.nombre.trim(), s.email.trim(), s.contraseña)
            _estado.update {
                if (resultado.isSuccess) {
                    it.copy(cargando = false, exito = true)
                } else {
                    it.copy(
                        cargando = false,
                        mensajeError = resultado.exceptionOrNull()?.message ?: "Error al registrar"
                    )
                }
            }
        }
    }

    fun limpiarFormulario() {
        _estado.value = RegistroPersonalUiState()
    }
}
