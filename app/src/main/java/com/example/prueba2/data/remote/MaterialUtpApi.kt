package com.example.prueba2.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Misma API ya utilizada por Docente y Jefatura UTP en MPAZ PRO.
data class NuevoMaterialUtp(
    val curso: String,
    val asignatura: String,
    val unidad: String,
    val codigoObjetivo: String,
    val objetivoAprendizaje: String,
    val titulo: String,
    val explicacion: String,
    val autor: String,
    val recursoUrl: String? = null
)

data class RespuestaMaterialUtp(
    val id: Long,
    val estado: String? = null
)

interface MaterialUtpApi {
    @POST("api/materiales")
    suspend fun crear(@Body material: NuevoMaterialUtp): RespuestaMaterialUtp

    @PUT("api/materiales/{id}/enviar-revision")
    suspend fun enviarRevision(@Path("id") id: Long): RespuestaMaterialUtp

    @PUT("api/materiales/{id}/autorizar")
    suspend fun autorizar(
        @Path("id") id: Long,
        @Query("responsable") responsable: String
    ): RespuestaMaterialUtp

    @PUT("api/materiales/{id}/publicar")
    suspend fun publicar(@Path("id") id: Long): RespuestaMaterialUtp
}

object ClienteMaterialUtp {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://127.0.0.1:8080/")
        .client(SesionApi.clienteConToken)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: MaterialUtpApi = retrofit.create(MaterialUtpApi::class.java)
}
