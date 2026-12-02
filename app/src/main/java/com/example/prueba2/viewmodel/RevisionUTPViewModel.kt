
package com.example.prueba2.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prueba2.data.remote.MaterialRemoto
import com.example.prueba2.data.repository.MaterialRepository
import kotlinx.coroutines.launch

class RevisionUTPViewModel : ViewModel() {

    private val repository = MaterialRepository()

    var materiales by mutableStateOf<List<MaterialRemoto>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var procesandoId by mutableStateOf<Long?>(null)
        private set

    var mensaje by mutableStateOf("")
        private set

    var error by mutableStateOf("")
        private set

    init {
        cargarMateriales()
    }

    private suspend fun actualizarLista() {
        materiales = repository.obtenerTodos()
            .filter {
                it.estado == "EN_REVISION" ||
                        it.estado == "AUTORIZADO"
            }
            .sortedByDescending { it.id }
    }

    fun cargarMateriales() {
        if (cargando || procesandoId != null) return

        viewModelScope.launch {
            cargando = true
            error = ""

            try {
                actualizarLista()
            } catch (e: Exception) {
                Log.e("MPAZ_UTP", "Error al consultar materiales", e)
                error = "No fue posible consultar los materiales."
            } finally {
                cargando = false
            }
        }
    }

    fun autorizar(id: Long, responsable: String) {
        ejecutarOperacion(
            id = id,
            confirmacion = "Material autorizado correctamente."
        ) {
            repository.autorizar(id, responsable)
        }
    }

    fun publicar(id: Long) {
        ejecutarOperacion(
            id = id,
            confirmacion = "Material publicado correctamente."
        ) {
            repository.publicar(id)
        }
    }

    private fun ejecutarOperacion(
        id: Long,
        confirmacion: String,
        accion: suspend () -> MaterialRemoto
    ) {
        if (procesandoId != null || cargando) return

        viewModelScope.launch {
            procesandoId = id
            error = ""
            mensaje = ""

            try {
                accion()
                actualizarLista()
                mensaje = confirmacion
            } catch (e: Exception) {
                Log.e("MPAZ_UTP", "Error al procesar material", e)
                error = "No fue posible completar la operación. Actualiza la lista."
            } finally {
                procesandoId = null
            }
        }
    }
}
