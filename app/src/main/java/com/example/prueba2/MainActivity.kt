
package com.example.prueba2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prueba2.data.AppDatabase
import com.example.prueba2.navigation.AppNavegacion
import com.example.prueba2.ui.theme.Prueba2Theme
import com.example.prueba2.viewmodel.UsuariosViewModel
import com.example.prueba2.viewmodel.SesionViewModel
import com.example.prueba2.viewmodel.DocenteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val baseDatos =
            AppDatabase.obtenerInstancia(applicationContext)

        setContent {
            Prueba2Theme {
                val usuariosViewModel: UsuariosViewModel = viewModel(
                    factory = UsuariosViewModel.Factory(baseDatos.usuarioDao())
                )
                val sesionViewModel: SesionViewModel = viewModel()
                val docenteViewModel: DocenteViewModel = viewModel()

                AppNavegacion(
                    usuariosViewModel,
                    sesionViewModel,
                    docenteViewModel
                )
            }
        }
    }
}
