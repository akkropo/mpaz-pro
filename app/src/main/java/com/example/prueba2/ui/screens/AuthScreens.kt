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
fun PantallaLogin(
    viewModel: UsuariosViewModel,
    onIngresar: (Usuario) -> Unit,
    onConfiguracionInicial: () -> Unit
) {
    var nombreUsuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { viewModel.refrescarUsuarios() }

    Scaffold(containerColor = Fondo, snackbarHost = { SnackbarHost(snackbar) }) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🏫", fontSize = 74.sp)
            Text(
                "MPAZ PRO 1.º",
                style = MaterialTheme.typography.headlineLarge,
                color = AzulOscuro,
                fontWeight = FontWeight.ExtraBold
            )
            Text("Aprendemos juntos", color = Gris)
            Spacer(Modifier.height(28.dp))
            BloqueBlanco {
                Text("¡Bienvenido!", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, color = AzulOscuro)
                Text("Inicia sesión para continuar", color = Gris)
                OutlinedTextField(
                    value = nombreUsuario, onValueChange = { nombreUsuario = it },
                    label = { Text("Nombre de usuario") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clave, onValueChange = { clave = it },
                    label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                BotonAccion("Ingresar") {
                    viewModel.iniciarSesion(nombreUsuario, clave) { usuario, mensaje ->
                        if (usuario != null) onIngresar(usuario)
                        else scope.launch { snackbar.showSnackbar(mensaje ?: "Error al iniciar sesión.") }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (viewModel.necesitaPrimerUTP) {
                BotonSecundario("Crear primer administrador UTP", onConfiguracionInicial)
            }
            Text("Escuela Escritora Marcela Paz · Versión de evaluación",
                fontSize = 12.sp, color = Gris, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun PantallaRegistroInicialUTP(viewModel: UsuariosViewModel, onVolver: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var nombreUsuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var guardado by remember { mutableStateOf(false) }

    PantallaBase("Configuración inicial", onVolver) { aviso ->
        Etiqueta("Administrador UTP", AmarilloClaro)
        Text("Registra el primer administrador ficticio para gestionar cuentas.")
        if (!guardado) {
            BloqueBlanco {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre completo") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nombreUsuario, onValueChange = { nombreUsuario = it },
                    label = { Text("Nombre de usuario") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = clave, onValueChange = { clave = it },
                    label = { Text("Contraseña de prueba") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth())
                BotonAccion("Guardar administrador") {
                    viewModel.crearPrimerUTP(nombre, nombreUsuario, clave) { exito, mensaje ->
                        if (exito) guardado = true else aviso(mensaje)
                    }
                }
            }
        } else {
            BloqueBlanco {
                Text("✅ Guardado correctamente.", color = Color(0xFF15803D))
                BotonAccion("Volver al login", onVolver)
            }
        }
    }
}
