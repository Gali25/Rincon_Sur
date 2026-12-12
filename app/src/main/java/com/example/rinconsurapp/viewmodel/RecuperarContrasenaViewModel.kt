package com.example.rinconsurapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rinconsurapp.di.ServiceLocator
import com.example.rinconsurapp.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Recuperación de contraseña en dos pasos: (1) pedir código con el email, (2) código + nueva contraseña. */
class RecuperarContrasenaViewModel(
    private val repository: UsuarioRepository = ServiceLocator.usuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperarContrasenaUiState())
    val estado: StateFlow<RecuperarContrasenaUiState> = _estado

    fun onEmailChange(valor: String) =
        _estado.update { it.copy(email = valor, emailError = validarEmail(valor), mensajeError = null) }

    fun onCodigoChange(valor: String) {
        val soloDigitos = valor.filter { it.isDigit() }.take(6)
        _estado.update { it.copy(codigo = soloDigitos, codigoError = validarCodigoRecuperacion(soloDigitos), mensajeError = null) }
    }

    fun onNuevaChange(valor: String) {
        _estado.update {
            it.copy(
                contraseñaNueva = valor,
                nuevaError = validarContraseña(valor),
                confirmacionError = if (it.confirmacion.isBlank()) null else validarConfirmacion(valor, it.confirmacion),
                mensajeError = null
            )
        }
    }

    fun onConfirmacionChange(valor: String) =
        _estado.update {
            it.copy(confirmacion = valor, confirmacionError = validarConfirmacion(it.contraseñaNueva, valor), mensajeError = null)
        }

    fun solicitarCodigo() {
        val s = _estado.value
        if (!s.puedeSolicitar) return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            val resultado = repository.solicitarRecuperacion(s.email.trim())
            resultado.onSuccess { r ->
                _estado.update { it.copy(cargando = false, paso = 2, codigoDemo = r.codigo) }
            }.onFailure { error ->
                _estado.update { it.copy(cargando = false, mensajeError = error.message ?: "No se pudo generar el código") }
            }
        }
    }

    fun restablecer() {
        val s = _estado.value
        if (!s.puedeRestablecer) return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            val resultado = repository.confirmarRecuperacion(s.email.trim(), s.codigo, s.contraseñaNueva)
            resultado.onSuccess {
                _estado.update { it.copy(cargando = false, exito = true) }
            }.onFailure { error ->
                _estado.update { it.copy(cargando = false, mensajeError = error.message ?: "No se pudo restablecer la contraseña") }
            }
        }
    }

    fun volverAlPaso1() =
        _estado.update { it.copy(paso = 1, codigo = "", codigoError = null, codigoDemo = null, mensajeError = null) }
}
