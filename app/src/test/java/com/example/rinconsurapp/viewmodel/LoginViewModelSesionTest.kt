package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.data.remote.ApiException
import com.example.rinconsurapp.model.Rol
import com.example.rinconsurapp.model.Usuario
import com.example.rinconsurapp.repository.UsuarioRepository
import com.example.rinconsurapp.sesion.FakeAlmacen
import com.example.rinconsurapp.sesion.SesionManager
import com.example.rinconsurapp.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelSesionTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>()
    private val almacen = FakeAlmacen()
    private val sesion = SesionManager(almacen)
    private val vm = LoginViewModel(repo, sesion)

    private val ana = Usuario("Ana", "ana@rinconsur.cl", "", id = 7, rol = Rol.SUPERVISOR)

    @Test
    fun `login exitoso guarda la sesion con su rol`() {
        coEvery { repo.login("ana@rinconsur.cl", "Clave123") } returns Result.success(ana)
        vm.onEmailChange("ana@rinconsur.cl")
        vm.onContrasenaChange("Clave123")

        vm.iniciarSesion()

        assertTrue(vm.estado.value.exito)
        assertEquals(Rol.SUPERVISOR, sesion.usuario.value?.rol)
        assertEquals(ana, almacen.ultimo)
    }

    @Test
    fun `login fallido no crea sesion`() {
        coEvery { repo.login(any(), any()) } returns Result.failure(ApiException("Credenciales inválidas"))
        vm.onEmailChange("ana@rinconsur.cl")
        vm.onContrasenaChange("Clave123")

        vm.iniciarSesion()

        assertFalse(vm.estado.value.exito)
        assertNull(sesion.usuario.value)
    }

    @Test
    fun `huella sin usuario previo pide entrar primero con contrasena`() {
        assertFalse(vm.hayUsuarioParaHuella())

        vm.iniciarConHuella()

        assertFalse(vm.estado.value.exito)
        assertNotNull(vm.estado.value.mensajeError)
    }

    @Test
    fun `huella refresca el rol desde el servidor`() {
        almacen.ultimo = ana.copy(rol = Rol.OPERADOR)
        coEvery { repo.obtener(7) } returns Result.success(ana.copy(rol = Rol.ANALISTA))

        vm.iniciarConHuella()

        assertTrue(vm.estado.value.exito)
        assertEquals(Rol.ANALISTA, sesion.usuario.value?.rol)
    }

    @Test
    fun `huella sin conexion usa el ultimo rol conocido`() {
        almacen.ultimo = ana
        coEvery { repo.obtener(7) } returns Result.failure(ApiException("Sin conexión"))

        vm.iniciarConHuella()

        assertTrue(vm.estado.value.exito)
        assertEquals(Rol.SUPERVISOR, sesion.usuario.value?.rol)
    }
}
