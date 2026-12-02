
package com.example.prueba2.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class MaterialRemoto(
    val id: Long,
    val titulo: String?,
    val curso: String?,
    val asignatura: String?,
    val unidad: String?,
    val codigoObjetivo: String?,
    val objetivoAprendizaje: String?,
    val explicacion: String?,
    val estado: String?,
    val autor: String? = null,
    val utpResponsable: String? = null
)

data class NuevoMaterialRequest(
    val curso: String,
    val asignatura: String,
    val unidad: String,
    val codigoObjetivo: String,
    val objetivoAprendizaje: String,
    val titulo: String,
    val explicacion: String,
    val autor: String
)

interface MaterialApi {

    @GET("api/materiales")
    suspend fun obtenerTodos(): List<MaterialRemoto>

    @GET("api/materiales/publicados")
    suspend fun obtenerPublicados(): List<MaterialRemoto>

    @POST("api/materiales")
    suspend fun crearMaterial(
        @Body material: NuevoMaterialRequest
    ): MaterialRemoto

    @PUT("api/materiales/{id}/enviar-revision")
    suspend fun enviarRevision(
        @Path("id") id: Long
    ): MaterialRemoto

    @PUT("api/materiales/{id}/autorizar")
    suspend fun autorizar(
        @Path("id") id: Long,
        @Query("responsable") responsable: String
    ): MaterialRemoto

    @PUT("api/materiales/{id}/publicar")
    suspend fun publicar(
        @Path("id") id: Long
    ): MaterialRemoto
}

object ClienteApi {


    private val retrofit = Retrofit.Builder()
        .baseUrl("http://127.0.0.1:8080/")
        .client(SesionApi.clienteConToken)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val materiales: MaterialApi =
        retrofit.create(MaterialApi::class.java)
}
