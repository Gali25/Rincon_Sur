package com.example.rinconsurapp.repository

import com.example.rinconsurapp.data.remote.ClimaApi
import com.example.rinconsurapp.data.remote.llamadaSegura
import com.example.rinconsurapp.model.Clima
import com.example.rinconsurapp.model.descripcionClima

/**
 * API externa (Open-Meteo). Solo se muestra en pantalla; no se mezcla con Room ni con los microservicios.
 * El clima ayuda a interpretar el flujo de personas de la tienda.
 */
class ClimaRepository(private val api: ClimaApi) {

    companion object {
        const val LATITUD_SANTIAGO = -33.45
        const val LONGITUD_SANTIAGO = -70.67
    }

    suspend fun obtenerClimaSantiago(): Result<Clima> = llamadaSegura {
        val actual = api.clima(LATITUD_SANTIAGO, LONGITUD_SANTIAGO, true).actual
            ?: throw IllegalStateException("La API del clima no devolvió datos")
        Clima(
            temperaturaC = actual.temperature,
            vientoKmh = actual.windspeed,
            descripcion = descripcionClima(actual.weathercode)
        )
    }
}
