package com.example.prueba2.ui.screens

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prueba2.model.*
import com.example.prueba2.ui.components.*
import com.example.prueba2.viewmodel.EvaluacionEstudianteViewModel

private tailrec fun Context.actividadPadre(): ComponentActivity = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.actividadPadre()
    else -> error("No se encontró una ComponentActivity")
}

@Composable
private fun evaluacionEstudianteVm(): EvaluacionEstudianteViewModel {
    val context = LocalContext.current
    val activity = remember(context) { context.actividadPadre() }
    return viewModel(viewModelStoreOwner = activity)
}

@Composable
fun PantallaEstudiante(
    nombre: String,
    onAsignatura: (String) -> Unit,
    onSalir: () -> Unit,
    idEstudiante: String = nombre,
    cursoEstudiante: String = "1A"
) {
    val vm = evaluacionEstudianteVm()
    LaunchedEffect(nombre, idEstudiante, cursoEstudiante) {
        vm.seleccionarEstudiante(nombre, idEstudiante, cursoEstudiante)
    }
    val porcentaje = (vm.progresoGeneral() * 100).toInt()

    PantallaBase("¡Hola, $nombre! 👋", onSalir, "Cerrar sesión") {
        Text("¿Qué quieres aprender hoy?", style = MaterialTheme.typography.titleLarge, color = Texto)
        BloqueBlanco {
            Text("⭐ Mi progreso", fontWeight = FontWeight.SemiBold, color = AzulOscuro)
            Text("Avance de las actividades y pruebas realizadas en esta sesión", color = Gris, fontSize = 12.sp)
            LinearProgressIndicator(progress = { vm.progresoGeneral() }, modifier = Modifier.fillMaxWidth())
            Text("$porcentaje% completado", color = Gris)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaMateria("Lenguaje", "📖", Rosado, Modifier.weight(1f)) {
                onAsignatura("Lenguaje y Comunicación")
            }
            TarjetaMateria("Matemática", "🔢", Celeste, Modifier.weight(1f)) {
                onAsignatura("Matemática")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaMateria("Ciencias Naturales", "🌱", VerdeClaro, Modifier.weight(1f)) {
                onAsignatura("Ciencias Naturales")
            }
            TarjetaMateria("Historia", "🌎", AmarilloClaro, Modifier.weight(1f)) {
                onAsignatura("Historia")
            }
        }
    }
}

@Composable
fun PantallaUnidad(
    asignatura: String,
    onActividades: () -> Unit,
    onPrueba: () -> Unit,
    onVolver: () -> Unit
) {
    val vm = evaluacionEstudianteVm()
    PantallaBase(asignatura, onVolver) { aviso ->
        BloqueBlanco {
            Etiqueta("Unidad 1 · Práctica ilustrativa", Celeste)
            Text("¡Vamos a aprender! ✨", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = AzulOscuro)
            Text("Objetivo de aprendizaje", fontWeight = FontWeight.SemiBold)
            Text(obtenerObjetivo(asignatura), color = Gris)
            LinearProgressIndicator(progress = { vm.progreso(asignatura) }, modifier = Modifier.fillMaxWidth())
            Text("Avance de esta práctica: ${(vm.progreso(asignatura) * 100).toInt()}%", color = Gris)
        }
        Text("Explora la unidad", fontWeight = FontWeight.Bold, color = AzulOscuro)
        TarjetaInfo("Escuchar explicación", "Audio pendiente", "🔊", Lila,
            onClick = { aviso(MENSAJE_PENDIENTE) })
        TarjetaInfo("Ver contenido", "Consulta la sección Materiales", "📘", Celeste,
            onClick = { aviso("Abre Materiales en la barra inferior para consultar lo publicado.") })
        TarjetaInfo("Actividades y desafíos", "Responde preguntas y recibe corrección", "🎮", VerdeClaro,
            onClick = onActividades)
        TarjetaInfo("Prueba final", if (vm.actividadesCompletadas(asignatura)) "Disponible" else "Completa las actividades primero",
            "🏆", AmarilloClaro, onClick = {
                if (vm.actividadesCompletadas(asignatura)) onPrueba()
                else aviso("Completa las actividades antes de realizar la prueba.")
            })
    }
}

@Composable
fun PantallaActividades(
    asignatura: String,
    onPrueba: () -> Unit,
    onVolver: () -> Unit
) {
    val vm = evaluacionEstudianteVm()
    val preguntas = vm.actividades(asignatura)
    var indice by rememberSaveable(asignatura) { mutableIntStateOf(0) }

    PantallaBase("Actividad interactiva", onVolver) { aviso ->
        Etiqueta(asignatura, Celeste)
        if (preguntas.isEmpty()) {
            BloqueBlanco { Text("Todavía no hay actividades de práctica para esta asignatura.") }
        } else if (indice >= preguntas.size) {
            BloqueBlanco {
                Text("¡Actividades completadas!", color = AzulOscuro, fontWeight = FontWeight.Bold)
                Text("Ya puedes realizar la prueba final de esta práctica.", color = Gris)
                LinearProgressIndicator(progress = { 1f }, modifier = Modifier.fillMaxWidth())
            }
            BotonAccion("Ir a prueba final", onPrueba)
        } else {
            val pregunta = preguntas[indice]
            val seleccion = vm.respuestaActividad(asignatura, indice)
            val corregida = vm.actividadValidada(asignatura, indice)
            BloqueBlanco {
                Row(horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Actividad de práctica", color = AzulOscuro, fontWeight = FontWeight.Bold)
                    Text("${indice + 1} / ${preguntas.size}", color = Gris)
                }
                LinearProgressIndicator(progress = { indice.toFloat() / preguntas.size },
                    modifier = Modifier.fillMaxWidth())
                Text(pregunta.pregunta, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = AzulOscuro)
                if (pregunta.apoyo.isNotBlank()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().background(Celeste, RoundedCornerShape(18.dp)).padding(22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(pregunta.apoyo, fontSize = 32.sp, textAlign = TextAlign.Center)
                    }
                }
                pregunta.alternativas.forEachIndexed { opcion, alternativa ->
                    val marcada = seleccion == opcion
                    OutlinedButton(
                        onClick = { if (!corregida) vm.responderActividad(asignatura, indice, opcion) },
                        enabled = !corregida,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (marcada) VerdeClaro else Blanco
                        )
                    ) {
                        Text(if (marcada) "✓ $alternativa" else alternativa, color = AzulOscuro)
                    }
                }
                if (corregida) {
                    val correcta = seleccion == pregunta.correcta
                    Text(if (correcta) "¡Respuesta correcta!" else
                        "Respuesta correcta: ${pregunta.alternativas[pregunta.correcta]}",
                        color = if (correcta) AzulOscuro else MaterialTheme.colorScheme.error)
                }
            }
            if (!corregida) {
                BotonAccion("Comprobar respuesta") {
                    if (seleccion == null) aviso("Selecciona una alternativa.")
                    else vm.confirmarActividad(asignatura, indice)
                }
            } else {
                BotonAccion(if (indice == preguntas.lastIndex) "Terminar actividades" else "Siguiente pregunta") {
                    indice += 1
                }
            }
        }
    }
}

