package com.example.prueba2.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class EstudianteInformeRemoto(
    val id: Long,
    val nombre: String,
    val nombreUsuario: String,
    val curso: String
)

data class ResultadoInformeRemoto(
    val id: Long,
    val estudianteId: String,
    val curso: String,
    val asignatura: String,
    val unidad: String,
    val objetivoAprendizaje: String? = null,
    val totalPreguntas: Int,
    val respuestasCorrectas: Int,
    val porcentaje: Double,
    val intento: Int,
    val fechaRealizacion: String? = null
)

interface InformeApi {
    @GET("api/informes/estudiantes")
    suspend fun estudiantes(@Query("curso") curso: String): List<EstudianteInformeRemoto>

    @GET("api/resultados/curso/{curso}")
    suspend fun resultadosDelCurso(@Path("curso") curso: String): List<ResultadoInformeRemoto>
}

object ClienteInformeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://127.0.0.1:8080/")
        .client(SesionApi.clienteConToken)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: InformeApi = retrofit.create(InformeApi::class.java)
}
