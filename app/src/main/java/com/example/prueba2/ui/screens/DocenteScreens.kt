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
fun PantallaDocente(
    nombre: String,
    onEstudiantes: () -> Unit,
    onAsignar: () -> Unit,
    onInformes: () -> Unit,
    onSalir: () -> Unit
) {
    PantallaBase("Panel docente", onSalir, "Cerrar sesión") { aviso ->
        BloqueBlanco {
            Text("👩‍🏫 ¡Hola, $nombre!", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = AzulOscuro)
            Etiqueta("1.º Básico A", Celeste)
            Text("Gestiona tu curso desde aquí.", color = Gris)
        }
        Text("Accesos del curso", fontWeight = FontWeight.Bold, color = AzulOscuro)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaInfo("Estudiantes", "1.º A y 1.º B", "👥", Lila,
                onClick = onEstudiantes, modifier = Modifier.weight(1f))
            TarjetaInfo("Asignar", "Actividades", "📋", Celeste,
                onClick = onAsignar, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaInfo("Resultados", "Por OA", "📊", VerdeClaro,
                onClick = onInformes, modifier = Modifier.weight(1f))
            TarjetaInfo("Informes", "Pedagógicos", "📝", AmarilloClaro,
                onClick = onInformes, modifier = Modifier.weight(1f))
        }
    }
}


@Composable
fun PantallaAsignar(onVolver: () -> Unit) {
    var asignatura by remember { mutableStateOf("Matemática") }
    var unidad by remember { mutableStateOf("Unidad 1") }
    var objetivo by remember { mutableStateOf("Reconocer números del 1 al 10") }
    var destinatarios by remember { mutableStateOf("1.º Básico A") }
    var tipoActividad by remember { mutableStateOf("Actividad") }
    var fechaInicio by remember { mutableStateOf("") }
    var fechaTermino by remember { mutableStateOf("") }
    var intentos by remember { mutableStateOf("2") }

    PantallaBase("Asignar actividades", onVolver) { aviso ->
        Etiqueta("Formulario de demostración", Lila)
        BloqueBlanco {
            Text("Datos de la asignación", fontWeight = FontWeight.Bold, color = AzulOscuro)

            OutlinedTextField(
                value = asignatura, onValueChange = { asignatura = it },
                label = { Text("Asignatura") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = unidad, onValueChange = { unidad = it },
                label = { Text("Unidad") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = objetivo, onValueChange = { objetivo = it },
                label = { Text("Objetivo de Aprendizaje (OA)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = destinatarios, onValueChange = { destinatarios = it },
                label = { Text("Curso o estudiante") }, modifier = Modifier.fillMaxWidth()
            )

            Text("Tipo de actividad", fontWeight = FontWeight.SemiBold, color = AzulOscuro)
            listOf("Actividad", "Desafío", "Prueba final").forEach { tipo ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = tipoActividad == tipo,
                        onClick = { tipoActividad = tipo }
                    )
                    Text(tipo)
                }
            }

            OutlinedTextField(
                value = fechaInicio, onValueChange = { fechaInicio = it },
                label = { Text("Fecha de inicio") },
                placeholder = { Text("dd/mm/aaaa") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = fechaTermino, onValueChange = { fechaTermino = it },
                label = { Text("Fecha de término") },
                placeholder = { Text("dd/mm/aaaa") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = intentos, onValueChange = { intentos = it },
                label = { Text("Intentos permitidos") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
        }
        Text("Los datos son ilustrativos y no se almacenarán todavía.",
            color = Gris, fontSize = 12.sp)
        BotonAccion("Asignar actividad") { aviso(MENSAJE_PENDIENTE) }
    }
}

@Composable
fun PantallaInformes(onVolver: () -> Unit) {
    var observacion by remember { mutableStateOf("") }
    var estudiante by remember { mutableStateOf("Estudiante de ejemplo") }
    var objetivo by remember { mutableStateOf("Objetivo de aprendizaje 1") }

    PantallaBase("Informe pedagógico", onVolver) { aviso ->
        Etiqueta("1.º Básico A · Demostración", Celeste)
        BloqueBlanco {
            Text("Consulta de resultados", fontWeight = FontWeight.Bold, color = AzulOscuro)
            OutlinedTextField(
                value = estudiante, onValueChange = { estudiante = it },
                label = { Text("Estudiante") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = objetivo, onValueChange = { objetivo = it },
                label = { Text("Objetivo de Aprendizaje (OA)") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Resultados por OA: sin datos reales registrados.", color = Gris)
            Text("Fortalezas: pendientes de evaluación.")
            Text("Contenidos por reforzar: pendientes.")
        }
        BloqueBlanco {
            Text("Observaciones docentes", fontWeight = FontWeight.Bold, color = AzulOscuro)
            OutlinedTextField(
                value = observacion, onValueChange = { observacion = it },
                label = { Text("Observación pedagógica") }, minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
        BotonAccion("Validar informe") { aviso(MENSAJE_PENDIENTE) }
        BotonSecundario("Descargar informe") { aviso(MENSAJE_PENDIENTE) }
    }
}
