package com.example.rinconsurapp.util

import com.example.rinconsurapp.data.RegistroFlujoEntity
import com.example.rinconsurapp.model.Accesos
import com.example.rinconsurapp.model.TipoFlujo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Construye el reporte CSV de registros de flujo. Lógica pura: se prueba sin Android. */
object ReporteCsv {

    const val ENCABEZADO = "id,acceso,tipo_flujo,rango_etario,fecha"

    fun construir(registros: List<RegistroFlujoEntity>): String {
        val formato = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val filas = registros.map { r ->
            listOf(
                r.id.toString(),
                Accesos.porId(r.accesoId)?.nombre ?: "Acceso ${r.accesoId}",
                TipoFlujo.etiqueta(r.tipoFlujo),
                r.rangoEtario,
                formato.format(Date(r.timestamp))
            ).joinToString(",") { escapar(it) }
        }
        return (listOf(ENCABEZADO) + filas).joinToString("\n") + "\n"
    }

    /** Si el texto trae coma, comillas o salto de línea, se entrecomilla duplicando las comillas internas. */
    fun escapar(valor: String): String =
        if (valor.any { it == ',' || it == '"' || it == '\n' }) "\"" + valor.replace("\"", "\"\"") + "\"" else valor
}
