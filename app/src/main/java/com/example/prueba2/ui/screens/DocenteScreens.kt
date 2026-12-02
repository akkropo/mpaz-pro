package com.example.prueba2.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prueba2.ui.components.*
import com.example.prueba2.viewmodel.InformeDocenteViewModel

@Composable
fun PantallaDocente(
    nombre: String,
    onEstudiantes: () -> Unit,
    onAsignar: () -> Unit,
    onInformes: () -> Unit,
    onSalir: () -> Unit
) {
    PantallaBase("Panel docente", onSalir, "Cerrar sesión") { _ ->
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
                    RadioButton(selected = tipoActividad == tipo, onClick = { tipoActividad = tipo })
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
fun PantallaInformes(
    onVolver: () -> Unit,
    vm: InformeDocenteViewModel = viewModel()
) {
    val context = LocalContext.current
    var observacion by rememberSaveable { mutableStateOf("") }
    var menuEstudiantes by remember { mutableStateOf(false) }
    var menuObjetivos by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.cargarCurso("1A") }

    val alumno = vm.estudiantes.firstOrNull { it.id == vm.estudianteIdSeleccionado }
    val resultados = vm.resultadosFiltrados()
    val totalPreguntas = resultados.sumOf { it.totalPreguntas }
    val totalCorrectas = resultados.sumOf { it.respuestasCorrectas }
    val objetivos = vm.objetivosRegistrados()

    PantallaBase("Informe pedagógico", onVolver) { aviso ->
        Etiqueta("Resultados desde MySQL · ${vm.curso}", Celeste)
        BloqueBlanco {
            Text("Consulta de resultados", fontWeight = FontWeight.Bold, color = AzulOscuro)
            Text("Selecciona un curso", color = Gris)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = vm.curso == "1A",
                    onClick = { if (vm.curso != "1A") vm.cargarCurso("1A") },
                    label = { Text("1.º A") }
                )
                FilterChip(
                    selected = vm.curso == "1B",
                    onClick = { if (vm.curso != "1B") vm.cargarCurso("1B") },
                    label = { Text("1.º B") }
                )
            }

            if (vm.cargando) {
                CircularProgressIndicator()
                Text("Cargando estudiantes y resultados...", color = Gris)
            }

            vm.error?.let { mensaje ->
                Text(mensaje, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = { vm.cargarCurso(vm.curso) }) {
                    Text("Reintentar")
                }
            }

            if (!vm.cargando && vm.error == null) {
                if (vm.estudiantes.isEmpty()) {
                    Text("No hay estudiantes registrados en MySQL para ${vm.curso}.", color = Gris)
                } else {
                    Text("Estudiante", color = AzulOscuro, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { menuEstudiantes = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(alumno?.let { "${it.nombre} (${it.nombreUsuario})" }
                                ?: "Seleccionar estudiante")
                            Spacer(Modifier.weight(1f))
                            Text("▾")
                        }
                        DropdownMenu(
                            expanded = menuEstudiantes,
                            onDismissRequest = { menuEstudiantes = false }
                        ) {
                            vm.estudiantes.forEach { estudiante ->
                                DropdownMenuItem(
                                    text = { Text("${estudiante.nombre} (${estudiante.nombreUsuario})") },
                                    onClick = {
                                        vm.seleccionarEstudiante(estudiante.id)
                                        menuEstudiantes = false
                                        observacion = ""
                                    }
                                )
                            }
                        }
                    }

                    Text("Objetivo de Aprendizaje registrado", color = AzulOscuro,
                        fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { menuObjetivos = true },
                            enabled = objetivos.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(vm.objetivoSeleccionado ?: "Todos los objetivos registrados")
                            Spacer(Modifier.weight(1f))
                            Text("▾")
                        }
                        DropdownMenu(
                            expanded = menuObjetivos,
                            onDismissRequest = { menuObjetivos = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todos los objetivos registrados") },
                                onClick = {
                                    vm.seleccionarObjetivo(null)
                                    menuObjetivos = false
                                }
                            )
                            objetivos.forEach { objetivo ->
                                DropdownMenuItem(
                                    text = { Text(objetivo) },
                                    onClick = {
                                        vm.seleccionarObjetivo(objetivo)
                                        menuObjetivos = false
                                    }
                                )
                            }
                        }
                    }

                    if (resultados.isEmpty()) {
                        Text("Este estudiante todavía no tiene evaluaciones registradas " +
                                "para esta selección.", color = Gris)
                    } else {
                        Text("Evaluaciones registradas: ${resultados.size}", color = AzulOscuro)
                        Text("Respuestas correctas: $totalCorrectas de $totalPreguntas")
                        Text("Resultado global: ${vm.porcentajeGlobal()}%",
                            fontWeight = FontWeight.Bold, color = AzulOscuro)
                        LinearProgressIndicator(
                            progress = { vm.porcentajeGlobal() / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Indicador de apoyo (referencia 70%): " +
                                if (vm.porcentajeGlobal() >= 70) "desempeño satisfactorio"
                                else "requiere refuerzo", color = Gris)
                        Text("Detalle de evaluaciones", fontWeight = FontWeight.Bold,
                            color = AzulOscuro)
                        resultados.forEach { evaluacion ->
                            HorizontalDivider()
                            Text("${evaluacion.asignatura} · ${evaluacion.unidad}",
                                fontWeight = FontWeight.SemiBold)
                            Text("${evaluacion.respuestasCorrectas}/${evaluacion.totalPreguntas} " +
                                    "correctas · ${evaluacion.porcentaje}% · intento ${evaluacion.intento}")
                            Text(evaluacion.objetivoAprendizaje.orEmpty(), color = Gris)
                            Text("Fecha: ${evaluacion.fechaRealizacion.orEmpty().substringBefore('T')}",
                                color = Gris, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        BloqueBlanco {
            Text("Observaciones docentes", fontWeight = FontWeight.Bold, color = AzulOscuro)
            OutlinedTextField(
                value = observacion,
                onValueChange = { observacion = it },
                label = { Text("Observación pedagógica") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Text("La observación se incluye al compartir, pero aún no se guarda en MySQL.",
                fontSize = 12.sp, color = Gris)
        }

        BotonAccion("Compartir informe") {
            if (alumno == null) {
                aviso("Selecciona un estudiante.")
            } else if (resultados.isEmpty()) {
                aviso("Aún no hay resultados para generar un informe.")
            } else {
                val texto = vm.textoInforme(observacion)
                val compartir = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, texto)
                }
                try {
                    context.startActivity(Intent.createChooser(compartir, "Compartir informe MPAZ"))
                } catch (_: Exception) {
                    aviso("No se encontró una aplicación para compartir el informe.")
                }
            }
        }
        BotonSecundario("Actualizar resultados") { vm.cargarCurso(vm.curso) }
    }
}
