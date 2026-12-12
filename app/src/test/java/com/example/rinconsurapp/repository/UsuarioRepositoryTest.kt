package com.example.rinconsurapp.repository

import com.example.rinconsurapp.data.remote.UsuarioApi
import com.example.rinconsurapp.data.remote.dto.LoginRequestDto
import com.example.rinconsurapp.data.remote.dto.RegistroRequestDto
import com.example.rinconsurapp.data.remote.dto.UsuarioDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class UsuarioRepositoryTest {

    private val api = mockk<UsuarioApi>()
    private val repo = UsuarioRepository(api)

    @Test
    fun `login exitoso devuelve usuario sin contrasena`() = runTest {
        coEvery { api.login(LoginRequestDto("a@a.cl", "Clave123")) } returns UsuarioDto(1, "Ana", "a@a.cl")

        val r = repo.login("a@a.cl", "Clave123")

        assertTrue(r.isSuccess)
        assertEquals("Ana", r.getOrNull()?.nombre)
        assertEquals("a@a.cl", r.getOrNull()?.email)
        assertEquals("", r.getOrNull()?.contraseña)
    }

    @Test
    fun `login con credenciales invalidas devuelve mensaje del servidor`() = runTest {
        val cuerpo = """{"status":401,"mensaje":"Credenciales inválidas"}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { api.login(any()) } throws HttpException(Response.error<Any>(401, cuerpo))

        val r = repo.login("a@a.cl", "mala")

        assertTrue(r.isFailure)
        assertEquals("Credenciales inválidas", r.exceptionOrNull()?.message)
    }

    @Test
    fun `login sin conexion informa que no se pudo conectar`() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")

        val r = repo.login("a@a.cl", "Clave123")

        assertTrue(r.isFailure)
        assertTrue(r.exceptionOrNull()!!.message!!.startsWith("No se pudo conectar"))
    }

    @Test
    fun `registrar exitoso envia los datos y devuelve usuario`() = runTest {
        coEvery { api.registrar(RegistroRequestDto("Ana", "a@a.cl", "Clave123")) } returns UsuarioDto(2, "Ana", "a@a.cl")

        val r = repo.registrar("Ana", "a@a.cl", "Clave123")

        assertTrue(r.isSuccess)
        coVerify(exactly = 1) { api.registrar(RegistroRequestDto("Ana", "a@a.cl", "Clave123")) }
    }

    @Test
    fun `registrar con email duplicado devuelve mensaje del servidor`() = runTest {
        val cuerpo = """{"status":409,"mensaje":"Ese email ya está registrado"}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { api.registrar(any()) } throws HttpException(Response.error<Any>(409, cuerpo))

        val r = repo.registrar("Ana", "a@a.cl", "Clave123")

        assertEquals("Ese email ya está registrado", r.exceptionOrNull()?.message)
    }
}
