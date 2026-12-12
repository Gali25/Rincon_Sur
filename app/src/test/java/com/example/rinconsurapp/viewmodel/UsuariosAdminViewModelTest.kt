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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class UsuariosAdminViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>()
    private val admin = Usuario("Zoe Admin", "admin@rinconsur.cl", "", id = 1, rol = Rol.ADMINISTRADOR)
    private val operador = Usuario("Beto Operador", "op@rinconsur.cl", "", id = 3, rol = Rol.OPERADOR)
    private val sesion = SesionManager().apply { iniciar(admin) }

    private fun crearVm(): UsuariosAdminViewModel {
        coEvery { repo.listar() } returns Result.success(listOf(admin, operador))
        return UsuariosAdminViewModel(repo, sesion)
    }

    @Test
    fun `al abrir carga la lista ordenada por nombre`() {
        val vm = crearVm()

        assertEquals(listOf("Beto Operador", "Zoe Admin"), vm.estado.value.usuarios.map { it.nombre })
    }

    @Test
    fun `si no puede cargar muestra el error`() {
        coEvery { repo.listar() } returns Result.failure(ApiException("Sin conexión"))

        val vm = UsuariosAdminViewModel(repo, sesion)

        assertEquals("Sin conexión", vm.estado.value.mensaje)
    }

    @Test
    fun `cambiar rol llama al servidor con el id del administrador`() {
        val vm = crearVm()
        coEvery { repo.cambiarRol(1, 3, Rol.ANALISTA) } returns Result.success(operador.copy(rol = Rol.ANALISTA))

        vm.cambiarRol(operador, Rol.ANALISTA)

        coVerify { repo.cambiarRol(1, 3, Rol.ANALISTA) }
        assertTrue(vm.estado.value.mensaje!!.contains("Analista"))
    }

    @Test
    fun `elegir el mismo rol no hace nada`() {
        val vm = crearVm()

        vm.cambiarRol(operador, Rol.OPERADOR)

        coVerify(exactly = 0) { repo.cambiarRol(any(), any(), any()) }
    }

    @Test
    fun `si el servidor lo rechaza muestra su mensaje`() {
        val vm = crearVm()
        coEvery { repo.cambiarRol(any(), any(), any()) } returns Result.failure(ApiException("Debe existir al menos un administrador"))

        vm.cambiarRol(admin, Rol.OPERADOR)

        assertEquals("Debe existir al menos un administrador", vm.estado.value.mensaje)
    }

    @Test
    fun `un administrador no puede eliminar su propia cuenta`() {
        val vm = crearVm()

        vm.eliminar(admin)

        assertEquals("No puedes eliminar tu propia cuenta", vm.estado.value.mensaje)
        coVerify(exactly = 0) { repo.eliminar(any()) }
    }

    @Test
    fun `eliminar otra cuenta recarga la lista`() {
        val vm = crearVm()
        coEvery { repo.eliminar(3) } returns Result.success(Unit)

        vm.eliminar(operador)

        coVerify { repo.eliminar(3) }
        assertTrue(vm.estado.value.mensaje!!.contains("eliminada"))
    }
}
