package com.example.prueba2.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class NuevoResultadoRequest(
    val estudianteId: String,
    val curso: String,
    val asignatura: String,
    val unidad: String,
    val objetivoAprendizaje: String,
    val totalPreguntas: Int,
    val respuestasCorrectas: Int
)

data class ResultadoRemoto(
    val id: Long,
    val estudianteId: String,
    val curso: String,
    val asignatura: String,
    val unidad: String,
    val totalPreguntas: Int,
    val respuestasCorrectas: Int,
    val porcentaje: Double,
    val intento: Int,
    val fechaRealizacion: String? = null
)

interface ResultadoApi {
    @POST("api/resultados")
    suspend fun registrar(@Body datos: NuevoResultadoRequest): ResultadoRemoto

    @GET("api/resultados/estudiante/{id}")
    suspend fun porEstudiante(@Path("id") id: String): List<ResultadoRemoto>
}

object ClienteResultadosApi {

    private val retrofit = Retrofit.Builder()
        .baseUrl("http://127.0.0.1:8080/")
        .client(SesionApi.clienteConToken)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: ResultadoApi = retrofit.create(ResultadoApi::class.java)
}
