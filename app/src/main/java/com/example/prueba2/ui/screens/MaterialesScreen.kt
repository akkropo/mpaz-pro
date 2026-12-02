package com.example.prueba2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prueba2.viewmodel.MaterialesViewModel

@Composable
fun MaterialesScreen(
    onVolver: () -> Unit,
    vm: MaterialesViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onVolver) {
            Text("← Volver")
        }

        Text(
            text = "Materiales publicados",
            style = MaterialTheme.typography.headlineSmall
        )
        Text("Descarga los contenidos para leerlos sin internet")

        if (vm.cargando) {
            CircularProgressIndicator()
            Text("Consultando el servidor...")
        }

        if (vm.error != null) {
            Text(vm.error.orEmpty(), color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = { vm.cargarMateriales() }) {
                Text("Reintentar conexión")
            }
        }

        if (vm.mensaje != null) {
            Text(vm.mensaje.orEmpty())
        }

        if (!vm.cargando && vm.error == null && vm.materiales.isEmpty()) {
            Text("Todavía no hay materiales publicados.")
        }

        vm.materiales.forEach { material ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = material.titulo ?: "Sin título",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Asignatura: ${material.asignatura ?: "-"}")
                    Text("Curso: ${material.curso ?: "-"}")
                    Text("Unidad: ${material.unidad ?: "-"}")
                    Text(material.objetivoAprendizaje.orEmpty())
                    Text(material.explicacion.orEmpty())

                    val yaGuardado = vm.descargados.any { it.id == material.id }
                    Button(
                        onClick = { vm.descargar(material) },
                        enabled = vm.guardandoId == null && !yaGuardado
                    ) {
                        Text(
                            when {
                                vm.guardandoId == material.id -> "Guardando..."
                                yaGuardado -> "✓ Guardado en el teléfono"
                                else -> "Descargar para usar sin internet"
                            }
                        )
                    }
                }
            }
        }

        HorizontalDivider()
        Text(
            text = "Mis materiales descargados",
            style = MaterialTheme.typography.titleLarge
        )
        Text("Estos archivos se pueden abrir aunque el servidor no responda.")

        if (vm.descargados.isEmpty()) {
            Text("Todavía no has descargado materiales.")
        }

        vm.descargados.forEach { material ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = material.titulo ?: "Sin título",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("${material.asignatura.orEmpty()} · ${material.curso.orEmpty()}")

                    OutlinedButton(
                        onClick = {
                            if (vm.materialAbiertoId == material.id) {
                                vm.cerrarDescargado()
                            } else {
                                vm.abrirDescargado(material.id)
                            }
                        }
                    ) {
                        Text(
                            if (vm.materialAbiertoId == material.id) "Cerrar lectura"
                            else "Abrir sin conexión"
                        )
                    }

                    if (vm.materialAbiertoId == material.id) {
                        Text(vm.contenidoAbierto.orEmpty())
                    }

                    TextButton(
                        onClick = { vm.eliminarDescargado(material.id) },
                        enabled = vm.guardandoId == null
                    ) {
                        Text("Quitar descarga")
                    }
                }
            }
        }
    }
}
