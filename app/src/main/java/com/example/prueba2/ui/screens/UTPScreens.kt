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
import com.example.prueba2.viewmodel.RevisionUTPViewModel

@Composable
fun PantallaUTP(
    nombre: String,
    onAsignaturas: () -> Unit,
    onContenido: () -> Unit,
    onRevision: () -> Unit,
    onUsuarios: () -> Unit,
    onSalir: () -> Unit
) {
    PantallaBase("Panel administrador UTP", onSalir, "Cerrar sesión") { aviso ->
        BloqueBlanco {
            Text("👨‍💼 ¡Hola, $nombre!", style = MaterialTheme.typography.titleLarge,
                color = AzulOscuro, fontWeight = FontWeight.Bold)
            Text("Gestión de contenidos educativos", color = Gris)
        }
        Text("Administración", fontWeight = FontWeight.Bold, color = AzulOscuro)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaInfo("Asignaturas", "Unidades y OA", "📚", Celeste,
                onClick = onAsignaturas, modifier = Modifier.weight(1f))
            TarjetaInfo("Crear", "Contenido", "📝", Lila,
                onClick = onContenido, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaInfo("Revisar", "Publicación", "✅", AmarilloClaro,
                onClick = onRevision, modifier = Modifier.weight(1f))
            TarjetaInfo("Usuarios", "Room / SQLite", "👥", VerdeClaro,
                onClick = onUsuarios, modifier = Modifier.weight(1f))
        }
    }
}


