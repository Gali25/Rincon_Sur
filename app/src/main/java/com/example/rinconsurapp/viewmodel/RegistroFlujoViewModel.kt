package com.example.rinconsurapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rinconsurapp.di.ServiceLocator
import com.example.rinconsurapp.model.TipoFlujo
import com.example.rinconsurapp.repository.ClimaRepository
import com.example.rinconsurapp.repository.FlujoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroFlujoViewModel(
    private val repository: FlujoRepository = ServiceLocator.flujoRepository,
    private val climaRepository: ClimaRepository = ServiceLocator.climaRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroFlujoUiState())
    val estado: StateFlow<RegistroFlujoUiState> = _estado.asStateFlow()

    init {
        // La lista siempre sale de Room (copia local); el servidor la mantiene actualizada.
        viewModelScope.launch {
            repository.registros.collect { lista ->
                _estado.update {
                    it.copy(
                        registros = lista,
                        total = lista.size,
                        totalTransito = lista.count { r -> r.tipoFlujo == TipoFlujo.TRANSITO },
                        totalCompra = lista.count { r -> r.tipoFlujo == TipoFlujo.COMPRA }
                    )
                }
            }
        }
        sincronizar()
        cargarClima()
    }

    fun onAccesoChange(id: Int) {
        _estado.update { it.copy(accesoId = id, accesoError = null) }
    }

    fun onTipoFlujoChange(tipo: String) {
        _estado.update { it.copy(tipoFlujo = tipo) }
    }

    fun onRangoChange(rango: String) {
        _estado.update { it.copy(rangoEtario = rango, rangoError = null) }
    }

    fun mensajeMostrado() {
        _estado.update { it.copy(mensaje = null) }
    }

    /** READ: trae los registros desde flujo-service. */
    fun sincronizar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            val resultado = repository.sincronizar()
            _estado.update {
                it.copy(
                    cargando = false,
                    mensaje = resultado.exceptionOrNull()?.message ?: it.mensaje
                )
            }
        }
    }

    /** API externa: clima de Santiago. Si falla, solo se oculta la tarjeta; no afecta al resto. */
    fun cargarClima() {
        viewModelScope.launch {
            val resultado = climaRepository.obtenerClimaSantiago()
            _estado.update {
                it.copy(
                    clima = resultado.getOrNull(),
                    climaError = resultado.exceptionOrNull()?.message
                )
            }
        }
    }

    /** CREATE */
    fun registrar() {
        val s = _estado.value
        val accesoErr = validarAcceso(s.accesoId)
        val rangoErr = validarRangoEtario(s.rangoEtario)

        if (accesoErr != null || rangoErr != null) {
            _estado.update {
                it.copy(
                    accesoError = accesoErr,
                    rangoError = rangoErr,
                    mensaje = "Complete los campos obligatorios"
                )
            }
            return
        }
        if (s.cargando) return

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            val resultado = repository.crear(s.accesoId!!, s.tipoFlujo, s.rangoEtario!!)
            _estado.update {
                if (resultado.isSuccess) {
                    it.copy(
                        cargando = false,
                        accesoId = null,
                        rangoEtario = null,
                        mensaje = "Registro guardado exitosamente"
                    )
                } else {
                    it.copy(
                        cargando = false,
                        mensaje = "Error al guardar: ${resultado.exceptionOrNull()?.message}"
                    )
                }
            }
        }
    }

    /** UPDATE */
    fun actualizar(id: Long, accesoId: Int, tipoFlujo: String, rangoEtario: String) {
        val error = validarAcceso(accesoId) ?: validarRangoEtario(rangoEtario)
        if (error != null) {
            _estado.update { it.copy(mensaje = error) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            val resultado = repository.actualizar(id, accesoId, tipoFlujo, rangoEtario)
            _estado.update {
                it.copy(
                    cargando = false,
                    mensaje = if (resultado.isSuccess) "Registro actualizado"
                    else "Error al actualizar: ${resultado.exceptionOrNull()?.message}"
                )
            }
        }
    }

    /** DELETE */
    fun eliminar(id: Long) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true) }
            val resultado = repository.eliminar(id)
            _estado.update {
                it.copy(
                    cargando = false,
                    mensaje = if (resultado.isSuccess) "Registro eliminado"
                    else "Error al eliminar: ${resultado.exceptionOrNull()?.message}"
                )
            }
        }
    }
}
