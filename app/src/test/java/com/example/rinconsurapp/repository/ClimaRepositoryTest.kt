package com.example.rinconsurapp.repository

import com.example.rinconsurapp.data.remote.ClimaApi
import com.example.rinconsurapp.data.remote.dto.ClimaActualDto
import com.example.rinconsurapp.data.remote.dto.ClimaResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ClimaRepositoryTest {

    private val api = mockk<ClimaApi>()
    private val repo = ClimaRepository(api)

    @Test
    fun `mapea la respuesta de la API externa`() = runTest {
        coEvery {
            api.clima(ClimaRepository.LATITUD_SANTIAGO, ClimaRepository.LONGITUD_SANTIAGO, true)
        } returns ClimaResponseDto(ClimaActualDto(temperature = 22.4, windspeed = 8.0, weathercode = 0))

        val clima = repo.obtenerClimaSantiago().getOrNull()

        assertEquals(22.4, clima?.temperaturaC ?: 0.0, 0.001)
        assertEquals(8.0, clima?.vientoKmh ?: 0.0, 0.001)
        assertEquals("Despejado", clima?.descripcion)
    }

    @Test
    fun `respuesta sin datos actuales es un fallo`() = runTest {
        coEvery { api.clima(any(), any(), any()) } returns ClimaResponseDto(null)

        val r = repo.obtenerClimaSantiago()

        assertTrue(r.isFailure)
        assertEquals("La API del clima no devolvió datos", r.exceptionOrNull()?.message)
    }

    @Test
    fun `sin internet es un fallo con mensaje amigable`() = runTest {
        coEvery { api.clima(any(), any(), any()) } throws IOException("sin red")

        val r = repo.obtenerClimaSantiago()

        assertTrue(r.exceptionOrNull()!!.message!!.startsWith("No se pudo conectar"))
    }
}
