package com.example.rinconsurapp.sesion

import com.example.rinconsurapp.model.Rol
import com.example.rinconsurapp.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FakeAlmacen(var ultimo: Usuario? = null) : SesionAlmacen {
    override fun leerUltimo(): Usuario? = ultimo
    override fun guardarUltimo(usuario: Usuario) { ultimo = usuario }
}

class SesionManagerTest {

    private val ana = Usuario("Ana", "ana@rinconsur.cl", "", id = 7, rol = Rol.SUPERVISOR)

    @Test
    fun `al inicio no hay sesion`() {
        assertNull(SesionManager().usuario.value)
    }

    @Test
    fun `iniciar guarda el usuario activo y lo recuerda`() {
        val almacen = FakeAlmacen()
        val sesion = SesionManager(almacen)

        sesion.iniciar(ana)

        assertEquals(ana, sesion.usuario.value)
        assertEquals(ana, almacen.ultimo)
    }

    @Test
    fun `cerrar limpia la sesion pero conserva el ultimo usuario para la huella`() {
        val almacen = FakeAlmacen()
        val sesion = SesionManager(almacen)
        sesion.iniciar(ana)

        sesion.cerrar()

        assertNull(sesion.usuario.value)
        assertEquals(ana, sesion.ultimoUsuario())
    }

    @Test
    fun `sin almacen no hay ultimo usuario`() {
        assertNull(SesionManager().ultimoUsuario())
    }
}
