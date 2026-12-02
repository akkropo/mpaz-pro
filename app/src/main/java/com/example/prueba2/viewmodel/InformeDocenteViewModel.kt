package com.example.prueba2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prueba2.data.remote.ClienteInformeApi
import com.example.prueba2.data.remote.EstudianteInformeRemoto
import com.example.prueba2.data.remote.ResultadoInformeRemoto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import kotlin.math.roundToInt

class InformeDocenteViewModel : ViewModel() {
    var curso by mutableStateOf("1A")
        private set

    var estudiantes by mutableStateOf<List<EstudianteInformeRemoto>>(emptyList())
        private set

    var evaluaciones by mutableStateOf<List<ResultadoInformeRemoto>>(emptyList())
        private set

    var estudianteIdSeleccionado by mutableStateOf<Long?>(null)
        private set

    var objetivoSeleccionado by mutableStateOf<String?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    private var carga: Job? = null

    fun cargarCurso(nuevoCurso: String) {
        if (nuevoCurso != "1A" && nuevoCurso != "1B") return
        curso = nuevoCurso
        estudiantes = emptyList()
        evaluaciones = emptyList()
        estudianteIdSeleccionado = null
        objetivoSeleccionado = null
        cargando = true
        error = null
        carga?.cancel()
        carga = viewModelScope.launch {
            try {
                val recibidos = ClienteInformeApi.api.estudiantes(nuevoCurso)
                val resultados = ClienteInformeApi.api.resultadosDelCurso(nuevoCurso)
                estudiantes = recibidos
                evaluaciones = resultados
                estudianteIdSeleccionado = recibidos.firstOrNull()?.id
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                error = when (e.code()) {
                    401 -> "La sesión expiró. Cierra sesión y vuelve a ingresar."
                    403 -> "Este perfil no tiene permiso para consultar informes."
                    else -> "No fue posible consultar MySQL (HTTP ${e.code()})."
                }
            } catch (_: IOException) {
                error = "No se pudo conectar con Spring Boot. Comprueba el servidor y ADB Reverse."
            } catch (_: Exception) {
                error = "Ocurrió un error al consultar los informes."
            } finally {
                cargando = false
            }
        }
    }

    fun seleccionarEstudiante(id: Long) {
        if (estudiantes.none { it.id == id }) return
        estudianteIdSeleccionado = id
        objetivoSeleccionado = null
    }

    fun objetivosRegistrados(): List<String> = evaluacionesDelEstudiante()
        .mapNotNull { it.objetivoAprendizaje?.trim()?.takeIf(String::isNotBlank) }
        .distinct()
        .sorted()

    fun seleccionarObjetivo(objetivo: String?) {
        if (objetivo == null || objetivo in objetivosRegistrados()) {
            objetivoSeleccionado = objetivo
        }
    }

    fun evaluacionesDelEstudiante(): List<ResultadoInformeRemoto> {
        val id = estudianteIdSeleccionado ?: return emptyList()
        return evaluaciones.filter { it.estudianteId == "EST-$id" }
    }

    fun resultadosFiltrados(): List<ResultadoInformeRemoto> = evaluacionesDelEstudiante()
        .filter { objetivoSeleccionado == null || it.objetivoAprendizaje == objetivoSeleccionado }
        .sortedByDescending { it.fechaRealizacion.orEmpty() }

    fun porcentajeGlobal(): Int {
        val registros = resultadosFiltrados()
        val total = registros.sumOf { it.totalPreguntas }
        if (total <= 0) return 0
        return (registros.sumOf { it.respuestasCorrectas } * 100.0 / total).roundToInt()
    }

    fun textoInforme(observacion: String): String {
        val alumno = estudiantes.firstOrNull { it.id == estudianteIdSeleccionado }
            ?: return "Selecciona un estudiante."
        val registros = resultadosFiltrados()
        val aciertos = registros.sumOf { it.respuestasCorrectas }
        val total = registros.sumOf { it.totalPreguntas }
        val detalle = registros.joinToString("\n") { registro ->
            "- ${registro.asignatura} / ${registro.unidad}: " +
                    "${registro.respuestasCorrectas}/${registro.totalPreguntas} " +
                    "(${registro.porcentaje}%). " +
                    "OA: ${registro.objetivoAprendizaje.orEmpty()}. " +
                    "Intento ${registro.intento}. " +
                    "Fecha ${registro.fechaRealizacion.orEmpty().substringBefore('T')}"
        }
        return """
            MPAZ PRO - Informe pedagógico
            Estudiante: ${alumno.nombre} (${alumno.nombreUsuario})
            Curso: ${alumno.curso}
            OA consultado: ${objetivoSeleccionado ?: "Todos"}
            Evaluaciones registradas: ${registros.size}
            Respuestas correctas: $aciertos de $total
            Resultado global: ${porcentajeGlobal()}%

            Detalle de las evaluaciones:
            $detalle

            Observación docente:
            ${observacion.ifBlank { "Sin observaciones" }}

            Informe generado a partir de las evaluaciones registradas.
        """.trimIndent()
    }
}
