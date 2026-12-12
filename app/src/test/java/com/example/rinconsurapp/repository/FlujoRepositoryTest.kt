package com.example.rinconsurapp.repository

import com.example.rinconsurapp.data.RegistroFlujoDao
import com.example.rinconsurapp.data.RegistroFlujoEntity
import com.example.rinconsurapp.data.remote.FlujoApi
import com.example.rinconsurapp.data.remote.dto.RegistroFlujoDto
import com.example.rinconsurapp.data.remote.dto.RegistroFlujoRequestDto
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class FlujoRepositoryTest {

    private val api = mockk<FlujoApi>()
    private val dao = mockk<RegistroFlujoDao>()
    private val repo = FlujoRepository(api, dao)

    private val dto = RegistroFlujoDto(5, 2, "COMPRA", "18-29", 1000L)
    private val entidad = RegistroFlujoEntity(5, 2, "COMPRA", "18-29", 1000L)

    @Test
    fun `registros expone el flujo de Room`() = runTest {
        every { dao.obtenerTodos() } returns flowOf(listOf(entidad))

        assertEquals(listOf(entidad), repo.registros.first())
    }

    @Test
    fun `sincronizar reemplaza la copia local con lo del servidor`() = runTest {
        coEvery { api.listar() } returns listOf(dto)
        val guardados = slot<List<RegistroFlujoEntity>>()
        coEvery { dao.reemplazarTodos(capture(guardados)) } just Runs

        val r = repo.sincronizar()

        assertTrue(r.isSuccess)
        assertEquals(listOf(entidad), guardados.captured)
    }

    @Test
    fun `sincronizar sin conexion falla y no toca Room`() = runTest {
        coEvery { api.listar() } throws IOException("sin red")

        val r = repo.sincronizar()

        assertTrue(r.isFailure)
        assertTrue(r.exceptionOrNull()!!.message!!.startsWith("No se pudo conectar"))
        coVerify(exactly = 0) { dao.reemplazarTodos(any()) }
    }

    @Test
    fun `crear guarda en servidor y luego en Room con el id del servidor`() = runTest {
        coEvery { api.crear(RegistroFlujoRequestDto(2, "COMPRA", "18-29")) } returns dto
        coEvery { dao.insertar(entidad) } just Runs

        val r = repo.crear(2, "COMPRA", "18-29")

        assertEquals(entidad, r.getOrNull())
        coVerify(exactly = 1) { dao.insertar(entidad) }
    }

    @Test
    fun `crear con error del servidor no guarda en Room`() = runTest {
        coEvery { api.crear(any()) } throws IOException("sin red")

        val r = repo.crear(2, "COMPRA", "18-29")

        assertTrue(r.isFailure)
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `actualizar envia PUT y actualiza Room`() = runTest {
        val modificado = dto.copy(tipoFlujo = "TRANSITO")
        coEvery { api.actualizar(5, RegistroFlujoRequestDto(2, "TRANSITO", "18-29")) } returns modificado
        coEvery { dao.insertar(any()) } just Runs

        val r = repo.actualizar(5, 2, "TRANSITO", "18-29")

        assertEquals("TRANSITO", r.getOrNull()?.tipoFlujo)
        coVerify { dao.insertar(entidad.copy(tipoFlujo = "TRANSITO")) }
    }

    @Test
    fun `actualizar con error no toca Room`() = runTest {
        coEvery { api.actualizar(any(), any()) } throws IOException("sin red")

        assertTrue(repo.actualizar(5, 2, "COMPRA", "18-29").isFailure)
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `eliminar borra en servidor y en Room`() = runTest {
        coEvery { api.eliminar(5) } just Runs
        coEvery { dao.eliminarPorId(5) } just Runs

        val r = repo.eliminar(5)

        assertTrue(r.isSuccess)
        coVerify(exactly = 1) { api.eliminar(5) }
        coVerify(exactly = 1) { dao.eliminarPorId(5) }
    }

    @Test
    fun `eliminar con error del servidor conserva el registro local`() = runTest {
        coEvery { api.eliminar(5) } throws IOException("sin red")

        assertTrue(repo.eliminar(5).isFailure)
        coVerify(exactly = 0) { dao.eliminarPorId(any()) }
    }
}
