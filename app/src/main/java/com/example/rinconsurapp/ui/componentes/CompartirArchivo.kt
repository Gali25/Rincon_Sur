package com.example.rinconsurapp.ui.componentes

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/** Recurso nativo: menú "Compartir" de Android (correo, Drive, WhatsApp...) con un archivo generado por la app. */
object CompartirArchivo {

    fun compartirCsv(context: Context, nombreArchivo: String, contenido: String) {
        val carpeta = File(context.cacheDir, "reportes").apply { mkdirs() }
        val archivo = File(carpeta, nombreArchivo)
        // El BOM inicial hace que Excel respete las tildes (UTF-8).
        archivo.writeText("\uFEFF" + contenido, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
        val enviar = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Reporte de flujo - Rincón Sur")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val selector = Intent.createChooser(enviar, "Compartir reporte").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(selector)
    }
}
