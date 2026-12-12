package com.example.rinconsurapp.repository

import com.example.rinconsurapp.data.RegistroFlujoDao
import com.example.rinconsurapp.data.RegistroFlujoEntity
import com.example.rinconsurapp.data.remote.FlujoApi
import com.example.rinconsurapp.data.remote.dto.RegistroFlujoDto
import com.example.rinconsurapp.data.remote.dto.RegistroFlujoRequestDto
import com.example.rinconsurapp.data.remote.llamadaSegura
import kotlinx.coroutines.flow.Flow

/**
 * CRUD de registros de flujo.
 * flujo-service es la fuente de verdad; Room guarda una copia local para mostrar datos al instante
 * y para que la pantalla siga funcionando si el servidor está apagado.
 */
class FlujoRepository(
    private val api: FlujoApi,
    private val dao: RegistroFlujoDao
) {

    val registros: Flow<List<RegistroFlujoEntity>>
        get() = dao.obtenerTodos()

    /** READ: baja todos los registros del servidor y reemplaza la copia local. */
    suspend fun sincronizar(): Result<Unit> = llamadaSegura {
        val remotos = api.listar()
        dao.reemplazarTodos(remotos.map { it.aEntidad() })
    }

    /** CREATE */
    suspend fun crear(accesoId: Int, tipoFlujo: String, rangoEtario: String): Result<RegistroFlujoEntity> =
        llamadaSegura {
            val creado = api.crear(RegistroFlujoRequestDto(accesoId, tipoFlujo, rangoEtario)).aEntidad()
            dao.insertar(creado)
            creado
        }

    /** UPDATE */
    suspend fun actualizar(id: Long, accesoId: Int, tipoFlujo: String, rangoEtario: String): Result<RegistroFlujoEntity> =
        llamadaSegura {
            val actualizado = api.actualizar(id, RegistroFlujoRequestDto(accesoId, tipoFlujo, rangoEtario)).aEntidad()
            dao.insertar(actualizado)
            actualizado
        }

    /** DELETE */
    suspend fun eliminar(id: Long): Result<Unit> = llamadaSegura {
        api.eliminar(id)
        dao.eliminarPorId(id)
    }

    private fun RegistroFlujoDto.aEntidad() = RegistroFlujoEntity(
        id = id,
        accesoId = accesoId,
        tipoFlujo = tipoFlujo,
        rangoEtario = rangoEtario,
        timestamp = timestamp
    )
}
