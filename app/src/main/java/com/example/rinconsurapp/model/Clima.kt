package com.example.rinconsurapp.model

data class Clima(
    val temperaturaC: Double,
    val vientoKmh: Double,
    val descripcion: String
)

/** Códigos WMO que entrega Open-Meteo. */
fun descripcionClima(codigo: Int): String = when (codigo) {
    0 -> "Despejado"
    1, 2 -> "Parcialmente nublado"
    3 -> "Nublado"
    45, 48 -> "Niebla"
    in 51..57 -> "Llovizna"
    in 61..67 -> "Lluvia"
    in 71..77 -> "Nieve"
    in 80..82 -> "Chubascos"
    in 95..99 -> "Tormenta"
    else -> "Sin clasificar"
}
