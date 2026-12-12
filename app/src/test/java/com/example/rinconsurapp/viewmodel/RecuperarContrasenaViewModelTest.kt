package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.data.remote.ApiException
import com.example.rinconsurapp.model.RecuperacionResultado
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

class RecuperarContrasenaViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>()
    private val vm = RecuperarContrasenaViewModel(repo)

    private fun avanzarAlPaso2() {
        coEvery { repo.solicitarRecuperacion("ana@rinconsur.cl") } returns
                Result.success(RecuperacionResultado("ok", "123456"))
        vm.onEmailChange("ana@rinconsur.cl")
        vm.solicitarCodigo()
    }

    @Test
    fun `email invalido no permite pedir el codigo`() {
        vm.onEmailChange("malo")

        assertEquals("Formato de email inválido", vm.estado.value.emailError)
        assertFalse(vm.estado.value.puedeSolicitar)
    }

    @Test
    fun `pedir codigo avanza al paso 2 con el codigo de demostracion`() {
        avanzarAlPaso2()

        assertEquals(2, vm.estado.value.paso)
        assertEquals("123456", vm.estado.value.codigoDemo)
    }

    @Test
    fun `email inexistente muestra el error y se queda en el paso 1`() {
        coEvery { repo.solicitarRecuperacion(any()) } returns Result.failure(ApiException("No existe una cuenta con ese email"))
        vm.onEmailChange("nadie@rinconsur.cl")

        vm.solicitarCodigo()

        assertEquals(1, vm.estado.value.paso)
        assertEquals("No existe una cuenta con ese email", vm.estado.value.mensajeError)
    }

    @Test
    fun `el codigo solo acepta hasta 6 digitos`() {
        vm.onCodigoChange("12a3b4567")

        assertEquals("123456", vm.estado.value.codigo)
        assertNull(vm.estado.value.codigoError)
    }

    @Test
    fun `codigo incompleto muestra error`() {
        vm.onCodigoChange("123")

        assertEquals("El código tiene 6 dígitos", vm.estado.value.codigoError)
    }

    @Test
    fun `restablecer con datos validos termina con exito`() {
        avanzarAlPaso2()
        coEvery { repo.confirmarRecuperacion("ana@rinconsur.cl", "123456", "Nueva123") } returns Result.success(Unit)
        vm.onCodigoChange("123456")
        vm.onNuevaChange("Nueva123")
        vm.onConfirmacionChange("Nueva123")
        assertTrue(vm.estado.value.puedeRestablecer)

        vm.restablecer()

        assertTrue(vm.estado.value.exito)
    }

    @Test
    fun `codigo vencido muestra el mensaje del servidor`() {
        avanzarAlPaso2()
        coEvery { repo.confirmarRecuperacion(any(), any(), any()) } returns Result.failure(ApiException("Código inválido o vencido"))
        vm.onCodigoChange("000000")
        vm.onNuevaChange("Nueva123")
        vm.onConfirmacionChange("Nueva123")

        vm.restablecer()

        assertFalse(vm.estado.value.exito)
        assertEquals("Código inválido o vencido", vm.estado.value.mensajeError)
    }

    @Test
    fun `no restablece si las contrasenas no coinciden`() {
        avanzarAlPaso2()
        vm.onCodigoChange("123456")
        vm.onNuevaChange("Nueva123")
        vm.onConfirmacionChange("Distinta1")

        vm.restablecer()

        assertFalse(vm.estado.value.puedeRestablecer)
        coVerify(exactly = 0) { repo.confirmarRecuperacion(any(), any(), any()) }
    }

    @Test
    fun `volver al paso 1 limpia el codigo`() {
        avanzarAlPaso2()

        vm.volverAlPaso1()

        assertEquals(1, vm.estado.value.paso)
        assertNull(vm.estado.value.codigoDemo)
    }
}
