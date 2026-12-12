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

class RegistroPersonalViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>()
    private val vm = RegistroPersonalViewModel(repo)

    private fun llenarFormularioValido() {
        vm.onNombreChange("Ana Pérez")
        vm.onEmailChange("ana@rinconsur.cl")
        vm.onContrasenaChange("Clave123")
        vm.onConfirmacionChange("Clave123")
    }

    @Test
    fun `nombre corto muestra error`() {
        vm.onNombreChange("Al")
        assertEquals("Mínimo 3 caracteres", vm.estado.value.nombreError)
    }

    @Test
    fun `email invalido muestra error`() {
        vm.onEmailChange("x")
        assertEquals("Formato de email inválido", vm.estado.value.emailError)
    }

    @Test
    fun `confirmacion distinta muestra error`() {
        vm.onContrasenaChange("Clave123")
        vm.onConfirmacionChange("otra")
        assertEquals("Las contraseñas no coinciden", vm.estado.value.confirmacionError)
    }

    @Test
    fun `cambiar contrasena revalida la confirmacion ya escrita`() {
        vm.onContrasenaChange("Clave123")
        vm.onConfirmacionChange("Clave123")
        vm.onContrasenaChange("Clave999")
        assertEquals("Las contraseñas no coinciden", vm.estado.value.confirmacionError)
    }

    @Test
    fun `cambiar contrasena sin confirmacion no muestra error de confirmacion`() {
        vm.onContrasenaChange("Clave123")
        assertNull(vm.estado.value.confirmacionError)
    }

    @Test
    fun `formulario completo habilita enviar`() {
        llenarFormularioValido()
        assertTrue(vm.estado.value.puedeEnviar)
    }

    @Test
    fun `registrar con formulario incompleto no llama al repositorio`() {
        vm.registrar()
        coVerify(exactly = 0) { repo.registrar(any(), any(), any()) }
    }

    @Test
    fun `registro exitoso marca exito`() {
        coEvery { repo.registrar("Ana Pérez", "ana@rinconsur.cl", "Clave123") } returns
                Result.success(Usuario("Ana Pérez", "ana@rinconsur.cl", ""))
        llenarFormularioValido()

        vm.registrar()

        assertTrue(vm.estado.value.exito)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `registro con email duplicado muestra el error del servidor`() {
        coEvery { repo.registrar(any(), any(), any()) } returns
                Result.failure(ApiException("Ese email ya está registrado"))
        llenarFormularioValido()

        vm.registrar()

        assertFalse(vm.estado.value.exito)
        assertEquals("Ese email ya está registrado", vm.estado.value.mensajeError)
    }

    @Test
    fun `limpiarFormulario deja el estado inicial`() {
        llenarFormularioValido()
        vm.limpiarFormulario()
        assertEquals(RegistroPersonalUiState(), vm.estado.value)
    }
}
