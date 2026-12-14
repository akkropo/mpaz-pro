package com.example.prueba2.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.prueba2.ui.components.*
import com.example.prueba2.viewmodel.*
import com.example.prueba2.ui.screens.*
import com.example.prueba2.data.remote.SesionApi
import androidx.compose.ui.unit.dp

@Composable
fun AppNavegacion(
    usuariosViewModel: UsuariosViewModel,
    sesionViewModel: SesionViewModel,
    docenteViewModel: DocenteViewModel
) {
    val navController = rememberNavController()
    val usuarioSesion = sesionViewModel.usuarioSesion
    val asignatura = sesionViewModel.asignatura


    fun cerrarSesion() {
        SesionApi.token = null
        SesionApi.curso = null

        sesionViewModel.cerrarSesion()

        navController.navigate("login") {
            popUpTo(navController.graph.id) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }


    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val rolActual = usuarioSesion?.rol

    val rutaInicio = when (rolActual) {
        "ESTUDIANTE" -> "estudiante"
        "DOCENTE" -> "docente"
        "UTP" -> "utp"
        else -> null
    }

    val opciones = when (rolActual) {
        "ESTUDIANTE" -> listOf(
            OpcionBarra("Inicio", "estudiante", Icons.Default.Home),
            OpcionBarra("Aprender", "unidad", Icons.Default.Book),
            OpcionBarra("Materiales", "materiales", Icons.Default.List),
            OpcionBarra("Progreso", "resultado", Icons.Default.Star)
        )

        "DOCENTE" -> listOf(
            OpcionBarra("Inicio", "docente", Icons.Default.Home),
            OpcionBarra("Asignar", "asignar", Icons.Default.Edit),
            OpcionBarra("Material", "catalogoDocente", Icons.Default.Book),
            OpcionBarra("Informes", "informes", Icons.Default.Assessment)
        )

        "UTP" -> listOf(
            OpcionBarra("Inicio", "utp", Icons.Default.Home),
            OpcionBarra("Contenido", "contenido", Icons.Default.Edit),
            OpcionBarra("Revisión", "revision", Icons.Default.CheckCircle)
        )
        else -> emptyList()
    }

    val mostrarBarra = rutaInicio != null &&
            rutaActual != null &&
            rutaActual != "login" &&
            rutaActual != "registroUTP"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Fondo,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                BottomAppBar(containerColor = Blanco) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        opciones.forEach { opcion ->
                            val rutaMarcada = when (rutaActual) {
                                "actividades", "prueba" -> "unidad"
                                "usuarios", "asignaturasUTP" -> "utp"
                                "crearMaterialDocente" -> "catalogoDocente"
                                else -> rutaActual
                            }
                            BotonBarraMPAZ(
                                opcion = opcion,
                                seleccionado = rutaMarcada == opcion.ruta,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (rutaActual != opcion.ruta && rutaInicio != null) {
                                        navController.navigate(opcion.ruta) {
                                            popUpTo(rutaInicio) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            modifier = Modifier.padding(innerPadding),
            navController = navController,
            startDestination = "login",
            enterTransition = { fadeIn(animationSpec = tween(350)) },
            exitTransition = { fadeOut(animationSpec = tween(220)) },
            popEnterTransition = { fadeIn(animationSpec = tween(300)) },
            popExitTransition = { fadeOut(animationSpec = tween(220)) }
        ) {
            composable("login") {
                PantallaLogin(
                    viewModel = usuariosViewModel,
                    onIngresar = { usuario ->
                        val destino = when (usuario.rol) {
                            "ESTUDIANTE" -> "estudiante"
                            "DOCENTE" -> "docente"
                            "UTP" -> "utp"
                            else -> null
                        }
                        if (destino != null) {
                            sesionViewModel.iniciarSesion(usuario)
                            navController.navigate(destino) {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    },
                    onConfiguracionInicial = { navController.navigate("registroUTP") }
                )
            }
            composable("registroUTP") {
                PantallaRegistroInicialUTP(usuariosViewModel) { navController.popBackStack() }
            }


            composable("estudiante") {
                SoloRol(usuarioSesion?.rol, "ESTUDIANTE", ::cerrarSesion) {
                    PantallaEstudiante(
                        nombre = usuarioSesion?.nombre.orEmpty(),

                        idEstudiante = usuarioSesion?.id?.let { "EST-$it" }.orEmpty(),
                        cursoEstudiante = "1A",

                        onAsignatura = { seleccion ->
                            sesionViewModel.seleccionarAsignatura(seleccion)
                            navController.navigate("unidad")
                        },

                        onSalir = ::cerrarSesion
                    )
                }
            }

            composable("unidad",
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(380)
                    )
                }
            ) {
                SoloRol(usuarioSesion?.rol, "ESTUDIANTE", ::cerrarSesion) {
                    PantallaUnidad(
                        asignatura = asignatura,
                        onActividades = { navController.navigate("actividades") },
                        onPrueba = { navController.navigate("prueba") },
                        onVolver = { navController.popBackStack() }
                    )
                }
            }
            composable("actividades") {
                SoloRol(usuarioSesion?.rol, "ESTUDIANTE", ::cerrarSesion) {
                    PantallaActividades(
                        asignatura = asignatura,
                        onPrueba = { navController.navigate("prueba") },
                        onVolver = { navController.popBackStack() }
                    )
                }
            }
            composable("prueba") {
                SoloRol(usuarioSesion?.rol, "ESTUDIANTE", ::cerrarSesion) {
                    PantallaPrueba(
                        asignatura = asignatura,
                        onResultado = { navController.navigate("resultado") },
                        onVolver = { navController.popBackStack() }
                    )
                }
            }
            composable("materiales") {
                SoloRol(usuarioSesion?.rol, "ESTUDIANTE", ::cerrarSesion) {
                    MaterialesScreen(onVolver = { navController.popBackStack() })
                }
            }
            composable("resultado") {
                SoloRol(usuarioSesion?.rol, "ESTUDIANTE", ::cerrarSesion) {
                    PantallaResultado(
                        asignatura = asignatura,
                        onVolver = { navController.popBackStack() },
                        onInicio = {
                            navController.popBackStack("estudiante", inclusive = false)
                        }
                    )
                }
            }
            composable("docente") {
                SoloRol(usuarioSesion?.rol, "DOCENTE", ::cerrarSesion) {
                    PantallaDocente(
                        nombre = usuarioSesion?.nombre.orEmpty(),
                        onEstudiantes = { navController.navigate("alumnos") },
                        onAsignar = { navController.navigate("asignar") },
                        onInformes = { navController.navigate("informes") },
                        onSalir = ::cerrarSesion
                    )
                }
            }
            composable("alumnos") {
                SoloRol(usuarioSesion?.rol, "DOCENTE", ::cerrarSesion) {
                    PantallaAlumnos(docenteViewModel) { navController.popBackStack() }
                }
            }

            composable("asignar") {
                SoloRol(usuarioSesion?.rol, "DOCENTE", ::cerrarSesion) {
                    PantallaAsignar {
                        navController.popBackStack()
                    }
                }
            }


            // Nuevo flujo curricular para crear materiales.
            composable("catalogoDocente") {
                SoloRol(usuarioSesion?.rol, "DOCENTE", ::cerrarSesion) {
                    FlujoCatalogoDocente(
                        autor = usuarioSesion?.nombre.orEmpty(),
                        onVolver = { navController.popBackStack() }
                    )
                }
            }

            // Compatibilidad con navegación que apuntaba a la ruta anterior.
            // También exige seleccionar asignatura y unidad.
            composable("crearMaterialDocente") {
                SoloRol(usuarioSesion?.rol, "DOCENTE", ::cerrarSesion) {
                    FlujoCatalogoDocente(
                        autor = usuarioSesion?.nombre.orEmpty(),
                        onVolver = { navController.popBackStack() }
                    )
                }
            }


            composable("informes") {
                SoloRol(usuarioSesion?.rol, "DOCENTE", ::cerrarSesion) {
                    PantallaInformes(
                        onVolver = { navController.popBackStack() }
                    )
                }
            }

            composable("utp") {
                SoloRol(usuarioSesion?.rol, "UTP", ::cerrarSesion) {
                    PantallaUTP(
                        nombre = usuarioSesion?.nombre.orEmpty(),
                        onAsignaturas = { navController.navigate("asignaturasUTP") },
                        onContenido = { navController.navigate("contenido") },
                        onRevision = { navController.navigate("revision") },
                        onUsuarios = { navController.navigate("usuarios") },
                        onSalir = ::cerrarSesion
                    )
                }
            }
            composable("asignaturasUTP") {
                SoloRol(usuarioSesion?.rol, "UTP", ::cerrarSesion) {
                    PantallaAsignaturasUTP { navController.popBackStack() }
                }
            }

            composable("contenido") {
                SoloRol(
                    usuarioSesion?.rol,
                    "UTP",
                    ::cerrarSesion
                ) {
                    PantallaContenidoUtpReal(
                        nombreUTP = usuarioSesion?.nombre.orEmpty(),
                        onVolver = {
                            navController.popBackStack()
                        }
                    )
                }
            }


            composable("revision") {
                SoloRol(usuarioSesion?.rol, "UTP", ::cerrarSesion) {
                    PantallaRevision(
                        onVolver = { navController.popBackStack() },
                        nombreUTP = usuarioSesion?.nombre.orEmpty()
                    )
                }
            }

            composable("usuarios") {
                SoloRol(usuarioSesion?.rol, "UTP", ::cerrarSesion) {
                    PantallaGestionUsuarios(usuariosViewModel) { navController.popBackStack() }
                }
            }
        }
    }
}

