package com.example.prueba2.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.prueba2.data.local.MaterialOfflineStore
import com.example.prueba2.data.remote.MaterialRemoto
import com.example.prueba2.data.repository.MaterialRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MaterialesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MaterialRepository()
    private val almacenLocal = MaterialOfflineStore(application.applicationContext)

    var materiales by mutableStateOf<List<MaterialRemoto>>(emptyList())
        private set

    var descargados by mutableStateOf<List<MaterialRemoto>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var guardandoId by mutableStateOf<Long?>(null)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)
        private set

    var materialAbiertoId by mutableStateOf<Long?>(null)
        private set

    var contenidoAbierto by mutableStateOf<String?>(null)
        private set

    init {
        cargarDescargados()
        cargarMateriales()
    }

    private fun cargarDescargados() {
        viewModelScope.launch {
            try {
                descargados = withContext(Dispatchers.IO) {
                    almacenLocal.listar()
                }
            } catch (e: Exception) {
                Log.e("MPAZ_OFFLINE", "Error leyendo materiales guardados", e)
                mensaje = "No se pudieron leer los materiales guardados."
            }
        }
    }

    fun cargarMateriales() {
        if (cargando) return

        viewModelScope.launch {
            cargando = true
            error = null
            try {
                materiales = repository.obtenerPublicados()
            } catch (e: Exception) {
                Log.e("MPAZ_API", "Error consultando materiales", e)
                error = "No se pudo conectar con el servidor. Puedes usar los materiales guardados."
            } finally {
                cargando = false
            }
        }
    }

    fun descargar(material: MaterialRemoto) {
        if (guardandoId != null) return

        viewModelScope.launch {
            guardandoId = material.id
            mensaje = null
            try {
                descargados = withContext(Dispatchers.IO) {
                    almacenLocal.guardar(material)
                    almacenLocal.listar()
                }
                mensaje = "Material guardado para utilizar sin internet."
            } catch (e: Exception) {
                Log.e("MPAZ_OFFLINE", "Error guardando material", e)
                mensaje = "No fue posible guardar el material."
            } finally {
                guardandoId = null
            }
        }
    }

    fun abrirDescargado(id: Long) {
        viewModelScope.launch {
            try {
                val texto = withContext(Dispatchers.IO) {
                    almacenLocal.leerTexto(id)
                }
                if (texto == null) {
                    mensaje = "No se encontró el archivo guardado."
                } else {
                    materialAbiertoId = id
                    contenidoAbierto = texto
                }
            } catch (e: Exception) {
                Log.e("MPAZ_OFFLINE", "Error abriendo material", e)
                mensaje = "No se pudo abrir el material guardado."
            }
        }
    }

    fun cerrarDescargado() {
        materialAbiertoId = null
        contenidoAbierto = null
    }

    fun eliminarDescargado(id: Long) {
        if (guardandoId != null) return

        viewModelScope.launch {
            guardandoId = id
            try {
                descargados = withContext(Dispatchers.IO) {
                    almacenLocal.eliminar(id)
                    almacenLocal.listar()
                }
                if (materialAbiertoId == id) cerrarDescargado()
                mensaje = "Material eliminado del almacenamiento local."
            } catch (e: Exception) {
                Log.e("MPAZ_OFFLINE", "Error eliminando material", e)
                mensaje = "No se pudo eliminar el material."
            } finally {
                guardandoId = null
            }
        }
    }
}
