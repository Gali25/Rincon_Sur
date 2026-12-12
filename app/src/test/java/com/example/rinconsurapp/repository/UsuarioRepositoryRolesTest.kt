package com.example.rinconsurapp.repository

import com.example.rinconsurapp.data.remote.UsuarioApi
import com.example.rinconsurapp.data.remote.dto.CambiarContrasenaRequestDto
import com.example.rinconsurapp.data.remote.dto.CambiarRolRequestDto
import com.example.rinconsurapp.data.remote.dto.ConfirmarRecuperacionRequestDto
import com.example.rinconsurapp.data.remote.dto.RecuperacionDto
import com.example.rinconsurapp.data.remote.dto.RecuperarRequestDto
import com.example.rinconsurapp.data.remote.dto.UsuarioDto
import com.example.rinconsurapp.model.Rol
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class UsuarioRepositoryRolesTest {

    private val api = mockk<UsuarioApi>()
    private val repo = UsuarioRepository(api)

    @Test
    fun `login traduce el rol del servidor`() = runTest {
        coEvery { api.login(any()) } returns UsuarioDto(1, "Admin", "admin@rinconsur.cl", "ADMINISTRADOR")

        val r = repo.login("admin@rinconsur.cl", "Admin123!")

        assertEquals(Rol.ADMINISTRADOR, r.getOrNull()?.rol)
        assertEquals(1L, r.getOrNull()?.id)
    }

    @Test
    fun `si el servidor no envia rol se asume operador`() = runTest {
        coEvery { api.login(any()) } returns UsuarioDto(2, "Ana", "ana@rinconsur.cl")

        assertEquals(Rol.OPERADOR, repo.login("ana@rinconsur.cl", "Clave123").getOrNull()?.rol)
    }

    @Test
    fun `listar convierte todos los usuarios`() = runTest {
        coEvery { api.listar() } returns listOf(
            UsuarioDto(1, "A", "a@a.cl", "ANALISTA"),
            UsuarioDto(2, "B", "b@a.cl", "SUPERVISOR")
        )

        val lista = repo.listar().getOrNull()

        assertEquals(listOf(Rol.ANALISTA, Rol.SUPERVISOR), lista?.map { it.rol })
    }

    @Test
    fun `cambiarRol envia quien lo solicita y el rol elegido`() = runTest {
        coEvery { api.cambiarRol(2, 1, CambiarRolRequestDto("ANALISTA")) } returns UsuarioDto(2, "B", "b@a.cl", "ANALISTA")

        val r = repo.cambiarRol(solicitanteId = 1, id = 2, rol = Rol.ANALISTA)

        assertEquals(Rol.ANALISTA, r.getOrNull()?.rol)
        coVerify { api.cambiarRol(2, 1, CambiarRolRequestDto("ANALISTA")) }
    }

    @Test
    fun `cambiarContrasena envia actual y nueva`() = runTest {
        coEvery { api.cambiarContrasena(1, CambiarContrasenaRequestDto("Vieja123", "Nueva123")) } returns Unit

        assertTrue(repo.cambiarContrasena(1, "Vieja123", "Nueva123").isSuccess)
    }

    @Test
    fun `solicitarRecuperacion devuelve el codigo`() = runTest {
        coEvery { api.recuperar(RecuperarRequestDto("a@a.cl")) } returns RecuperacionDto("ok", "123456")

        val r = repo.solicitarRecuperacion("a@a.cl")

        assertEquals("123456", r.getOrNull()?.codigo)
    }

    @Test
    fun `confirmarRecuperacion con error de red devuelve mensaje amigable`() = runTest {
        coEvery { api.confirmarRecuperacion(ConfirmarRecuperacionRequestDto("a@a.cl", "123456", "Nueva123")) } throws IOException()

        val r = repo.confirmarRecuperacion("a@a.cl", "123456", "Nueva123")

        assertTrue(r.isFailure)
        assertTrue(r.exceptionOrNull()?.message!!.contains("No se pudo conectar"))
    }

    @Test
    fun `eliminar devuelve exito`() = runTest {
        coEvery { api.eliminar(5) } returns Unit

        assertTrue(repo.eliminar(5).isSuccess)
    }
}
