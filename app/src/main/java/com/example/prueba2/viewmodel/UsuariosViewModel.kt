package com.example.prueba2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import java.io.IOException
import com.example.prueba2.data.Usuario
import com.example.prueba2.data.UsuarioDao
import com.example.prueba2.data.remote.ClienteAutenticacionApi
import com.example.prueba2.data.remote.SesionApi
import com.example.prueba2.data.remote.SolicitudLoginRemoto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class UsuariosViewModel(private val usuarioDao: UsuarioDao) : ViewModel() {
    var usuarios by mutableStateOf<List<Usuario>>(emptyList())
        private set

    var necesitaPrimerUTP by mutableStateOf(false)
        private set

    init {
        refrescarUsuarios()
    }

    fun refrescarUsuarios() {
        viewModelScope.launch {
            try {
                val lista = usuarioDao.obtenerTodos()
                usuarios = lista
                necesitaPrimerUTP = false
            } catch (_: Exception) {
                usuarios = emptyList()
                necesitaPrimerUTP = false
            }
        }
    }

    fun iniciarSesion(
        nombreUsuario: String,
        clave: String,
        resultado: (Usuario?, String?) -> Unit
    ) {
        if (nombreUsuario.isBlank() || clave.isBlank()) {
            resultado(null, "Completa usuario y contraseña.")
            return
        }

        viewModelScope.launch {
            SesionApi.token = null
            SesionApi.curso = null

            try {
                val sesion = ClienteAutenticacionApi.api.iniciarSesion(
                    SolicitudLoginRemoto(nombreUsuario.trim(), clave)
                )

                if (sesion.token.isBlank() ||
                    sesion.rol !in setOf("ESTUDIANTE", "DOCENTE", "UTP") ||
                    sesion.id <= 0L || sesion.id > Int.MAX_VALUE.toLong()
                ) {
                    resultado(null, "La respuesta de autenticación no es válida.")
                    return@launch
                }

                val usuario = Usuario(
                    id = sesion.id.toInt(),
                    nombre = sesion.nombre,
                    nombreUsuario = sesion.nombreUsuario,
                    clave = "",
                    rol = sesion.rol
                )

                SesionApi.token = sesion.token
                SesionApi.curso = sesion.curso
                resultado(usuario, null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                val mensaje = when (e.code()) {
                    400 -> "Solicitud de inicio de sesión inválida."
                    401 -> "Usuario o contraseña incorrectos."
                    403 -> "El servidor denegó el acceso."
                    else -> "No se pudo iniciar sesión (HTTP ${e.code()})."
                }
                resultado(null, mensaje)
            } catch (_: IOException) {
                resultado(null, "No se pudo conectar con Spring Boot. Verifica el servidor y ADB Reverse.")
            } catch (_: Exception) {
                resultado(null, "Ocurrió un error inesperado al iniciar sesión.")
            }
        }
    }

    fun crearPrimerUTP(nombre: String, nombreUsuario: String, clave: String, resultado: (Boolean, String) -> Unit) {
        if (nombre.isBlank() || nombreUsuario.isBlank() || clave.isBlank()) {
            resultado(false, "Completa todos los campos.")
            return
        }
        viewModelScope.launch {
            try {
                if (usuarioDao.obtenerTodos().any { it.rol == "UTP" }) {
                    resultado(false, "Ya existe un administrador UTP.")
                } else {
                    usuarioDao.insertar(Usuario(
                        nombre = nombre.trim(), nombreUsuario = nombreUsuario.trim(),
                        clave = clave, rol = "UTP"
                    ))
                    refrescarUsuarios()
                    resultado(true, "Guardado correctamente.")
                }
            } catch (_: Exception) {
                resultado(false, "No se pudo guardar el usuario.")
            }
        }
    }

    fun guardarUsuario(
        idEditando: Int?, nombre: String, nombreUsuario: String, clave: String,
        rol: String, resultado: (Boolean, String) -> Unit
    ) {
        if (nombre.isBlank() || nombreUsuario.isBlank()) {
            resultado(false, "Completa los campos obligatorios.")
            return
        }
        viewModelScope.launch {
            try {
                val registrados = usuarioDao.obtenerTodos()
                val anterior = idEditando?.let { usuarioDao.buscarPorId(it) }
                if (idEditando != null && anterior == null) {
                    resultado(false, "El usuario ya no existe.")
                    return@launch
                }
                if (anterior?.rol == "UTP" && rol != "UTP" &&
                    registrados.count { it.rol == "UTP" } <= 1) {
                    resultado(false, "Debe existir al menos un administrador UTP.")
                    return@launch
                }
                val claveFinal = if (clave.isNotBlank()) clave else anterior?.clave.orEmpty()
                if (claveFinal.isBlank()) {
                    resultado(false, "Ingresa una contraseña.")
                    return@launch
                }
                val usuario = Usuario(
                    id = idEditando ?: 0,
                    nombre = nombre.trim(),
                    nombreUsuario = nombreUsuario.trim(),
                    clave = claveFinal,
                    rol = rol
                )
                if (idEditando == null) usuarioDao.insertar(usuario)
                else usuarioDao.actualizar(usuario)
                refrescarUsuarios()
                resultado(true, "Guardado correctamente.")
            } catch (_: Exception) {
                resultado(false, "No se pudo guardar. Comprueba que el usuario no exista.")
            }
        }
    }

    fun eliminarUsuario(usuario: Usuario, resultado: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val registrados = usuarioDao.obtenerTodos()
                if (usuario.rol == "UTP" && registrados.count { it.rol == "UTP" } <= 1) {
                    resultado(false, "No puedes eliminar el último administrador UTP.")
                    return@launch
                }
                usuarioDao.eliminar(usuario)
                refrescarUsuarios()
                resultado(true, "Usuario eliminado.")
            } catch (_: Exception) {
                resultado(false, "No se pudo eliminar el usuario.")
            }
        }
    }

    class Factory(private val dao: UsuarioDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UsuariosViewModel(dao) as T
        }
    }
}
