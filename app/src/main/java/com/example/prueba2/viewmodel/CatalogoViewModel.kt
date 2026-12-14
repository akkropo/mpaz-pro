
package com.example.prueba2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.prueba2.data.remote.AsignaturaCatalogo
import com.example.prueba2.data.remote.UnidadCatalogo
import com.example.prueba2.data.remote.ClienteCatalogoApi

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CatalogoViewModel : ViewModel() {

    // ASIGNATURAS OBTENIDAS DESDE MYSQL
    var asignaturas by mutableStateOf<List<AsignaturaCatalogo>>(
        emptyList()
    )
        private set

    // UNIDADES DE LA ASIGNATURA SELECCIONADA
    var unidades by mutableStateOf<List<UnidadCatalogo>>(
        emptyList()
    )
        private set

    // SELECCIONES DEL DOCENTE
    var asignaturaSeleccionada by
    mutableStateOf<AsignaturaCatalogo?>(null)
        private set

    var unidadSeleccionada by
    mutableStateOf<UnidadCatalogo?>(null)
        private set

    // ESTADOS DE CARGA
    var cargandoAsignaturas by mutableStateOf(false)
        private set

    var cargandoUnidades by mutableStateOf(false)
        private set

    // MENSAJES DE ERROR
    var errorAsignaturas by mutableStateOf("")
        private set

    var errorUnidades by mutableStateOf("")
        private set

    init {
        cargarAsignaturas()
    }

    // CONSULTAR LAS ASIGNATURAS
    fun cargarAsignaturas() {

        viewModelScope.launch {

            cargandoAsignaturas = true
            errorAsignaturas = ""

            try {

                asignaturas =
                    ClienteCatalogoApi.api.obtenerAsignaturas()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                errorAsignaturas =
                    "No se pudieron cargar las asignaturas. " +
                            "Verifica la conexión con Spring Boot."

            } finally {

                cargandoAsignaturas = false
            }
        }
    }

    // SELECCIONAR UNA ASIGNATURA
    fun seleccionarAsignatura(
        asignatura: AsignaturaCatalogo
    ) {

        if (asignaturaSeleccionada?.id == asignatura.id) {
            return
        }

        asignaturaSeleccionada = asignatura

        // LIMPIAR LA UNIDAD ANTERIOR
        unidadSeleccionada = null
        unidades = emptyList()
        errorUnidades = ""

        // CONSULTAR LAS UNIDADES DE ESTA ASIGNATURA
        cargarUnidades(asignatura.id)
    }

    // CONSULTAR UNIDADES DESDE MYSQL
    private fun cargarUnidades(
        asignaturaId: Long
    ) {

        viewModelScope.launch {

            cargandoUnidades = true
            errorUnidades = ""

            try {

                val resultado =
                    ClienteCatalogoApi.api.obtenerUnidades(
                        asignaturaId
                    )

                // EVITAR MEZCLAR UNIDADES SI
                // CAMBIA LA ASIGNATURA
                if (asignaturaSeleccionada?.id == asignaturaId) {

                    unidades = resultado

                    if (resultado.isEmpty()) {
                        errorUnidades =
                            "Esta asignatura todavía no tiene unidades."
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                if (asignaturaSeleccionada?.id == asignaturaId) {

                    errorUnidades =
                        "No se pudieron cargar las unidades. " +
                                "Verifica la conexión con Spring Boot."
                }

            } finally {

                if (asignaturaSeleccionada?.id == asignaturaId) {
                    cargandoUnidades = false
                }
            }
        }
    }

    // REINTENTAR CONSULTA DE UNIDADES
    fun recargarUnidades() {

        val asignatura = asignaturaSeleccionada ?: return

        unidadSeleccionada = null
        unidades = emptyList()

        cargarUnidades(asignatura.id)
    }

    // SELECCIONAR UNA UNIDAD
    fun seleccionarUnidad(
        unidad: UnidadCatalogo
    ) {

        // VALIDAR QUE PERTENECE A LA ASIGNATURA
        val asignaturaId =
            asignaturaSeleccionada?.id ?: return

        if (unidad.asignaturaId == asignaturaId &&
            unidades.any { it.id == unidad.id }) {

            unidadSeleccionada = unidad
        }
    }

    // VOLVER A SELECCIONAR ASIGNATURA
    fun volverAAsignaturas() {

        asignaturaSeleccionada = null
        unidadSeleccionada = null

        unidades = emptyList()
        errorUnidades = ""
        cargandoUnidades = false
    }
}