@Composable
fun PantallaPrueba(
    asignatura: String,
    onResultado: () -> Unit,
    onVolver: () -> Unit
) {
    val vm = evaluacionEstudianteVm()
    val preguntas = vm.preguntasPrueba(asignatura)
    var indice by rememberSaveable(asignatura) { mutableIntStateOf(0) }

    PantallaBase("Prueba final", onVolver) { aviso ->
        if (!vm.actividadesCompletadas(asignatura)) {
            BloqueBlanco {
                Text("🔒", fontSize = 46.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Text("Prueba no habilitada", style = MaterialTheme.typography.titleLarge,
                    color = AzulOscuro, fontWeight = FontWeight.Bold)
                Text("Completa las actividades para habilitar esta prueba.", color = Gris)
            }
        } else if (vm.pruebaFinalizada(asignatura)) {
            BloqueBlanco {
                Text("Prueba finalizada", fontWeight = FontWeight.Bold, color = AzulOscuro)
                Text("La corrección está disponible en Resultados.", color = Gris)
            }
            BotonAccion("Ver resultados", onResultado)
        } else if (preguntas.isEmpty()) {
            BloqueBlanco { Text("Todavía no hay preguntas de prueba para esta materia.") }
        } else {
            val pregunta = preguntas[indice]
            val seleccion = vm.respuestaPrueba(asignatura, indice)
            BloqueBlanco {
                Etiqueta("Pregunta ${indice + 1} de ${preguntas.size}", Celeste)
                LinearProgressIndicator(progress = { indice.toFloat() / preguntas.size },
                    modifier = Modifier.fillMaxWidth())
                Text(pregunta.pregunta, style = MaterialTheme.typography.titleLarge,
                    color = AzulOscuro, fontWeight = FontWeight.Bold)
                pregunta.alternativas.forEachIndexed { opcion, alternativa ->
                    OutlinedButton(
                        onClick = { vm.responderPrueba(asignatura, indice, opcion) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (seleccion == opcion) VerdeClaro else Blanco
                        )
                    ) {
                        Text(if (seleccion == opcion) "✓ $alternativa" else alternativa, color = AzulOscuro)
                    }
                }
            }
            if (indice < preguntas.lastIndex) {
                Button(
                    onClick = { indice += 1 }, enabled = seleccion != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Siguiente pregunta") }
            } else {
                Button(
                    onClick = {
                        if (vm.finalizarPrueba(asignatura)) onResultado()
                        else aviso("Responde todas las preguntas de la prueba.")
                    },
                    enabled = seleccion != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Finalizar y corregir prueba") }
            }
        }
    }
}

@Composable
fun PantallaResultado(
    asignatura: String,
    onVolver: () -> Unit,
    onInicio: () -> Unit
) {
    val vm = evaluacionEstudianteVm()
    val total = vm.preguntasPrueba(asignatura).size
    val finalizada = vm.pruebaFinalizada(asignatura)
    LaunchedEffect(asignatura, finalizada, vm.estudianteIdActual) {
        if (finalizada) vm.guardarResultado(asignatura)
    }

    PantallaBase("Resultados y progreso", onVolver) {
        BloqueBlanco {
            Text("🏅", fontSize = 50.sp, modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center)
            Text("¡Sigue aprendiendo!", style = MaterialTheme.typography.titleLarge,
                color = AzulOscuro, fontWeight = FontWeight.Bold)
            Text("Asignatura: $asignatura", color = Gris)
            if (vm.pruebaFinalizada(asignatura) && total > 0) {
                val correctas = vm.respuestasCorrectas(asignatura)
                Text("Respuestas correctas: $correctas de $total", color = AzulOscuro,
                    fontWeight = FontWeight.Bold)
                Text("Resultado: ${(100 * correctas / total)}%", color = Gris)
            } else {
                Text("Todavía no has finalizado la prueba de esta asignatura.", color = Gris)
            }
            LinearProgressIndicator(progress = { vm.progreso(asignatura) },
                modifier = Modifier.fillMaxWidth())
            Text("Avance de la práctica: ${(vm.progreso(asignatura) * 100).toInt()}%", color = Gris)
            if (finalizada) {
                val guardado = vm.resultadoGuardado(asignatura)
                when {
                    guardado != null -> Text(
                        "Guardado en MySQL · Registro #${guardado.id} · Intento ${guardado.intento}",
                        color = AzulOscuro, fontSize = 12.sp
                    )
                    vm.guardandoResultado(asignatura) -> Text(
                        "Guardando evaluación en MySQL...", color = Gris, fontSize = 12.sp
                    )
                    vm.errorGuardado(asignatura).isNotBlank() -> {
                        Text(vm.errorGuardado(asignatura),
                            color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        OutlinedButton(onClick = { vm.guardarResultado(asignatura) }) {
                            Text("Reintentar guardado")
                        }
                    }
                    else -> Text("Pendiente de registrar resultado", color = Gris, fontSize = 12.sp)
                }
            } else {
                Text("Aún no hay prueba finalizada para registrar.",
                    color = Gris, fontSize = 12.sp)
            }
        }
        BotonAccion("Volver al inicio", onInicio)
    }
}
