package com.example.rinconsurapp.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test fun `email vacio es obligatorio`() = assertEquals("El email es obligatorio", validarEmail("  "))
    @Test fun `email sin arroba es invalido`() = assertEquals("Formato de email inválido", validarEmail("abc.cl"))
    @Test fun `email sin dominio es invalido`() = assertEquals("Formato de email inválido", validarEmail("a@b"))
    @Test fun `email correcto no tiene error`() = assertNull(validarEmail("supervisor@rinconsur.cl"))
    @Test fun `email con espacios alrededor es valido`() = assertNull(validarEmail("  a@b.cl "))

    @Test fun `contrasena vacia es obligatoria`() = assertEquals("La contraseña es obligatoria", validarContraseña(""))
    @Test fun `contrasena corta es invalida`() = assertEquals("Mínimo 6 caracteres", validarContraseña("12345"))
    @Test fun `contrasena de 6 caracteres es valida`() = assertNull(validarContraseña("123456"))

    @Test fun `acceso nulo pide seleccionar`() = assertEquals("Selecciona un acceso", validarAcceso(null))
    @Test fun `acceso fuera de rango es invalido`() = assertEquals("El acceso debe ser entre 1 y 4", validarAcceso(7))
    @Test fun `acceso 1 a 4 es valido`() { (1..4).forEach { assertNull(validarAcceso(it)) } }

    @Test fun `nombre vacio es obligatorio`() = assertEquals("El nombre es obligatorio", validarNombre(" "))
    @Test fun `nombre corto es invalido`() = assertEquals("Mínimo 3 caracteres", validarNombre("Al"))
    @Test fun `nombre valido no tiene error`() = assertNull(validarNombre("Ana"))

    @Test fun `confirmacion vacia pide confirmar`() = assertEquals("Confirma la contraseña", validarConfirmacion("abc123", ""))
    @Test fun `confirmacion distinta no coincide`() = assertEquals("Las contraseñas no coinciden", validarConfirmacion("abc123", "abc124"))
    @Test fun `confirmacion igual es valida`() = assertNull(validarConfirmacion("abc123", "abc123"))

    @Test fun `rango nulo pide seleccionar`() = assertEquals("Selecciona un rango etario", validarRangoEtario(null))
    @Test fun `rango desconocido es invalido`() = assertEquals("Rango etario no válido", validarRangoEtario("100+"))
    @Test fun `rango conocido es valido`() = assertNull(validarRangoEtario("18-29"))
}
