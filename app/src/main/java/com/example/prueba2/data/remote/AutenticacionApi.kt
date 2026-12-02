package com.example.prueba2.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

// Solo se conserva en memoria. Al reiniciar la app se requiere un nuevo login.
object SesionApi {
    @Volatile var token: String? = null
    @Volatile var curso: String? = null

    val clienteConToken: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val tokenActual = token
            val solicitud = chain.request().newBuilder().apply {
                if (!tokenActual.isNullOrBlank()) {
                    header("Authorization", "Bearer $tokenActual")
                }
            }.build()
            chain.proceed(solicitud)
        }
        .build()
}

data class SolicitudLoginRemoto(val nombreUsuario: String, val clave: String)

data class SesionRemota(
    val token: String,
    val id: Long,
    val nombre: String,
    val nombreUsuario: String,
    val rol: String,
    val curso: String? = null
)

interface AutenticacionApi {
    @POST("api/auth/login")
    suspend fun iniciarSesion(@Body datos: SolicitudLoginRemoto): SesionRemota
}

object ClienteAutenticacionApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://127.0.0.1:8080/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: AutenticacionApi = retrofit.create(AutenticacionApi::class.java)
}