@Composable
fun PantallaAsignaturasUTP(onVolver: () -> Unit) {
    val asignaturas = listOf(
        "Lenguaje y Comunicación",
        "Matemática",
        "Ciencias Naturales",
        "Historia, Geografía y Ciencias Sociales"
    )

    var asignaturaElegida by remember { mutableStateOf(asignaturas.first()) }
    var nombreUnidad by remember { mutableStateOf("") }
    var codigoOA by remember { mutableStateOf("") }
    var descripcionOA by remember { mutableStateOf("") }
    var ejeCurricular by remember { mutableStateOf("") }
    var referencia by remember { mutableStateOf("") }
    var versionReferencia by remember { mutableStateOf("") }
    var modoEdicion by remember { mutableStateOf(false) }
    val objetivoReferencia = if (asignaturaElegida.startsWith("Historia")) {
        obtenerObjetivo("Historia")
    } else {
        obtenerObjetivo(asignaturaElegida)
    }

    fun limpiarFormulario() {
        nombreUnidad = ""
        codigoOA = ""
        descripcionOA = ""
        ejeCurricular = ""
        referencia = ""
        versionReferencia = ""
        modoEdicion = false
    }

    fun cargarEjemplo() {
        nombreUnidad = "Unidad 1"
        codigoOA = ""
        descripcionOA = objetivoReferencia
        ejeCurricular = ""
        referencia = ""
        versionReferencia = ""
        modoEdicion = true
    }

    PantallaBase("Asignaturas, unidades y OA", onVolver) { aviso ->
        Etiqueta("Módulo demostrativo · Sin guardado real", AmarilloClaro)
        Text(
            "La jefatura UTP puede consultar las cuatro asignaturas y preparar " +
                    "unidades y Objetivos de Aprendizaje (OA).",
            color = Gris
        )

        BloqueBlanco {
            Text(
                "1. Seleccionar asignatura",
                fontWeight = FontWeight.Bold,
                color = AzulOscuro
            )
            asignaturas.forEach { asignatura ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = asignaturaElegida == asignatura,
                        onClick = {
                            if (asignaturaElegida != asignatura) {
                                asignaturaElegida = asignatura
                                limpiarFormulario()
                            }
                        }
                    )
                    Text(
                        text = asignatura,
                        color = Texto,
                        modifier = Modifier.clickable {
                            if (asignaturaElegida != asignatura) {
                                asignaturaElegida = asignatura
                                limpiarFormulario()
                            }
                        }
                    )
                }
            }
        }

        BloqueBlanco {
            Text(
                "2. Unidad disponible (ejemplo)",
                fontWeight = FontWeight.Bold,
                color = AzulOscuro
            )
            Text("Unidad 1 · Ejemplo ilustrativo", color = Texto)
            Text(
                "Objetivo referencial: $objetivoReferencia",
                color = Gris,
                fontSize = 13.sp
            )
            Etiqueta("Borrador de demostración", AmarilloClaro)
            BotonSecundario("Editar unidad de ejemplo") { cargarEjemplo() }
        }

        BloqueBlanco {
            Text(
                "3. Formulario de unidad y OA",
                fontWeight = FontWeight.Bold,
                color = AzulOscuro
            )
            Etiqueta(
                if (modoEdicion) "Editando ejemplo" else "Nueva unidad",
                Celeste
            )
            OutlinedTextField(
                value = nombreUnidad,
                onValueChange = { nombreUnidad = it },
                label = { Text("Nombre de la unidad") },
                placeholder = { Text("Ej.: Unidad 1") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = codigoOA,
                onValueChange = { codigoOA = it },
                label = { Text("Código OA oficial") },
                placeholder = { Text("Ingresar código verificado") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = descripcionOA,
                onValueChange = { descripcionOA = it },
                label = { Text("Descripción del OA") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            OutlinedTextField(
                value = ejeCurricular,
                onValueChange = { ejeCurricular = it },
                label = { Text("Eje curricular") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = referencia,
                onValueChange = { referencia = it },
                label = { Text("Recurso o referencia curricular") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = versionReferencia,
                onValueChange = { versionReferencia = it },
                label = { Text("Fecha o versión de referencia") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text(
                "Los códigos OA y las referencias deben corresponder al " +
                        "Currículum Nacional. Estos datos no se almacenan en esta entrega.",
                fontSize = 12.sp,
                color = Gris
            )
        }

        BotonAccion(if (modoEdicion) "Actualizar unidad y OA" else "Guardar unidad y OA") {
            if (nombreUnidad.isBlank() || descripcionOA.isBlank()) {
                aviso("Completa el nombre de la unidad y la descripción del OA.")
            } else {
                aviso(MENSAJE_PENDIENTE)
            }
        }
        BotonSecundario("Nueva unidad") { limpiarFormulario() }
    }
}


@Composable
fun PantallaContenido(onVolver: () -> Unit) {
    var asignatura by remember { mutableStateOf("Lenguaje y Comunicación") }
    var unidad by remember { mutableStateOf("Unidad 1") }
    var titulo by remember { mutableStateOf("") }
    var objetivo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var tipoContenido by remember { mutableStateOf("Explicación") }

    PantallaBase("Crear / editar contenido", onVolver) { aviso ->
        Etiqueta("Borrador · Demostración", AmarilloClaro)
        BloqueBlanco {
            Text("Información del contenido", fontWeight = FontWeight.Bold, color = AzulOscuro)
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
                value = titulo, onValueChange = { titulo = it },
                label = { Text("Título del contenido") }, modifier = Modifier.fillMaxWidth()
            )

            Text("Tipo de contenido", fontWeight = FontWeight.SemiBold, color = AzulOscuro)
            listOf("Explicación", "Actividad", "Prueba final").forEach { tipo ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = tipoContenido == tipo,
                        onClick = { tipoContenido = tipo }
                    )
                    Text(tipo)
                }
            }

            OutlinedTextField(
                value = descripcion, onValueChange = { descripcion = it },
                label = { Text("Descripción o explicación") }, minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Text("Recursos complementarios", fontWeight = FontWeight.Bold, color = AzulOscuro)
        BotonSecundario("🖼️ Agregar imagen") { aviso(MENSAJE_PENDIENTE) }
        BotonSecundario("🔊 Agregar audio") { aviso(MENSAJE_PENDIENTE) }
        BotonSecundario("🎥 Agregar video") { aviso(MENSAJE_PENDIENTE) }
        BotonAccion("Guardar como borrador") { aviso(MENSAJE_PENDIENTE) }
    }
}


@Composable
fun PantallaRevision(
    onVolver: () -> Unit,
    nombreUTP: String = "JefaturaUTP",
    vm: RevisionUTPViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel()
) {
    PantallaBase("Revisión y publicación", onVolver) { aviso ->

        Etiqueta("Contenidos desde MySQL", AmarilloClaro)

        Text(
            "Contenidos en revisión",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = AzulOscuro
        )

        if (vm.cargando) {
            CircularProgressIndicator()
            Text("Consultando materiales...")
        }

        if (vm.error.isNotBlank()) {
            Text(
                vm.error,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (vm.mensaje.isNotBlank()) {
            Text(
                vm.mensaje,
                color = AzulOscuro
            )
        }

        OutlinedButton(
            onClick = { vm.cargarMateriales() },
            enabled = !vm.cargando && vm.procesandoId == null
        ) {
            Text("Actualizar lista")
        }

        if (!vm.cargando && vm.materiales.isEmpty()
            && vm.error.isBlank()
        ) {
            BloqueBlanco {
                Text(
                    "No hay materiales pendientes de revisión o publicación."
                )
            }
        }

        vm.materiales.forEach { material ->

            BloqueBlanco {

                Text(
                    material.titulo ?: "Material sin título",
                    color = AzulOscuro,
                    fontWeight = FontWeight.Bold
                )

                Etiqueta(
                    if (material.estado == "EN_REVISION")
                        "En revisión"
                    else
                        "Autorizado",
                    AmarilloClaro
                )

                Text(
                    "Asignatura: ${material.asignatura.orEmpty()}",
                    color = Gris
                )

                Text(
                    "Curso: ${material.curso.orEmpty()}",
                    color = Gris
                )

                Text(
                    "Unidad: ${material.unidad.orEmpty()}",
                    color = Gris
                )

                Text(
                    "OA: ${material.codigoObjetivo.orEmpty()}",
                    color = Gris
                )

                Text(
                    material.objetivoAprendizaje.orEmpty(),
                    color = AzulOscuro
                )

                Text(
                    material.explicacion.orEmpty(),
                    color = Gris
                )

                Text(
                    "Docente: ${material.autor ?: "No indicado"}",
                    color = Gris,
                    fontSize = 12.sp
                )

                if (material.estado == "EN_REVISION") {

                    Button(
                        onClick = {
                            vm.autorizar(
                                material.id,
                                nombreUTP.ifBlank { "JefaturaUTP" }
                            )
                        },
                        enabled = vm.procesandoId == null
                    ) {
                        Text("Autorizar contenido")
                    }
                }

                if (material.estado == "AUTORIZADO") {

                    Text(
                        "Autorizado por: ${
                            material.utpResponsable ?: "UTP"
                        }",
                        color = Gris
                    )

                    if (vm.procesandoId == null) {
                        BotonSecundario("Publicar contenido") {
                            vm.publicar(material.id)
                        }
                    }
                }

                if (vm.procesandoId == material.id) {
                    CircularProgressIndicator()
                    Text("Procesando solicitud...")
                }
            }
        }
    }
}

