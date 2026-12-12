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

class LoginViewModel(
    private val repository: UsuarioRepository = ServiceLocator.usuarioRepository,
    private val sesion: SesionManager = SesionManager.global
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado

    fun onEmailChange(valor: String) {
        _estado.update { it.copy(email = valor, emailError = validarEmail(valor), mensajeError = null) }
        recalcularPuedeEnviar()
    }

    fun onContrasenaChange(valor: String) {
        _estado.update { it.copy(contraseña = valor, contraseñaError = validarContraseña(valor), mensajeError = null) }
        recalcularPuedeEnviar()
    }

    private fun recalcularPuedeEnviar() {
        val s = _estado.value
        val puede = s.emailError == null && s.contraseñaError == null &&
                s.email.isNotBlank() && s.contraseña.isNotBlank()
        _estado.update { it.copy(puedeEnviar = puede) }
    }

    fun iniciarSesion() {
        val s = _estado.value
        if (!s.puedeEnviar || s.cargando) return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensajeError = null) }
            val resultado = repository.login(s.email.trim(), s.contraseña)
            _estado.update {
                if (resultado.isSuccess) {
                    resultado.getOrNull()?.let { usuario -> sesion.iniciar(usuario) }
                    it.copy(cargando = false, exito = true)
                } else {
                    it.copy(cargando = false,
                        mensajeError = resultado.exceptionOrNull()?.message ?: "Error al iniciar sesión")
                }
            }
        }
    }

    /** La huella solo reabre la sesión del último usuario que entró con contraseña en este teléfono. */
    fun hayUsuarioParaHuella(): Boolean = sesion.ultimoUsuario() != null

    fun iniciarConHuella() {
        val ultimo = sesion.ultimoUsuario()
        if (ultimo == null) {
            _estado.update {
                it.copy(mensajeError = "Inicia sesión con tu contraseña al menos una vez para usar la huella")
            }
            return
        }
        viewModelScope.launch {
            // Refresca el rol desde el servidor; si no hay conexión, usa el último rol conocido.
            val vigente = repository.obtener(ultimo.id).getOrNull() ?: ultimo
            sesion.iniciar(vigente)
            _estado.update { it.copy(exito = true, mensajeError = null) }
        }
    }

    fun limpiarFormulario() {
        _estado.value = LoginUiState()
    }
}
