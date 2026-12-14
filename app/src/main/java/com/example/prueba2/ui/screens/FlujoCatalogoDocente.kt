
package com.example.prueba2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prueba2.viewmodel.CatalogoViewModel

@Composable
fun FlujoCatalogoDocente(
    autor: String,
    onVolver: () -> Unit,
    vm: CatalogoViewModel = viewModel()
) {
    // 0: Asignaturas
    // 1: Unidades
    // 2: Acciones
    // 3: Crear material
    var paso by rememberSaveable {
        mutableIntStateOf(0)
    }

    val asignatura = vm.asignaturaSeleccionada
    val unidad = vm.unidadSeleccionada

    // FORMULARIO REAL EXISTENTE
    if (paso == 3 && asignatura != null && unidad != null) {
        PantallaCrearMaterialDocente(
            autor = autor,
            asignaturaSeleccionada = asignatura.nombre,
            unidadSeleccionada = unidad.nombre,
            onVolver = { paso = 2 }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        TextButton(
            onClick = {
                when (paso) {
                    0 -> onVolver()
                    1 -> {
                        vm.volverAAsignaturas()
                        paso = 0
                    }
                    2 -> paso = 1
                    else -> onVolver()
                }
            }
        ) {
            Text("← Volver")
        }

        when (paso) {

            // SELECCIONAR ASIGNATURA
            0 -> {
                Text(
                    text = "Mis asignaturas",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    "Selecciona una asignatura para gestionar sus unidades."
                )

                if (vm.cargandoAsignaturas) {
                    CircularProgressIndicator()
                }

                if (vm.errorAsignaturas.isNotBlank()) {
                    Text(
                        vm.errorAsignaturas,
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(
                        onClick = { vm.cargarAsignaturas() }
                    ) {
                        Text("Reintentar")
                    }
                }

                vm.asignaturas.forEach { item ->
                    ElevatedCard(
                        onClick = {
                            vm.seleccionarAsignatura(item)
                            paso = 1
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                item.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Ver unidades →")
                        }
                    }
                }
            }

            // SELECCIONAR UNIDAD
            1 -> {
                Text(
                    asignatura?.nombre ?: "Asignatura",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text("Selecciona una unidad")

                if (vm.cargandoUnidades) {
                    CircularProgressIndicator()
                }

                if (vm.errorUnidades.isNotBlank()) {
                    Text(
                        vm.errorUnidades,
                        color = MaterialTheme.colorScheme.error
                    )

                    OutlinedButton(
                        onClick = { vm.recargarUnidades() }
                    ) {
                        Text("Reintentar")
                    }
                }

                vm.unidades.forEach { item ->
                    ElevatedCard(
                        onClick = {
                            vm.seleccionarUnidad(item)
                            paso = 2
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                item.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Gestionar unidad →")
                        }
                    }
                }
            }

            // ACCIONES DE LA UNIDAD
            2 -> {
                Text(
                    text = asignatura?.nombre.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = unidad?.nombre.orEmpty(),
                    style = MaterialTheme.typography.titleLarge
                )

                HorizontalDivider()

                Text(
                    "Acciones disponibles",
                    style = MaterialTheme.typography.titleMedium
                )

                ElevatedCard(
                    onClick = { paso = 3 },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            "📘 Crear material educativo",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Crear un borrador y enviarlo a revisión UTP."
                        )
                    }
                }

                Text(
                    "Asignatura y unidad seleccionadas desde MySQL.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
