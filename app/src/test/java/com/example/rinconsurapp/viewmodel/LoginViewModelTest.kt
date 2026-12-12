package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.data.remote.ApiException
import com.example.rinconsurapp.model.Usuario
import com.example.rinconsurapp.repository.UsuarioRepository
import com.example.rinconsurapp.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>()
    private val vm = LoginViewModel(repo)

    @Test
    fun `estado inicial no permite enviar`() {
        assertFalse(vm.estado.value.puedeEnviar)
    }

    @Test
    fun `email invalido muestra error`() {
        vm.onEmailChange("malo")
        assertEquals("Formato de email inválido", vm.estado.value.emailError)
    }

    @Test
    fun `contrasena corta muestra error`() {
        vm.onContrasenaChange("123")
        assertEquals("Mínimo 6 caracteres", vm.estado.value.contraseñaError)
    }

    @Test
    fun `datos validos habilitan el boton`() {
        vm.onEmailChange("a@a.cl")
        vm.onContrasenaChange("Clave123")
        assertTrue(vm.estado.value.puedeEnviar)
    }

    @Test
    fun `iniciarSesion sin datos validos no llama al repositorio`() {
        vm.iniciarSesion()
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    @Test
    fun `login exitoso marca exito`() {
        coEvery { repo.login("a@a.cl", "Clave123") } returns Result.success(Usuario("Ana", "a@a.cl", ""))
        vm.onEmailChange("a@a.cl")
        vm.onContrasenaChange("Clave123")

        vm.iniciarSesion()

        assertTrue(vm.estado.value.exito)
        assertFalse(vm.estado.value.cargando)
        assertNull(vm.estado.value.mensajeError)
    }

    @Test
    fun `login fallido muestra el mensaje del servidor`() {
        coEvery { repo.login(any(), any()) } returns Result.failure(ApiException("Credenciales inválidas"))
        vm.onEmailChange("a@a.cl")
        vm.onContrasenaChange("Clave123")

        vm.iniciarSesion()

        assertFalse(vm.estado.value.exito)
        assertEquals("Credenciales inválidas", vm.estado.value.mensajeError)
    }

    @Test
    fun `escribir despues de un error limpia el mensaje`() {
        coEvery { repo.login(any(), any()) } returns Result.failure(ApiException("Credenciales inválidas"))
        vm.onEmailChange("a@a.cl")
        vm.onContrasenaChange("Clave123")
        vm.iniciarSesion()

        vm.onContrasenaChange("Clave1234")

        assertNull(vm.estado.value.mensajeError)
    }

    @Test
    fun `limpiarFormulario deja el estado inicial`() {
        vm.onEmailChange("a@a.cl")
        vm.limpiarFormulario()
        assertEquals(LoginUiState(), vm.estado.value)
    }
}
