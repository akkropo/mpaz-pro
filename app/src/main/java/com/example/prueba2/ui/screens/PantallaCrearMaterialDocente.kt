
package com.example.prueba2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prueba2.data.remote.NuevoMaterialRequest
import com.example.prueba2.viewmodel.CrearMaterialViewModel

@Composable
fun PantallaCrearMaterialDocente(
    autor: String,
    onVolver: () -> Unit,
    vm: CrearMaterialViewModel = viewModel(),
    asignaturaSeleccionada: String? = null,
    unidadSeleccionada: String? = null
) {

    // DATOS GENERALES
    var curso by rememberSaveable {
        mutableStateOf("1A")
    }

    // VALORES PARA COMPATIBILIDAD CON NAVEGACION ANTERIOR
    var asignaturaManual by rememberSaveable {
        mutableStateOf("Matemática")
    }

    var unidadManual by rememberSaveable {
        mutableStateOf("Unidad 1")
    }

    // DATOS RECIBIDOS DESDE LA NUEVA NAVEGACION
    val asignatura = asignaturaSeleccionada ?: asignaturaManual
    val unidad = unidadSeleccionada ?: unidadManual

    // DATOS DEL MATERIAL
    var codigoOA by rememberSaveable {
        mutableStateOf("")
    }

    var objetivo by rememberSaveable {
        mutableStateOf("")
    }

    var titulo by rememberSaveable {
        mutableStateOf("")
    }

    var explicacion by rememberSaveable {
        mutableStateOf("")
    }

    // VALIDACION DEL FORMULARIO
    val formularioValido = listOf(
        curso,
        asignatura,
        unidad,
        codigoOA,
        objetivo,
        titulo,
        explicacion,
        autor
    ).all { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // VOLVER
        TextButton(onClick = onVolver) {
            Text("← Volver")
        }

        // TITULO
        Text(
            text = "Crear material educativo",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Completa los datos para enviar contenido a UTP."
        )

        // CURSO
        Text(
            text = "Curso",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            RadioButton(
                selected = curso == "1A",
                onClick = { curso = "1A" }
            )

            Text("1.º Básico A")

            Spacer(Modifier.width(12.dp))

            RadioButton(
                selected = curso == "1B",
                onClick = { curso = "1B" }
            )

            Text("1.º Básico B")
        }

        // ASIGNATURA
        OutlinedTextField(
            value = asignatura,
            onValueChange = {
                if (asignaturaSeleccionada == null) {
                    asignaturaManual = it
                }
            },
            label = {
                Text("Asignatura")
            },
            readOnly = asignaturaSeleccionada != null,
            supportingText = {
                if (asignaturaSeleccionada != null) {
                    Text("Asignatura seleccionada previamente")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // UNIDAD
        OutlinedTextField(
            value = unidad,
            onValueChange = {
                if (unidadSeleccionada == null) {
                    unidadManual = it
                }
            },
            label = {
                Text("Unidad")
            },
            readOnly = unidadSeleccionada != null,
            supportingText = {
                if (unidadSeleccionada != null) {
                    Text("Unidad correspondiente a la asignatura")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // OBJETIVO DE APRENDIZAJE
        OutlinedTextField(
            value = codigoOA,
            onValueChange = {
                codigoOA = it
            },
            label = {
                Text("Código del OA")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = objetivo,
            onValueChange = {
                objetivo = it
            },
            label = {
                Text("Objetivo de aprendizaje")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // TITULO DEL MATERIAL
        OutlinedTextField(
            value = titulo,
            onValueChange = {
                titulo = it
            },
            label = {
                Text("Título del material")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // EXPLICACION
        OutlinedTextField(
            value = explicacion,
            onValueChange = {
                explicacion = it
            },
            label = {
                Text("Explicación del contenido")
            },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        // DOCENTE RESPONSABLE
        Text(
            text = "Docente responsable: $autor"
        )

        // GUARDAR BORRADOR EN SPRING BOOT
        Button(
            onClick = {

                vm.guardar(
                    NuevoMaterialRequest(
                        curso = curso,
                        asignatura = asignatura.trim(),
                        unidad = unidad.trim(),
                        codigoObjetivo = codigoOA.trim(),
                        objetivoAprendizaje = objetivo.trim(),
                        titulo = titulo.trim(),
                        explicacion = explicacion.trim(),
                        autor = autor
                    )
                )
            },
            enabled = formularioValido &&
                    !vm.guardando &&
                    vm.material == null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar borrador")
        }

        // ENVIAR MATERIAL A UTP
        if (vm.material?.estado == "BORRADOR") {

            OutlinedButton(
                onClick = {
                    vm.enviarRevision()
                },
                enabled = !vm.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar a revisión UTP")
            }
        }

        // INDICADOR DE CARGA
        if (vm.guardando) {
            CircularProgressIndicator()
        }

        // MENSAJE DE EXITO
        if (vm.mensaje.isNotBlank()) {
            Text(
                text = vm.mensaje
            )
        }

        // MENSAJE DE ERROR
        if (vm.error.isNotBlank()) {
            Text(
                text = vm.error,
                color = MaterialTheme.colorScheme.error
            )
        }

        // CREAR OTRO MATERIAL
        if (vm.material != null && !vm.guardando) {

            OutlinedButton(
                onClick = {

                    vm.reiniciar()

                    codigoOA = ""
                    objetivo = ""
                    titulo = ""
                    explicacion = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear otro material")
            }
        }
    }
}
