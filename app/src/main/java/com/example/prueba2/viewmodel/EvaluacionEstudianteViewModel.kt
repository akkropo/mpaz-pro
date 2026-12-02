package com.example.prueba2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.example.prueba2.data.remote.ClienteResultadosApi
import com.example.prueba2.data.remote.NuevoResultadoRequest
import com.example.prueba2.data.remote.ResultadoRemoto
import com.example.prueba2.model.obtenerObjetivo
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel

data class PreguntaPractica(
    val pregunta: String,
    val alternativas: List<String>,
    val correcta: Int,
    val apoyo: String = ""
)

class EvaluacionEstudianteViewModel : ViewModel() {

    private val actividadesPorMateria = mapOf(
        "Matemática" to listOf(
            PreguntaPractica("¿Qué número viene después del 7?", listOf("6", "8", "10"), 1, "7 → ?"),
            PreguntaPractica("¿Cuál número es mayor?", listOf("9", "12", "6"), 1, "9 · 12 · 6")
        ),
        "Lenguaje y Comunicación" to listOf(
            PreguntaPractica("¿Con qué letra comienza 'mesa'?", listOf("M", "P", "S"), 0, "MESA"),
            PreguntaPractica("¿Cuál de estas palabras nombra un animal?", listOf("Mesa", "Gato", "Libro"), 1, "🐱")
        ),
        "Ciencias Naturales" to listOf(
            PreguntaPractica("¿Qué necesita una planta para vivir?", listOf("Agua", "Plástico", "Pintura"), 0, "🌱"),
            PreguntaPractica("¿Cuál es un ser vivo?", listOf("Piedra", "Árbol", "Mesa"), 1, "🌳")
        ),
        "Historia" to listOf(
            PreguntaPractica("¿En qué lugar aprendemos con compañeros?", listOf("Escuela", "Garaje", "Estacionamiento"), 0, "🏫"),
            PreguntaPractica("¿Qué usamos para orientarnos en un mapa?", listOf("Los puntos cardinales", "Un reloj", "Una cuchara"), 0, "🧭")
        )
    )

    private val pruebasPorMateria = mapOf(
        "Matemática" to listOf(
            PreguntaPractica("¿Cuánto es 4 + 3?", listOf("6", "7", "8"), 1),
            PreguntaPractica("¿Qué número está antes del 10?", listOf("9", "11", "8"), 0),
            PreguntaPractica("¿Cuánto es 10 - 2?", listOf("6", "7", "8"), 2)
        ),
        "Lenguaje y Comunicación" to listOf(
            PreguntaPractica("¿Cuántas sílabas tiene 'casa'?", listOf("1", "2", "3"), 1),
            PreguntaPractica("¿Cuál de estas letras es vocal?", listOf("B", "A", "T"), 1),
            PreguntaPractica("¿Qué palabra comienza con P?", listOf("Pato", "Mesa", "Sol"), 0)
        ),
        "Ciencias Naturales" to listOf(
            PreguntaPractica("¿Qué parte de la planta absorbe agua?", listOf("Flor", "Raíz", "Fruto"), 1),
            PreguntaPractica("¿Cuál de estos es un animal?", listOf("Perro", "Silla", "Puerta"), 0),
            PreguntaPractica("¿Qué necesitamos para respirar?", listOf("Arena", "Aire", "Tinta"), 1)
        ),
        "Historia" to listOf(
            PreguntaPractica("¿Por dónde sale el sol?", listOf("Oeste", "Este", "Sur"), 1),
            PreguntaPractica("¿Qué es transporte terrestre?", listOf("Avión", "Barco", "Autobús"), 2),
            PreguntaPractica("¿Qué muestra un plano de una sala?", listOf("Vista desde arriba", "Una receta", "El clima"), 0)
        )
    )

    private val respuestasActividad = mutableStateMapOf<String, Map<Int, Int>>()
    private val actividadesValidadas = mutableStateMapOf<String, Set<Int>>()
    private val respuestasPrueba = mutableStateMapOf<String, Map<Int, Int>>()
    private val pruebasFinalizadas = mutableStateMapOf<String, Boolean>()

    var estudianteActual by mutableStateOf<String?>(null)
        private set

    var estudianteIdActual by mutableStateOf<String?>(null)
        private set

    var cursoActual by mutableStateOf("1A")
        private set

    private val resultadosGuardados = mutableStateMapOf<String, ResultadoRemoto>()
    private val guardadosEnCurso = mutableStateMapOf<String, Boolean>()
    private val erroresGuardado = mutableStateMapOf<String, String>()

    fun seleccionarEstudiante(
        nombre: String,
        identificador: String = nombre,
        curso: String = "1A"
    ) {
        if (estudianteIdActual != identificador || cursoActual != curso) {
            estudianteActual = nombre
            estudianteIdActual = identificador
            cursoActual = curso
            respuestasActividad.clear()
            actividadesValidadas.clear()
            respuestasPrueba.clear()
            pruebasFinalizadas.clear()
            resultadosGuardados.clear()
            guardadosEnCurso.clear()
            erroresGuardado.clear()
        }
    }

