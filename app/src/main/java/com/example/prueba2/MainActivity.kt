package com.example.prueba2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.prueba2.data.AppDatabase
import com.example.prueba2.data.Usuario
import com.example.prueba2.data.UsuarioDao
import com.example.prueba2.ui.theme.Prueba2Theme
import kotlinx.coroutines.launch


private const val MENSAJE_PENDIENTE =
    "Para una futura actualización"

private val Fondo = Color(0xFFF6F8FD)
private val Blanco = Color.White
private val Azul = Color(0xFF1769D2)
private val AzulOscuro = Color(0xFF18335E)
private val Texto = Color(0xFF202C45)
private val Gris = Color(0xFF66748B)
private val Celeste = Color(0xFFDCEFFF)
private val Rosado = Color(0xFFFFE1E3)
private val VerdeClaro = Color(0xFFDCF6E4)
private val AmarilloClaro = Color(0xFFFFF0C7)
private val Lila = Color(0xFFECE5FF)

data class EjercicioEjemplo(
    val pregunta: String,
    val imagen: String,
    val alternativas: List<String>
)

fun obtenerEjercicio(asignatura: String): EjercicioEjemplo = when (asignatura) {
    "Lenguaje y Comunicación" -> EjercicioEjemplo(
        "¿Cuál es la vocal A?", "🔤  A   E   I", listOf("A", "E", "I")
    )
    "Matemática" -> EjercicioEjemplo(
        "¿Cuántas manzanas hay?", "🍎 🍎\n🍎 🍎", listOf("3", "4", "5")
    )
    "Ciencias Naturales" -> EjercicioEjemplo(
        "¿Cuál de estos es un ser vivo?", "🌳    🚗    🪑",
        listOf("Árbol", "Auto", "Silla")
    )
    "Historia" -> EjercicioEjemplo(
        "¿Quién ayuda a apagar incendios?", "🚒  👩‍🚒",
        listOf("Bomberos", "Dentistas", "Panaderos")
    )
    else -> EjercicioEjemplo("Selecciona una respuesta", "📚", listOf("A", "B", "C"))
}

fun obtenerObjetivo(asignatura: String): String = when (asignatura) {
    "Lenguaje y Comunicación" -> "Reconocer e identificar las vocales."
    "Matemática" -> "Reconocer y contar números del 1 al 10."
    "Ciencias Naturales" -> "Identificar seres vivos del entorno."
    "Historia" -> "Reconocer personas que ayudan a la comunidad."
    else -> "Contenido de demostración."
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val baseDatos = AppDatabase.obtenerInstancia(applicationContext)
        setContent {
            Prueba2Theme {
                AppNavegacion(baseDatos.usuarioDao())
            }
        }
    }
}

