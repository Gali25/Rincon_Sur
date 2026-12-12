package com.example.rinconsurapp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModelosTest {

    @Test fun `hay 4 accesos`() = assertEquals(4, Accesos.lista.size)
    @Test fun `porId encuentra el acceso`() = assertEquals("Acceso 2", Accesos.porId(2)?.nombre)
    @Test fun `porId devuelve null si no existe`() = assertNull(Accesos.porId(99))

    @Test fun `etiqueta de transito`() = assertEquals("Tránsito", TipoFlujo.etiqueta(TipoFlujo.TRANSITO))
    @Test fun `etiqueta de compra`() = assertEquals("Compra", TipoFlujo.etiqueta(TipoFlujo.COMPRA))

    @Test fun `hay 5 rangos etarios`() = assertEquals(5, RangosEtarios.lista.size)

    @Test fun `descripcion de clima despejado`() = assertEquals("Despejado", descripcionClima(0))
    @Test fun `descripcion de clima parcialmente nublado`() = assertEquals("Parcialmente nublado", descripcionClima(2))
    @Test fun `descripcion de clima nublado`() = assertEquals("Nublado", descripcionClima(3))
    @Test fun `descripcion de clima niebla`() = assertEquals("Niebla", descripcionClima(45))
    @Test fun `descripcion de clima llovizna`() = assertEquals("Llovizna", descripcionClima(53))
    @Test fun `descripcion de clima lluvia`() = assertEquals("Lluvia", descripcionClima(63))
    @Test fun `descripcion de clima nieve`() = assertEquals("Nieve", descripcionClima(73))
    @Test fun `descripcion de clima chubascos`() = assertEquals("Chubascos", descripcionClima(81))
    @Test fun `descripcion de clima tormenta`() = assertEquals("Tormenta", descripcionClima(95))
    @Test fun `descripcion de clima desconocido`() = assertEquals("Sin clasificar", descripcionClima(1234))
}