    fun resultadoGuardado(asignatura: String): ResultadoRemoto? =
        resultadosGuardados[asignatura]

    fun guardandoResultado(asignatura: String): Boolean =
        guardadosEnCurso[asignatura] == true

    fun errorGuardado(asignatura: String): String =
        erroresGuardado[asignatura].orEmpty()

    fun guardarResultado(asignatura: String) {
        val identificador = estudianteIdActual
        if (identificador.isNullOrBlank() || !pruebaFinalizada(asignatura)) return
        if (guardandoResultado(asignatura) || resultadoGuardado(asignatura) != null) return

        val total = preguntasPrueba(asignatura).size
        if (total == 0) return
        val aciertos = respuestasCorrectas(asignatura)

        viewModelScope.launch {
            guardadosEnCurso[asignatura] = true
            erroresGuardado.remove(asignatura)
            try {
                val registro = ClienteResultadosApi.api.registrar(
                    NuevoResultadoRequest(
                        estudianteId = identificador,
                        curso = cursoActual,
                        asignatura = asignatura,
                        unidad = "Unidad 1",
                        objetivoAprendizaje = obtenerObjetivo(asignatura),
                        totalPreguntas = total,
                        respuestasCorrectas = aciertos
                    )
                )
                resultadosGuardados[asignatura] = registro
            } catch (e: Exception) {
                Log.e("MPAZ_RESULTADOS", "Fallo al guardar evaluación", e)
                erroresGuardado[asignatura] =
                    "No se pudo guardar el resultado en MySQL. Comprueba la conexión."
            } finally {
                guardadosEnCurso[asignatura] = false
            }
        }
    }

    fun actividades(asignatura: String): List<PreguntaPractica> =
        actividadesPorMateria[asignatura].orEmpty()

    fun preguntasPrueba(asignatura: String): List<PreguntaPractica> =
        pruebasPorMateria[asignatura].orEmpty()

    fun respuestaActividad(asignatura: String, indice: Int): Int? =
        respuestasActividad[asignatura]?.get(indice)

    fun responderActividad(asignatura: String, indice: Int, alternativa: Int) {
        if (indice !in actividades(asignatura).indices || actividadValidada(asignatura, indice)) return
        respuestasActividad[asignatura] = respuestasActividad[asignatura].orEmpty() + (indice to alternativa)
    }

    fun actividadValidada(asignatura: String, indice: Int): Boolean =
        actividadesValidadas[asignatura]?.contains(indice) == true

    fun confirmarActividad(asignatura: String, indice: Int): Boolean {
        if (respuestaActividad(asignatura, indice) == null) return false
        actividadesValidadas[asignatura] = actividadesValidadas[asignatura].orEmpty() + indice
        return true
    }

    fun actividadesCompletadas(asignatura: String): Boolean {
        val total = actividades(asignatura).size
        return total > 0 && actividadesValidadas[asignatura]?.size == total
    }

    fun respuestaPrueba(asignatura: String, indice: Int): Int? =
        respuestasPrueba[asignatura]?.get(indice)

    fun responderPrueba(asignatura: String, indice: Int, alternativa: Int) {
        if (pruebaFinalizada(asignatura) || indice !in preguntasPrueba(asignatura).indices) return
        respuestasPrueba[asignatura] = respuestasPrueba[asignatura].orEmpty() + (indice to alternativa)
    }

    fun finalizarPrueba(asignatura: String): Boolean {
        if (!actividadesCompletadas(asignatura)) return false
        val total = preguntasPrueba(asignatura).size
        if (total == 0 || respuestasPrueba[asignatura]?.size != total) return false
        pruebasFinalizadas[asignatura] = true
        return true
    }

    fun pruebaFinalizada(asignatura: String): Boolean = pruebasFinalizadas[asignatura] == true

    fun respuestasCorrectas(asignatura: String): Int =
        preguntasPrueba(asignatura).mapIndexed { indice, pregunta ->
            if (respuestaPrueba(asignatura, indice) == pregunta.correcta) 1 else 0
        }.sum()

    fun progreso(asignatura: String): Float {
        val totalActividades = actividades(asignatura).size
        val totalPrueba = preguntasPrueba(asignatura).size
        val total = totalActividades + totalPrueba
        if (total == 0) return 0f
        val completadas = actividadesValidadas[asignatura].orEmpty().size
        val prueba = if (pruebaFinalizada(asignatura)) totalPrueba else 0
        return ((completadas + prueba).toFloat() / total).coerceIn(0f, 1f)
    }

    fun progresoGeneral(): Float {
        val materias = actividadesPorMateria.keys
        if (materias.isEmpty()) return 0f
        return materias.map(::progreso).average().toFloat()
    }
}
