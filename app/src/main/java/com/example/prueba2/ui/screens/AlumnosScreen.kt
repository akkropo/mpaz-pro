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
fun PantallaAlumnos(viewModel: DocenteViewModel, onVolver: () -> Unit) {
    PantallaBase("Estudiantes por curso", onVolver) {
        Etiqueta("Datos ficticios incorporados en Kotlin", Celeste)
        Text("Selecciona el curso para consultar su listado.", color = Gris)
        BloqueBlanco {
            listOf(AlumnosFicticios.PRIMERO_A, AlumnosFicticios.PRIMERO_B).forEach { curso ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = viewModel.cursoSeleccionado == curso,
                        onClick = { viewModel.seleccionarCurso(curso) }
                    )
                    Text(curso, modifier = Modifier.clickable { viewModel.seleccionarCurso(curso) })
                }
            }
        }
        Text("${viewModel.cursoSeleccionado} · ${viewModel.alumnosDelCurso.size} estudiantes",
            color = AzulOscuro, fontWeight = FontWeight.Bold)
        viewModel.alumnosDelCurso.forEach { alumno ->
            BloqueBlanco {
                Text("${alumno.id} · ${alumno.nombre}", color = AzulOscuro,
                    fontWeight = FontWeight.SemiBold)
                Text(alumno.curso, color = Gris)
            }
        }
    }
}
