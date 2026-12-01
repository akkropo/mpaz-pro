package com.example.prueba2.viewmodel



import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.prueba2.data.Usuario

class SesionViewModel : ViewModel() {
    var usuarioSesion by mutableStateOf<Usuario?>(null)
        private set

    var asignatura by mutableStateOf("Matemática")
        private set

    fun iniciarSesion(usuario: Usuario) {
        usuarioSesion = usuario
    }

    fun seleccionarAsignatura(seleccion: String) {
        asignatura = seleccion
    }

    fun cerrarSesion() {
        usuarioSesion = null
        asignatura = "Matemática"
    }
}
