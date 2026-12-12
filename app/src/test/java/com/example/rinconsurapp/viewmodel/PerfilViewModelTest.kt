package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.data.remote.ApiException
import com.example.rinconsurapp.model.Rol
import com.example.rinconsurapp.model.Usuario
import com.example.rinconsurapp.repository.UsuarioRepository
import com.example.rinconsurapp.sesion.SesionManager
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

class PerfilViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>()
    private val sesion = SesionManager().apply {
        iniciar(Usuario("Ana Pérez", "ana@rinconsur.cl", "", id = 7, rol = Rol.SUPERVISOR))
    }
    private val vm = PerfilViewModel(repo, sesion)

    @Test
    fun `carga los datos del usuario con sesion`() {
        val s = vm.estado.value
        assertEquals("Ana Pérez", s.nombre)
        assertEquals("ana@rinconsur.cl", s.email)
        assertEquals(Rol.SUPERVISOR, s.rol)
    }

    @Test
    fun `nombre corto y email invalido muestran error`() {
        vm.onNombreChange("A")
        vm.onEmailChange("malo")

        assertEquals("Mínimo 3 caracteres", vm.estado.value.nombreError)
        assertEquals("Formato de email inválido", vm.estado.value.emailError)
        assertFalse(vm.estado.value.puedeGuardarPerfil)
    }

    @Test
    fun `guardar perfil actualiza la sesion y avisa`() {
        val actualizado = Usuario("Ana Nueva", "nueva@rinconsur.cl", "", id = 7, rol = Rol.SUPERVISOR)
        coEvery { repo.actualizarPerfil(7, "Ana Nueva", "nueva@rinconsur.cl") } returns Result.success(actualizado)
        vm.onNombreChange("Ana Nueva")
        vm.onEmailChange("nueva@rinconsur.cl")

        vm.guardarPerfil()

        assertEquals("Perfil actualizado", vm.estado.value.mensaje)
        assertEquals("Ana Nueva", sesion.usuario.value?.nombre)
    }

    @Test
    fun `si el servidor rechaza el perfil muestra su mensaje y no cambia la sesion`() {
        coEvery { repo.actualizarPerfil(any(), any(), any()) } returns Result.failure(ApiException("Ese email ya está registrado"))
        vm.onEmailChange("otro@rinconsur.cl")

        vm.guardarPerfil()

        assertEquals("Ese email ya está registrado", vm.estado.value.mensaje)
        assertEquals("ana@rinconsur.cl", sesion.usuario.value?.email)
    }

    @Test
    fun `cambiar contrasena exige coincidencia`() {
        vm.onActualChange("Vieja123")
        vm.onNuevaChange("Nueva123")
        vm.onConfirmacionChange("Otra123")

        assertEquals("Las contraseñas no coinciden", vm.estado.value.confirmacionError)
        assertFalse(vm.estado.value.puedeCambiarContraseña)
    }

    @Test
    fun `cambiar contrasena correcto limpia los campos`() {
        coEvery { repo.cambiarContrasena(7, "Vieja123", "Nueva123") } returns Result.success(Unit)
        vm.onActualChange("Vieja123")
        vm.onNuevaChange("Nueva123")
        vm.onConfirmacionChange("Nueva123")
        assertTrue(vm.estado.value.puedeCambiarContraseña)

        vm.cambiarContraseña()

        assertEquals("Contraseña actualizada", vm.estado.value.mensaje)
        assertEquals("", vm.estado.value.contraseñaActual)
        assertEquals("", vm.estado.value.contraseñaNueva)
    }

    @Test
    fun `contrasena actual incorrecta muestra el mensaje del servidor`() {
        coEvery { repo.cambiarContrasena(any(), any(), any()) } returns Result.failure(ApiException("La contraseña actual no es correcta"))
        vm.onActualChange("mala123")
        vm.onNuevaChange("Nueva123")
        vm.onConfirmacionChange("Nueva123")

        vm.cambiarContraseña()

        assertEquals("La contraseña actual no es correcta", vm.estado.value.mensaje)
    }

    @Test
    fun `mensajeMostrado limpia el aviso`() {
        coEvery { repo.cambiarContrasena(any(), any(), any()) } returns Result.success(Unit)
        vm.onActualChange("Vieja123")
        vm.onNuevaChange("Nueva123")
        vm.onConfirmacionChange("Nueva123")
        vm.cambiarContraseña()

        vm.mensajeMostrado()

        assertNull(vm.estado.value.mensaje)
        coVerify(exactly = 1) { repo.cambiarContrasena(7, "Vieja123", "Nueva123") }
    }
}
