package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.data.RegistroFlujoEntity
import com.example.rinconsurapp.data.remote.ApiException
import com.example.rinconsurapp.model.Clima
import com.example.rinconsurapp.model.TipoFlujo
import com.example.rinconsurapp.repository.ClimaRepository
import com.example.rinconsurapp.repository.FlujoRepository
import com.example.rinconsurapp.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RegistroFlujoViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<FlujoRepository>()
    private val climaRepo = mockk<ClimaRepository>()
    private val registros = MutableStateFlow<List<RegistroFlujoEntity>>(emptyList())

    private fun r(id: Long, tipo: String) = RegistroFlujoEntity(id, 1, tipo, "18-29", 1000L + id)

    @Before
    fun setUp() {
        every { repo.registros } returns registros
        coEvery { repo.sincronizar() } returns Result.success(Unit)
        coEvery { climaRepo.obtenerClimaSantiago() } returns Result.success(Clima(20.0, 5.0, "Despejado"))
    }

    private fun crearVm() = RegistroFlujoViewModel(repo, climaRepo)

    @Test
    fun `al iniciar sincroniza y carga el clima`() {
        val vm = crearVm()

        coVerify(exactly = 1) { repo.sincronizar() }
        assertEquals("Despejado", vm.estado.value.clima?.descripcion)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `los totales se calculan desde Room`() {
        val vm = crearVm()

        registros.value = listOf(r(1, TipoFlujo.TRANSITO), r(2, TipoFlujo.COMPRA), r(3, TipoFlujo.COMPRA))

        assertEquals(3, vm.estado.value.total)
        assertEquals(1, vm.estado.value.totalTransito)
        assertEquals(2, vm.estado.value.totalCompra)
    }

    @Test
    fun `si falla la sincronizacion se avisa con un mensaje`() {
        coEvery { repo.sincronizar() } returns Result.failure(ApiException("No se pudo conectar con el servidor"))

        val vm = crearVm()

        assertEquals("No se pudo conectar con el servidor", vm.estado.value.mensaje)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `si falla el clima solo se guarda el error y la app sigue`() {
        coEvery { climaRepo.obtenerClimaSantiago() } returns Result.failure(ApiException("sin internet"))

        val vm = crearVm()

        assertNull(vm.estado.value.clima)
        assertEquals("sin internet", vm.estado.value.climaError)
    }

    @Test
    fun `seleccionar acceso tipo y rango actualiza el estado`() {
        val vm = crearVm()

        vm.onAccesoChange(3)
        vm.onTipoFlujoChange(TipoFlujo.COMPRA)
        vm.onRangoChange("60+")

        assertEquals(3, vm.estado.value.accesoId)
        assertEquals(TipoFlujo.COMPRA, vm.estado.value.tipoFlujo)
        assertEquals("60+", vm.estado.value.rangoEtario)
    }

    @Test
    fun `registrar sin seleccion muestra errores y no llama al repositorio`() {
        val vm = crearVm()

        vm.registrar()

        assertNotNull(vm.estado.value.accesoError)
        assertNotNull(vm.estado.value.rangoError)
        assertEquals("Complete los campos obligatorios", vm.estado.value.mensaje)
        coVerify(exactly = 0) { repo.crear(any(), any(), any()) }
    }

    @Test
    fun `registrar exitoso limpia la seleccion y confirma`() {
        coEvery { repo.crear(2, TipoFlujo.COMPRA, "30-44") } returns Result.success(r(9, TipoFlujo.COMPRA))
        val vm = crearVm()
        vm.onAccesoChange(2)
        vm.onTipoFlujoChange(TipoFlujo.COMPRA)
        vm.onRangoChange("30-44")

        vm.registrar()

        assertEquals("Registro guardado exitosamente", vm.estado.value.mensaje)
        assertNull(vm.estado.value.accesoId)
        assertNull(vm.estado.value.rangoEtario)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `registrar con error conserva la seleccion y muestra el error`() {
        coEvery { repo.crear(any(), any(), any()) } returns Result.failure(ApiException("sin red"))
        val vm = crearVm()
        vm.onAccesoChange(1)
        vm.onRangoChange("18-29")

        vm.registrar()

        assertEquals("Error al guardar: sin red", vm.estado.value.mensaje)
        assertEquals(1, vm.estado.value.accesoId)
        assertEquals("18-29", vm.estado.value.rangoEtario)
    }

    @Test
    fun `actualizar exitoso confirma`() {
        coEvery { repo.actualizar(5, 2, TipoFlujo.COMPRA, "18-29") } returns Result.success(r(5, TipoFlujo.COMPRA))
        val vm = crearVm()

        vm.actualizar(5, 2, TipoFlujo.COMPRA, "18-29")

        assertEquals("Registro actualizado", vm.estado.value.mensaje)
    }

    @Test
    fun `actualizar con error lo informa`() {
        coEvery { repo.actualizar(any(), any(), any(), any()) } returns Result.failure(ApiException("falló"))
        val vm = crearVm()

        vm.actualizar(5, 2, TipoFlujo.COMPRA, "18-29")

        assertEquals("Error al actualizar: falló", vm.estado.value.mensaje)
    }

    @Test
    fun `actualizar con datos invalidos no llama al repositorio`() {
        val vm = crearVm()

        vm.actualizar(5, 99, TipoFlujo.COMPRA, "18-29")

        assertEquals("El acceso debe ser entre 1 y 4", vm.estado.value.mensaje)
        coVerify(exactly = 0) { repo.actualizar(any(), any(), any(), any()) }
    }

    @Test
    fun `actualizar con rango invalido no llama al repositorio`() {
        val vm = crearVm()

        vm.actualizar(5, 2, TipoFlujo.COMPRA, "100+")

        assertEquals("Rango etario no válido", vm.estado.value.mensaje)
        coVerify(exactly = 0) { repo.actualizar(any(), any(), any(), any()) }
    }

    @Test
    fun `eliminar exitoso confirma`() {
        coEvery { repo.eliminar(5) } returns Result.success(Unit)
        val vm = crearVm()

        vm.eliminar(5)

        assertEquals("Registro eliminado", vm.estado.value.mensaje)
        assertTrue(!vm.estado.value.cargando)
    }

    @Test
    fun `eliminar con error lo informa`() {
        coEvery { repo.eliminar(5) } returns Result.failure(ApiException("falló"))
        val vm = crearVm()

        vm.eliminar(5)

        assertEquals("Error al eliminar: falló", vm.estado.value.mensaje)
    }

    @Test
    fun `mensajeMostrado limpia el mensaje`() {
        coEvery { repo.eliminar(5) } returns Result.success(Unit)
        val vm = crearVm()
        vm.eliminar(5)

        vm.mensajeMostrado()

        assertNull(vm.estado.value.mensaje)
    }
}
