package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.data.RegistroFlujoEntity
import com.example.rinconsurapp.model.Clima
import com.example.rinconsurapp.model.TipoFlujo

data class RegistroFlujoUiState(
    val accesoId: Int? = null,
    val tipoFlujo: String = TipoFlujo.TRANSITO,
    val rangoEtario: String? = null,
    val accesoError: String? = null,
    val rangoError: String? = null,
    val mensaje: String? = null,
    val registros: List<RegistroFlujoEntity> = emptyList(),
    val total: Int = 0,
    val totalTransito: Int = 0,
    val totalCompra: Int = 0,
    val cargando: Boolean = false,
    val clima: Clima? = null,
    val climaError: String? = null
)
