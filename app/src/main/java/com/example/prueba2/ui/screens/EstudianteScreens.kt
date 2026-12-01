package com.example.prueba2.ui.screens

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.prueba2.data.Usuario
import com.example.prueba2.ui.components.*
import com.example.prueba2.model.*
import com.example.prueba2.viewmodel.*
import com.example.prueba2.ui.screens.*
import kotlinx.coroutines.launch

@Composable
fun PantallaEstudiante(
    nombre: String,
    onAsignatura: (String) -> Unit,
    onSalir: () -> Unit
) {
    PantallaBase("¡Hola, $nombre! 👋", onSalir, "Cerrar sesión") {
        Text("¿Qué quieres aprender hoy?", style = MaterialTheme.typography.titleLarge, color = Texto)
        BloqueBlanco {
            Text("⭐ Mi progreso", fontWeight = FontWeight.SemiBold, color = AzulOscuro)
            Text("Demostración visual, sin registros de actividades", color = Gris, fontSize = 12.sp)
            LinearProgressIndicator(progress = { 0.25f }, modifier = Modifier.fillMaxWidth())
            Text("4 asignaturas para explorar", color = Gris)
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
    PantallaBase(asignatura, onVolver) { aviso ->
        BloqueBlanco {
            Etiqueta("Unidad 1 · Ejemplo", Celeste)
            Text("¡Vamos a aprender! ✨", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = AzulOscuro)
            Text("Objetivo de aprendizaje", fontWeight = FontWeight.SemiBold)
            Text(obtenerObjetivo(asignatura), color = Gris)
        }
        Text("Explora la unidad", fontWeight = FontWeight.Bold, color = AzulOscuro)
        TarjetaInfo("Escuchar explicación", "Audio pendiente", "🔊", Lila,
            onClick = { aviso(MENSAJE_PENDIENTE) })
        TarjetaInfo("Ver contenido", "Lecturas e imágenes", "📘", Celeste,
            onClick = { aviso(MENSAJE_PENDIENTE) })
        TarjetaInfo("Actividades y desafíos", "Selecciona respuestas", "🎮", VerdeClaro,
            onClick = onActividades)
        TarjetaInfo("Prueba final", "Disponible después de los desafíos", "🏆", AmarilloClaro,
            onClick = onPrueba)
    }
}


@Composable
fun PantallaActividades(
    asignatura: String,
    onPrueba: () -> Unit,
    onVolver: () -> Unit
) {
    val ejercicio = obtenerEjercicio(asignatura)
    var respuesta by remember(asignatura) { mutableStateOf<String?>(null) }

    PantallaBase("Actividad interactiva", onVolver) { aviso ->
        Etiqueta(asignatura, Celeste)
        BloqueBlanco {
            Row(horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Actividad de ejemplo", color = AzulOscuro, fontWeight = FontWeight.Bold)
                Text("1 / 5", color = Gris)
            }
            LinearProgressIndicator(progress = { 0.2f }, modifier = Modifier.fillMaxWidth())
            Text(ejercicio.pregunta, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = AzulOscuro)
            Box(
                modifier = Modifier.fillMaxWidth().background(Celeste, RoundedCornerShape(18.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(ejercicio.imagen, fontSize = 34.sp, lineHeight = 46.sp,
                    textAlign = TextAlign.Center)
            }
            ejercicio.alternativas.forEach { alternativa ->
                val seleccionada = respuesta == alternativa
                OutlinedButton(
                    onClick = { respuesta = alternativa },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (seleccionada) VerdeClaro else Blanco
                    )
                ) {
                    Text(if (seleccionada) "✓ $alternativa" else alternativa,
                        fontSize = 18.sp, color = AzulOscuro)
                }
            }
        }
        BotonAccion("Comprobar respuesta") {
            aviso(if (respuesta == null) "Selecciona una alternativa." else MENSAJE_PENDIENTE)
        }
        BotonSecundario("Ver prueba final", onPrueba)
    }
}


@Composable
fun PantallaPrueba(
    asignatura: String,
    onResultado: () -> Unit,
    onVolver: () -> Unit
) {
    PantallaBase("Prueba final", onVolver) { aviso ->
        BloqueBlanco {
            Text("🔒", fontSize = 46.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
            Text("Prueba pendiente", style = MaterialTheme.typography.titleLarge,
                color = AzulOscuro, fontWeight = FontWeight.Bold)
            Text("Se habilitará al completar los desafíos indicados por el docente.", color = Gris)
            Etiqueta("No habilitada · Demostración", AmarilloClaro)
        }
        BloqueBlanco {
            Text("Asignatura: $asignatura")
            Text("Unidad: Unidad 1")
            Text("Intentos: configurados por docente")
        }
        BotonAccion("Comenzar prueba") { aviso(MENSAJE_PENDIENTE) }
        BotonSecundario("Ver ejemplo de resultados", onResultado)
    }
}


@Composable
fun PantallaResultado(
    asignatura: String,
    onVolver: () -> Unit,
    onInicio: () -> Unit
) {
    PantallaBase("Resultados y progreso", onVolver) {
        BloqueBlanco {
            Text("🏅", fontSize = 50.sp, modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center)
            Text("¡Sigue aprendiendo!", style = MaterialTheme.typography.titleLarge,
                color = AzulOscuro, fontWeight = FontWeight.Bold)
            Text("Asignatura: $asignatura", color = Gris)
            Etiqueta("Resultados ilustrativos", AmarilloClaro)
            Text("Todavía no se han registrado evaluaciones reales.")
            LinearProgressIndicator(progress = { 0.4f }, modifier = Modifier.fillMaxWidth())
            Text("Progreso ilustrativo: 40%", color = Gris)
        }
        BotonAccion("Volver al inicio", onInicio)
    }
}
