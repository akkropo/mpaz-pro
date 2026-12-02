
package com.example.prueba2.data.repository

import com.example.prueba2.data.remote.ClienteApi
import com.example.prueba2.data.remote.MaterialRemoto
import com.example.prueba2.data.remote.NuevoMaterialRequest

class MaterialRepository {

    suspend fun obtenerTodos(): List<MaterialRemoto> {
        return ClienteApi.materiales.obtenerTodos()
    }

    suspend fun obtenerPublicados(): List<MaterialRemoto> {
        return ClienteApi.materiales.obtenerPublicados()
    }

    suspend fun crearMaterial(
        datos: NuevoMaterialRequest
    ): MaterialRemoto {
        return ClienteApi.materiales.crearMaterial(datos)
    }

    suspend fun enviarRevision(id: Long): MaterialRemoto {
        return ClienteApi.materiales.enviarRevision(id)
    }

    suspend fun autorizar(
        id: Long,
        responsable: String
    ): MaterialRemoto {
        return ClienteApi.materiales.autorizar(id, responsable)
    }

    suspend fun publicar(id: Long): MaterialRemoto {
        return ClienteApi.materiales.publicar(id)
    }
}
