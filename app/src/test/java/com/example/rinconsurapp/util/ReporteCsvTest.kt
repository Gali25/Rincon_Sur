package com.example.rinconsurapp.util

import com.example.rinconsurapp.data.RegistroFlujoEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReporteCsvTest {

    @Test
    fun `sin registros solo trae el encabezado`() {
        assertEquals("id,acceso,tipo_flujo,rango_etario,fecha\n", ReporteCsv.construir(emptyList()))
    }

    @Test
    fun `cada registro genera una fila con acceso y tipo legibles`() {
        val registros = listOf(
            RegistroFlujoEntity(id = 1, accesoId = 1, tipoFlujo = "TRANSITO", rangoEtario = "18-29", timestamp = 0L),
            RegistroFlujoEntity(id = 2, accesoId = 4, tipoFlujo = "COMPRA", rangoEtario = "60+", timestamp = 0L)
        )

        val lineas = ReporteCsv.construir(registros).trim().lines()

        assertEquals(3, lineas.size)
        assertTrue(lineas[1].startsWith("1,Acceso 1,Tránsito,18-29,"))
        assertTrue(lineas[2].startsWith("2,Acceso 4,Compra,60+,"))
    }

    @Test
    fun `un acceso desconocido se muestra con su numero`() {
        val csv = ReporteCsv.construir(
            listOf(RegistroFlujoEntity(id = 9, accesoId = 77, tipoFlujo = "COMPRA", rangoEtario = "30-44", timestamp = 0L))
        )
        assertTrue(csv.contains("9,Acceso 77,Compra,30-44,"))
    }

    @Test
    fun `escapar entrecomilla textos con coma o comillas`() {
        assertEquals("simple", ReporteCsv.escapar("simple"))
        assertEquals("\"a,b\"", ReporteCsv.escapar("a,b"))
        assertEquals("\"dijo \"\"hola\"\"\"", ReporteCsv.escapar("dijo \"hola\""))
    }
}