@Composable
fun AppNavegacion(usuarioDao: UsuarioDao) {
    val navController = rememberNavController()
    var usuarioSesion by remember { mutableStateOf<Usuario?>(null) }
    var asignatura by remember { mutableStateOf("Matemática") }

    fun cerrarSesion() {
        usuarioSesion = null
        navController.navigate("login") {
            popUpTo(navController.graph.id) { inclusive = true }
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
            OpcionBarra("Progreso", "resultado", Icons.Default.Star)
        )
        "DOCENTE" -> listOf(
            OpcionBarra("Inicio", "docente", Icons.Default.Home),
            OpcionBarra("Asignar", "asignar", Icons.Default.Edit),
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
                    usuarioDao = usuarioDao,
                    onIngresar = { usuario ->
                        val destino = when (usuario.rol) {
                            "ESTUDIANTE" -> "estudiante"
                            "DOCENTE" -> "docente"
                            "UTP" -> "utp"
                            else -> null
                        }
                        if (destino != null) {
                            usuarioSesion = usuario
                            navController.navigate(destino) {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    },
                    onConfiguracionInicial = { navController.navigate("registroUTP") }
                )
            }
            composable("registroUTP") {
                PantallaRegistroInicialUTP(usuarioDao) { navController.popBackStack() }
            }

            composable("estudiante") {
                SoloRol(usuarioSesion?.rol, "ESTUDIANTE", ::cerrarSesion) {
                    PantallaEstudiante(
                        nombre = usuarioSesion?.nombre.orEmpty(),
                        onAsignatura = { seleccion ->
                            asignatura = seleccion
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
                        onAsignar = { navController.navigate("asignar") },
                        onInformes = { navController.navigate("informes") },
                        onSalir = ::cerrarSesion
                    )
                }
            }
            composable("asignar") {
                SoloRol(usuarioSesion?.rol, "DOCENTE", ::cerrarSesion) {
                    PantallaAsignar { navController.popBackStack() }
                }
            }
            composable("informes") {
                SoloRol(usuarioSesion?.rol, "DOCENTE", ::cerrarSesion) {
                    PantallaInformes { navController.popBackStack() }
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
                SoloRol(usuarioSesion?.rol, "UTP", ::cerrarSesion) {
                    PantallaContenido { navController.popBackStack() }
                }
            }
            composable("revision") {
                SoloRol(usuarioSesion?.rol, "UTP", ::cerrarSesion) {
                    PantallaRevision { navController.popBackStack() }
                }
            }
            composable("usuarios") {
                SoloRol(usuarioSesion?.rol, "UTP", ::cerrarSesion) {
                    PantallaGestionUsuarios(usuarioDao) { navController.popBackStack() }
                }
            }
        }
    }
}

private data class OpcionBarra(
    val texto: String,
    val ruta: String,
    val icono: ImageVector
)

@Composable
private fun BotonBarraMPAZ(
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


@Composable
fun PantallaLogin(
    usuarioDao: UsuarioDao,
    onIngresar: (Usuario) -> Unit,
    onConfiguracionInicial: () -> Unit
) {
    var nombreUsuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var necesitaUTP by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        necesitaUTP = usuarioDao.obtenerTodos().none { it.rol == "UTP" }
    }

    Scaffold(
        containerColor = Fondo,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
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
                Text(
                    "¡Bienvenido!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = AzulOscuro
                )
                Text("Inicia sesión para continuar", color = Gris)
                OutlinedTextField(
                    value = nombreUsuario,
                    onValueChange = { nombreUsuario = it },
                    label = { Text("Nombre de usuario") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it },
                    label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                BotonAccion("Ingresar") {
                    scope.launch {
                        if (nombreUsuario.isBlank() || clave.isBlank()) {
                            snackbar.showSnackbar("Completa usuario y contraseña.")
                        } else {
                            val usuario = usuarioDao.validarLogin(nombreUsuario.trim(), clave)
                            if (usuario == null) {
                                snackbar.showSnackbar("Usuario o contraseña incorrectos.")
                            } else {
                                onIngresar(usuario)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (necesitaUTP) {
                BotonSecundario("Crear primer administrador UTP") {
                    onConfiguracionInicial()
                }
            }
            Text(
                "Escuela Escritora Marcela Paz · Versión de evaluación",
                fontSize = 12.sp,
                color = Gris,
                textAlign = TextAlign.Center
            )
        }
    }
}


@Composable
fun PantallaRegistroInicialUTP(usuarioDao: UsuarioDao, onVolver: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var nombreUsuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var guardado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    PantallaBase("Configuración inicial", onVolver) { aviso ->
        Etiqueta("Administrador UTP", AmarilloClaro)
        Text("Registra el primer administrador ficticio para gestionar cuentas.")
        if (!guardado) {
            BloqueBlanco {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nombreUsuario,
                    onValueChange = { nombreUsuario = it },
                    label = { Text("Nombre de usuario") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it },
                    label = { Text("Contraseña de prueba") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                BotonAccion("Guardar administrador") {
                    scope.launch {
                        if (nombre.isBlank() || nombreUsuario.isBlank() || clave.isBlank()) {
                            aviso("Completa todos los campos.")
                        } else {
                            try {
                                if (usuarioDao.obtenerTodos().any { it.rol == "UTP" }) {
                                    aviso("Ya existe un administrador UTP.")
                                } else {
                                    usuarioDao.insertar(
                                        Usuario(
                                            nombre = nombre.trim(),
                                            nombreUsuario = nombreUsuario.trim(),
                                            clave = clave,
                                            rol = "UTP"
                                        )
                                    )
                                    guardado = true
                                }
                            } catch (e: Exception) {
                                aviso("No se pudo guardar el usuario.")
                            }
                        }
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


@Composable
fun PantallaGestionUsuarios(usuarioDao: UsuarioDao, onVolver: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var nombreUsuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("ESTUDIANTE") }
    var idEditando by remember { mutableStateOf<Int?>(null) }
    var usuarios by remember { mutableStateOf<List<Usuario>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { usuarios = usuarioDao.obtenerTodos() }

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
            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre completo") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nombreUsuario, onValueChange = { nombreUsuario = it },
                label = { Text("Nombre de usuario") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = clave, onValueChange = { clave = it },
                label = {
                    Text(if (idEditando == null) "Contraseña" else "Nueva contraseña (opcional)")
                },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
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
                scope.launch {
                    if (nombre.isBlank() || nombreUsuario.isBlank()) {
                        aviso("Completa los campos obligatorios.")
                    } else {
                        try {
                            val anterior = idEditando?.let { usuarioDao.buscarPorId(it) }
                            if (idEditando != null && anterior == null) {
                                aviso("El usuario ya no existe.")
                                return@launch
                            }
                            if (anterior?.rol == "UTP" && rol != "UTP" &&
                                usuarios.count { it.rol == "UTP" } <= 1
                            ) {
                                aviso("Debe existir al menos un administrador UTP.")
                                return@launch
                            }
                            val claveFinal = if (clave.isNotBlank()) clave else anterior?.clave.orEmpty()
                            if (claveFinal.isBlank()) {
                                aviso("Ingresa una contraseña.")
                                return@launch
                            }
                            val usuario = Usuario(
                                id = idEditando ?: 0,
                                nombre = nombre.trim(),
                                nombreUsuario = nombreUsuario.trim(),
                                clave = claveFinal,
                                rol = rol
                            )
                            if (idEditando == null) {
                                usuarioDao.insertar(usuario)
                            } else {
                                usuarioDao.actualizar(usuario)
                            }
                            usuarios = usuarioDao.obtenerTodos()
                            limpiar()
                            aviso("Guardado correctamente.")
                        } catch (e: Exception) {
                            aviso("No se pudo guardar. Comprueba que el usuario no exista.")
                        }
                    }
                }
            }
            if (idEditando != null) {
                BotonSecundario("Cancelar edición") { limpiar() }
            }
        }
        Text(
            "Usuarios registrados: ${usuarios.size}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = AzulOscuro
        )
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
                        scope.launch {
                            if (usuario.rol == "UTP" && usuarios.count { it.rol == "UTP" } <= 1) {
                                aviso("No puedes eliminar el último administrador UTP.")
                            } else {
                                try {
                                    usuarioDao.eliminar(usuario)
                                    usuarios = usuarioDao.obtenerTodos()
                                    if (idEditando == usuario.id) limpiar()
                                    aviso("Usuario eliminado.")
                                } catch (e: Exception) {
                                    aviso("No se pudo eliminar el usuario.")
                                }
                            }
                        }
                    }) { Text("Eliminar") }
                }
            }
        }
    }
}


@Composable
fun PantallaEstudiante(
    nombre: String,
    onAsignatura: (String) -> Unit,
    onSalir: () -> Unit
) {
    PantallaBase("¡Hola, $nombre! 👋", onSalir, "Cerrar sesión") {
        Text("¿Qué quieres aprender hoy?", style = MaterialTheme.typography.titleLarge, color = Texto)
        BloqueBlanco {
            Text("⭐ Mi progreso", fontWeight = FontWeight.SemiBold, color = AzulOscuro)
            Text("Demostración visual, sin registros de actividades", color = Gris, fontSize = 12.sp)
            LinearProgressIndicator(progress = { 0.25f }, modifier = Modifier.fillMaxWidth())
            Text("4 asignaturas para explorar", color = Gris)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaMateria("Lenguaje", "📖", Rosado, Modifier.weight(1f)) {
                onAsignatura("Lenguaje y Comunicación")
            }
            TarjetaMateria("Matemática", "🔢", Celeste, Modifier.weight(1f)) {
                onAsignatura("Matemática")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaMateria("Ciencias Naturales", "🌱", VerdeClaro, Modifier.weight(1f)) {
                onAsignatura("Ciencias Naturales")
            }
            TarjetaMateria("Historia", "🌎", AmarilloClaro, Modifier.weight(1f)) {
                onAsignatura("Historia")
            }
        }
    }
}


@Composable
fun PantallaUnidad(
    asignatura: String,
    onActividades: () -> Unit,
    onPrueba: () -> Unit,
    onVolver: () -> Unit
) {
    PantallaBase(asignatura, onVolver) { aviso ->
        BloqueBlanco {
            Etiqueta("Unidad 1 · Ejemplo", Celeste)
            Text("¡Vamos a aprender! ✨", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = AzulOscuro)
            Text("Objetivo de aprendizaje", fontWeight = FontWeight.SemiBold)
            Text(obtenerObjetivo(asignatura), color = Gris)
        }
        Text("Explora la unidad", fontWeight = FontWeight.Bold, color = AzulOscuro)
        TarjetaInfo("Escuchar explicación", "Audio pendiente", "🔊", Lila,
            onClick = { aviso(MENSAJE_PENDIENTE) })
        TarjetaInfo("Ver contenido", "Lecturas e imágenes", "📘", Celeste,
            onClick = { aviso(MENSAJE_PENDIENTE) })
        TarjetaInfo("Actividades y desafíos", "Selecciona respuestas", "🎮", VerdeClaro,
            onClick = onActividades)
        TarjetaInfo("Prueba final", "Disponible después de los desafíos", "🏆", AmarilloClaro,
            onClick = onPrueba)
    }
}


@Composable
fun PantallaActividades(
    asignatura: String,
    onPrueba: () -> Unit,
    onVolver: () -> Unit
) {
    val ejercicio = obtenerEjercicio(asignatura)
    var respuesta by remember(asignatura) { mutableStateOf<String?>(null) }

    PantallaBase("Actividad interactiva", onVolver) { aviso ->
        Etiqueta(asignatura, Celeste)
        BloqueBlanco {
            Row(horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Actividad de ejemplo", color = AzulOscuro, fontWeight = FontWeight.Bold)
                Text("1 / 5", color = Gris)
            }
            LinearProgressIndicator(progress = { 0.2f }, modifier = Modifier.fillMaxWidth())
            Text(ejercicio.pregunta, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = AzulOscuro)
            Box(
                modifier = Modifier.fillMaxWidth().background(Celeste, RoundedCornerShape(18.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(ejercicio.imagen, fontSize = 34.sp, lineHeight = 46.sp,
                    textAlign = TextAlign.Center)
            }
            ejercicio.alternativas.forEach { alternativa ->
                val seleccionada = respuesta == alternativa
                OutlinedButton(
                    onClick = { respuesta = alternativa },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (seleccionada) VerdeClaro else Blanco
                    )
                ) {
                    Text(if (seleccionada) "✓ $alternativa" else alternativa,
                        fontSize = 18.sp, color = AzulOscuro)
                }
            }
        }
        BotonAccion("Comprobar respuesta") {
            aviso(if (respuesta == null) "Selecciona una alternativa." else MENSAJE_PENDIENTE)
        }
        BotonSecundario("Ver prueba final", onPrueba)
    }
}


@Composable
fun PantallaPrueba(
    asignatura: String,
    onResultado: () -> Unit,
    onVolver: () -> Unit
) {
    PantallaBase("Prueba final", onVolver) { aviso ->
        BloqueBlanco {
            Text("🔒", fontSize = 46.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
            Text("Prueba pendiente", style = MaterialTheme.typography.titleLarge,
                color = AzulOscuro, fontWeight = FontWeight.Bold)
            Text("Se habilitará al completar los desafíos indicados por el docente.", color = Gris)
            Etiqueta("No habilitada · Demostración", AmarilloClaro)
        }
        BloqueBlanco {
            Text("Asignatura: $asignatura")
            Text("Unidad: Unidad 1")
            Text("Intentos: configurados por docente")
        }
        BotonAccion("Comenzar prueba") { aviso(MENSAJE_PENDIENTE) }
        BotonSecundario("Ver ejemplo de resultados", onResultado)
    }
}


@Composable
fun PantallaResultado(
    asignatura: String,
    onVolver: () -> Unit,
    onInicio: () -> Unit
) {
    PantallaBase("Resultados y progreso", onVolver) {
        BloqueBlanco {
            Text("🏅", fontSize = 50.sp, modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center)
            Text("¡Sigue aprendiendo!", style = MaterialTheme.typography.titleLarge,
                color = AzulOscuro, fontWeight = FontWeight.Bold)
            Text("Asignatura: $asignatura", color = Gris)
            Etiqueta("Resultados ilustrativos", AmarilloClaro)
            Text("Todavía no se han registrado evaluaciones reales.")
            LinearProgressIndicator(progress = { 0.4f }, modifier = Modifier.fillMaxWidth())
            Text("Progreso ilustrativo: 40%", color = Gris)
        }
        BotonAccion("Volver al inicio", onInicio)
    }
}


@Composable
fun PantallaDocente(
    nombre: String,
    onAsignar: () -> Unit,
    onInformes: () -> Unit,
    onSalir: () -> Unit
) {
    PantallaBase("Panel docente", onSalir, "Cerrar sesión") { aviso ->
        BloqueBlanco {
            Text("👩‍🏫 ¡Hola, $nombre!", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = AzulOscuro)
            Etiqueta("1.º Básico A", Celeste)
            Text("Gestiona tu curso desde aquí.", color = Gris)
        }
        Text("Accesos del curso", fontWeight = FontWeight.Bold, color = AzulOscuro)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaInfo("Estudiantes", "Listado pendiente", "👥", Lila,
                onClick = { aviso(MENSAJE_PENDIENTE) }, modifier = Modifier.weight(1f))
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
                    RadioButton(
                        selected = tipoActividad == tipo,
                        onClick = { tipoActividad = tipo }
                    )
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
fun PantallaInformes(onVolver: () -> Unit) {
    var observacion by remember { mutableStateOf("") }
    var estudiante by remember { mutableStateOf("Estudiante de ejemplo") }
    var objetivo by remember { mutableStateOf("Objetivo de aprendizaje 1") }

    PantallaBase("Informe pedagógico", onVolver) { aviso ->
        Etiqueta("1.º Básico A · Demostración", Celeste)
        BloqueBlanco {
            Text("Consulta de resultados", fontWeight = FontWeight.Bold, color = AzulOscuro)
            OutlinedTextField(
                value = estudiante, onValueChange = { estudiante = it },
                label = { Text("Estudiante") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = objetivo, onValueChange = { objetivo = it },
                label = { Text("Objetivo de Aprendizaje (OA)") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Resultados por OA: sin datos reales registrados.", color = Gris)
            Text("Fortalezas: pendientes de evaluación.")
            Text("Contenidos por reforzar: pendientes.")
        }
        BloqueBlanco {
            Text("Observaciones docentes", fontWeight = FontWeight.Bold, color = AzulOscuro)
            OutlinedTextField(
                value = observacion, onValueChange = { observacion = it },
                label = { Text("Observación pedagógica") }, minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
        BotonAccion("Validar informe") { aviso(MENSAJE_PENDIENTE) }
        BotonSecundario("Descargar informe") { aviso(MENSAJE_PENDIENTE) }
    }
}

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
fun PantallaRevision(onVolver: () -> Unit) {
    val observaciones = remember { mutableStateMapOf<String, String>() }

    PantallaBase("Revisión y publicación", onVolver) { aviso ->
        Etiqueta("Contenidos ilustrativos", AmarilloClaro)
        Text(
            "Contenidos en revisión",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = AzulOscuro
        )

        listOf(
            "Matemática · Unidad 1",
            "Lenguaje · Lectura inicial",
            "Ciencias · Seres vivos"
        ).forEach { contenido ->
            BloqueBlanco {
                Text(contenido, color = AzulOscuro, fontWeight = FontWeight.Bold)
                Etiqueta("En revisión (ejemplo)", AmarilloClaro)
                Text("Este registro es de demostración.", color = Gris, fontSize = 12.sp)

                OutlinedTextField(
                    value = observaciones[contenido].orEmpty(),
                    onValueChange = { observaciones[contenido] = it },
                    label = { Text("Observaciones UTP") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { aviso(MENSAJE_PENDIENTE) }) {
                        Text("Aprobar")
                    }
                    OutlinedButton(onClick = { aviso(MENSAJE_PENDIENTE) }) {
                        Text("Rechazar")
                    }
                }
                BotonSecundario("Publicar contenido") { aviso(MENSAJE_PENDIENTE) }
                BotonSecundario("Deshabilitar contenido") { aviso(MENSAJE_PENDIENTE) }
            }
        }
    }
}
