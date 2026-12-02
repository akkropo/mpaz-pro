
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
    vm: CrearMaterialViewModel = viewModel()
) {
    var curso by rememberSaveable { mutableStateOf("1A") }
    var asignatura by rememberSaveable { mutableStateOf("Matemática") }
    var unidad by rememberSaveable { mutableStateOf("Unidad 1") }
    var codigoOA by rememberSaveable { mutableStateOf("") }
    var objetivo by rememberSaveable { mutableStateOf("") }
    var titulo by rememberSaveable { mutableStateOf("") }
    var explicacion by rememberSaveable { mutableStateOf("") }

    val formularioValido = listOf(
        asignatura, unidad, codigoOA,
        objetivo, titulo, explicacion, autor
    ).all { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onVolver) {
            Text("← Volver")
        }

        Text(
            "Crear material educativo",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("Completa los datos para enviar contenido a UTP.")

        Text(
            "Curso",
            style = MaterialTheme.typography.titleMedium
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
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

        OutlinedTextField(
            value = asignatura,
            onValueChange = { asignatura = it },
            label = { Text("Asignatura") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = unidad,
            onValueChange = { unidad = it },
            label = { Text("Unidad") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = codigoOA,
            onValueChange = { codigoOA = it },
            label = { Text("Código del OA") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = objetivo,
            onValueChange = { objetivo = it },
            label = { Text("Objetivo de aprendizaje") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título del material") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = explicacion,
            onValueChange = { explicacion = it },
            label = { Text("Explicación del contenido") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Docente responsable: $autor")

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

        if (vm.material?.estado == "BORRADOR") {
            OutlinedButton(
                onClick = { vm.enviarRevision() },
                enabled = !vm.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar a revisión UTP")
            }
        }

        if (vm.guardando) {
            CircularProgressIndicator()
        }

        if (vm.mensaje.isNotBlank()) {
            Text(vm.mensaje)
        }

        if (vm.error.isNotBlank()) {
            Text(
                vm.error,
                color = MaterialTheme.colorScheme.error
            )
        }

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
