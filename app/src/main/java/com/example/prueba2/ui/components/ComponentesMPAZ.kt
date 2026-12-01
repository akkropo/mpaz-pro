package com.example.prueba2.ui.components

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

data class OpcionBarra(
    val texto: String,
    val ruta: String,
    val icono: ImageVector
)

@Composable
fun BotonBarraMPAZ(
    opcion: OpcionBarra,
    seleccionado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = opcion.icono,
                contentDescription = opcion.texto,
                tint = if (seleccionado) Azul else Gris,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = opcion.texto,
            color = if (seleccionado) AzulOscuro else Gris,
            fontSize = 11.sp,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
fun SoloRol(
    rolActual: String?,
    rolRequerido: String,
    onDenegado: () -> Unit,
    contenido: @Composable () -> Unit
) {
    if (rolActual == rolRequerido) {
        contenido()
    } else {
        PantallaBase("Acceso restringido", onDenegado) {
            Text("No tienes permiso para acceder a esta pantalla.")
        }
    }
}


@Composable
fun PantallaBase(
    titulo: String,
    onVolver: () -> Unit,
    textoVolver: String = "← Volver",
    contenido: @Composable ColumnScope.((String) -> Unit) -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    Scaffold(
        containerColor = Fondo,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Blanco)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onVolver) {
                    Text(textoVolver, color = Azul, fontWeight = FontWeight.SemiBold)
                }
                Text("MPAZ PRO", color = AzulOscuro, fontWeight = FontWeight.Bold)
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                titulo,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = AzulOscuro
            )
            contenido { mensaje ->
                scope.launch { snackbar.showSnackbar(mensaje) }
            }
        }
    }
}

@Composable
fun BotonAccion(texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Azul)
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
fun BotonSecundario(texto: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(texto, color = AzulOscuro)
    }
}

@Composable
fun Etiqueta(texto: String, fondo: Color = Celeste, color: Color = AzulOscuro) {
    Surface(color = fondo, shape = RoundedCornerShape(50.dp)) {
        Text(
            texto,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun TarjetaInfo(
    titulo: String,
    descripcion: String,
    emoji: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(emoji, fontSize = 32.sp)
            Text(titulo, color = AzulOscuro, fontWeight = FontWeight.Bold)
            Text(descripcion, color = Gris, fontSize = 12.sp)
        }
    }
}

@Composable
fun TarjetaMateria(
    titulo: String,
    emoji: String,
    fondo: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(152.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = fondo)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 44.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                titulo,
                fontWeight = FontWeight.Bold,
                color = AzulOscuro,
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun BloqueBlanco(contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = contenido
        )
    }
}
