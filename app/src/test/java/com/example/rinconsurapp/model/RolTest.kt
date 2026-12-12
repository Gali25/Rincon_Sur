package com.example.rinconsurapp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolTest {

    @Test
    fun `administrador tiene todos los privilegios`() {
        val r = Rol.ADMINISTRADOR
        assertTrue(r.puedeRegistrarFlujo)
        assertTrue(r.puedeVerEstadisticas)
        assertTrue(r.puedeEditarRegistros)
        assertTrue(r.puedeExportarReportes)
        assertTrue(r.puedeGestionarUsuarios)
    }

    @Test
    fun `supervisor edita y exporta pero no gestiona usuarios`() {
        val r = Rol.SUPERVISOR
        assertTrue(r.puedeRegistrarFlujo)
        assertTrue(r.puedeEditarRegistros)
        assertTrue(r.puedeExportarReportes)
        assertFalse(r.puedeGestionarUsuarios)
    }

    @Test
    fun `operador solo registra flujo`() {
        val r = Rol.OPERADOR
        assertTrue(r.puedeRegistrarFlujo)
        assertFalse(r.puedeVerEstadisticas)
        assertFalse(r.puedeEditarRegistros)
        assertFalse(r.puedeExportarReportes)
        assertFalse(r.puedeGestionarUsuarios)
    }

    @Test
    fun `analista es de solo lectura y puede exportar`() {
        val r = Rol.ANALISTA
        assertFalse(r.puedeRegistrarFlujo)
        assertTrue(r.puedeVerEstadisticas)
        assertFalse(r.puedeEditarRegistros)
        assertTrue(r.puedeExportarReportes)
        assertFalse(r.puedeGestionarUsuarios)
    }

    @Test
    fun `los cuatro roles tienen privilegios distintos`() {
        val perfiles = Rol.values().map {
            listOf(it.puedeRegistrarFlujo, it.puedeVerEstadisticas, it.puedeEditarRegistros,
                it.puedeExportarReportes, it.puedeGestionarUsuarios)
        }
        assertEquals(4, perfiles.toSet().size)
    }

    @Test
    fun `desde convierte el texto del servidor`() {
        assertEquals(Rol.ADMINISTRADOR, Rol.desde("ADMINISTRADOR"))
        assertEquals(Rol.ANALISTA, Rol.desde("analista"))
    }

    @Test
    fun `desde asume operador si el texto es nulo o desconocido`() {
        assertEquals(Rol.OPERADOR, Rol.desde(null))
        assertEquals(Rol.OPERADOR, Rol.desde("JEFE"))
    }
}
