package com.example.prueba2.data.local

import android.content.Context
import com.example.prueba2.data.remote.MaterialRemoto
import com.google.gson.Gson
import java.io.File

/** Almacena material de texto dentro de los archivos privados de la aplicación. */
class MaterialOfflineStore(context: Context) {

    private val carpeta = File(context.filesDir, "mpaz_materiales")
    private val gson = Gson()

    fun guardar(material: MaterialRemoto) {
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            error("No se pudo crear la carpeta de materiales")
        }

        val contenido = buildString {
            appendLine(material.titulo ?: "Material educativo")
            appendLine()
            appendLine("Asignatura: ${material.asignatura.orEmpty()}")
            appendLine("Curso: ${material.curso.orEmpty()}")
            appendLine("Unidad: ${material.unidad.orEmpty()}")
            appendLine("Código OA: ${material.codigoObjetivo.orEmpty()}")
            appendLine("Objetivo: ${material.objetivoAprendizaje.orEmpty()}")
            appendLine()
            appendLine(material.explicacion.orEmpty())
        }

        // Archivo de lectura y ficha de datos: ambos quedan disponibles sin internet.
        File(carpeta, "material_${material.id}.txt")
            .writeText(contenido, Charsets.UTF_8)
        File(carpeta, "material_${material.id}.json")
            .writeText(gson.toJson(material), Charsets.UTF_8)
    }

    fun listar(): List<MaterialRemoto> {
        if (!carpeta.exists()) return emptyList()

        return carpeta.listFiles()
            .orEmpty()
            .filter { it.isFile && it.name.endsWith(".json") }
            .mapNotNull { archivo ->
                runCatching {
                    gson.fromJson(
                        archivo.readText(Charsets.UTF_8),
                        MaterialRemoto::class.java
                    )
                }.getOrNull()
            }
            .sortedBy { it.titulo.orEmpty() }
    }

    fun leerTexto(id: Long): String? {
        val archivo = File(carpeta, "material_${id}.txt")
        return if (archivo.isFile) archivo.readText(Charsets.UTF_8) else null
    }

    fun eliminar(id: Long) {
        val json = File(carpeta, "material_${id}.json")
        val texto = File(carpeta, "material_${id}.txt")
        if (json.exists() && !json.delete()) error("No se pudo quitar el material")
        if (texto.exists() && !texto.delete()) error("No se pudo quitar el material")
    }
}
