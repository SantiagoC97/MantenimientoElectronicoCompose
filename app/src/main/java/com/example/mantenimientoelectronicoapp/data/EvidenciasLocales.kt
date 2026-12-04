package com.example.mantenimientoelectronicoapp.data

import android.content.Context
import java.io.File

/** Las fotos permanecen en filesDir y se asocian al ID local de Room. */
class EvidenciasLocales(context: Context) {
    private val contexto = context.applicationContext
    private val preferencias = contexto.getSharedPreferences(
        "evidencias_mantenimientos", Context.MODE_PRIVATE
    )

    private fun carpeta(): File = File(contexto.filesDir, "evidencias").apply {
        if (!exists()) mkdirs()
    }

    fun crearDestino(mantenimientoId: Long): File {
        return File(
            carpeta(),
            "mt_${mantenimientoId}_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg"
        )
    }

    fun obtener(mantenimientoId: Long): File? {
        val nombre = preferencias.getString("mt_$mantenimientoId", null) ?: return null
        if (nombre.contains('/') || nombre.contains('\\')) return null
        return File(carpeta(), nombre).takeIf { it.isFile && it.length() > 0 }
    }

    fun guardar(mantenimientoId: Long, archivo: File): Boolean {
        if (!archivo.isFile || archivo.length() == 0L) return false
        val anterior = obtener(mantenimientoId)
        val guardado = preferencias.edit()
            .putString("mt_$mantenimientoId", archivo.name)
            .commit()
        if (guardado && anterior != null && anterior.absolutePath != archivo.absolutePath) {
            anterior.delete()
        }
        return guardado
    }
}
