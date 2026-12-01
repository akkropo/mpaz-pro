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
fun PantallaGestionUsuarios(viewModel: UsuariosViewModel, onVolver: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var nombreUsuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("ESTUDIANTE") }
    var idEditando by remember { mutableStateOf<Int?>(null) }
    val usuarios = viewModel.usuarios

    LaunchedEffect(Unit) { viewModel.refrescarUsuarios() }

    fun limpiar() {
        nombre = ""
        nombreUsuario = ""
        clave = ""
        rol = "ESTUDIANTE"
        idEditando = null
    }

    PantallaBase("Gestión de usuarios", onVolver) { aviso ->
        Etiqueta("Base de datos local · Room", VerdeClaro)
        Text("Registrar, consultar, modificar y eliminar usuarios.", color = Gris)
        BloqueBlanco {
            Text("Datos del usuario", fontWeight = FontWeight.Bold, color = AzulOscuro)
            OutlinedTextField(value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre completo") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nombreUsuario, onValueChange = { nombreUsuario = it },
                label = { Text("Nombre de usuario") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = clave, onValueChange = { clave = it },
                label = { Text(if (idEditando == null) "Contraseña" else "Nueva contraseña (opcional)") },
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Text("Tipo de usuario", fontWeight = FontWeight.SemiBold)
            listOf("ESTUDIANTE", "DOCENTE", "UTP").forEach { tipo ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = rol == tipo, onClick = { rol = tipo })
                    Text(when (tipo) {
                        "ESTUDIANTE" -> "Estudiante"
                        "DOCENTE" -> "Docente"
                        else -> "Administrador UTP"
                    })
                }
            }
            BotonAccion(if (idEditando == null) "Guardar usuario" else "Actualizar usuario") {
                viewModel.guardarUsuario(idEditando, nombre, nombreUsuario, clave, rol) { exito, mensaje ->
                    if (exito) limpiar()
                    aviso(mensaje)
                }
            }
            if (idEditando != null) {
                BotonSecundario("Cancelar edición") { limpiar() }
            }
        }
        Text("Usuarios registrados: ${usuarios.size}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold, color = AzulOscuro)
        if (usuarios.isEmpty()) Text("Todavía no hay usuarios registrados.")
        usuarios.forEach { usuario ->
            BloqueBlanco {
                Text(usuario.nombre, color = AzulOscuro, fontWeight = FontWeight.Bold)
                Text("Usuario: ${usuario.nombreUsuario}", color = Gris)
                Etiqueta(usuario.rol, Celeste)
                Text("ID: ${usuario.id}", color = Gris, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        idEditando = usuario.id
                        nombre = usuario.nombre
                        nombreUsuario = usuario.nombreUsuario
                        clave = ""
                        rol = usuario.rol
                    }) { Text("Editar") }
                    Button(onClick = {
                        viewModel.eliminarUsuario(usuario) { exito, mensaje ->
                            if (exito && idEditando == usuario.id) limpiar()
                            aviso(mensaje)
                        }
                    }) { Text("Eliminar") }
                }
            }
        }
    }
}
