
package com.example.prueba2.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prueba2.data.remote.MaterialRemoto
import com.example.prueba2.data.remote.NuevoMaterialRequest
import com.example.prueba2.data.repository.MaterialRepository
import kotlinx.coroutines.launch

class CrearMaterialViewModel : ViewModel() {

    private val repository = MaterialRepository()

    var material by mutableStateOf<MaterialRemoto?>(null)
        private set

    var guardando by mutableStateOf(false)
        private set

    var mensaje by mutableStateOf("")
        private set

    var error by mutableStateOf("")
        private set

    fun guardar(datos: NuevoMaterialRequest) {
        if (guardando || material != null) return

        viewModelScope.launch {
            guardando = true
            mensaje = ""
            error = ""

            try {
                material = repository.crearMaterial(datos)
                mensaje = "Borrador guardado en MySQL. ID: ${material?.id}"
            } catch (e: Exception) {
                Log.e("MPAZ_API", "Error al guardar material", e)
                error = "No fue posible guardar el material."
            } finally {
                guardando = false
            }
        }
    }

    fun enviarRevision() {
        val actual = material ?: return
        if (guardando || actual.estado != "BORRADOR") return

        viewModelScope.launch {
            guardando = true
            error = ""

            try {
                material = repository.enviarRevision(actual.id)
                mensaje = "Material enviado a revisión de UTP."
            } catch (e: Exception) {
                Log.e("MPAZ_API", "Error al enviar revisión", e)
                error = "No fue posible enviar el material a revisión."
            } finally {
                guardando = false
            }
        }
    }

    fun reiniciar() {
        if (guardando) return
        material = null
        mensaje = ""
        error = ""
    }
}
