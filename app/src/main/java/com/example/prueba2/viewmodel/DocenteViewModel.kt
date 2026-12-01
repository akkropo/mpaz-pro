package com.example.prueba2.viewmodel



import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.prueba2.model.AlumnosFicticios
import com.example.prueba2.model.AlumnoFicticio

class DocenteViewModel : ViewModel() {
    var cursoSeleccionado by mutableStateOf(AlumnosFicticios.PRIMERO_A)
        private set

    val alumnosDelCurso: List<AlumnoFicticio>
        get() = AlumnosFicticios.registros.filter { it.curso == cursoSeleccionado }

    fun seleccionarCurso(curso: String) {
        if (curso == AlumnosFicticios.PRIMERO_A || curso == AlumnosFicticios.PRIMERO_B) {
            cursoSeleccionado = curso
        }
    }
}
