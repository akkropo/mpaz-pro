package com.example.prueba2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prueba2.data.remote.ClienteMaterialUtp
import com.example.prueba2.data.remote.NuevoMaterialUtp
import com.example.prueba2.data.remote.SesionApi
import com.example.prueba2.ui.components.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * Formulario UTP vinculado a Spring Boot, sin modificar la pantalla de ejemplo existente.
 * 1. POST crea un borrador en MySQL.
 * 2. PUT enviar-revision -> autorizar -> publicar lo hace visible al estudiante.
 */
@Composable
fun PantallaContenidoUtpReal(
    nombreUTP: String,
    onVolver: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var curso by remember { mutableStateOf("1A") }
    var asignatura by remember { mutableStateOf("Lenguaje y Comunicación") }
    var unidad by remember { mutableStateOf("Unidad 1") }
    var codigoObjetivo by remember { mutableStateOf("") }
    var objetivo by remember { mutableStateOf("") }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var tipoContenido by remember { mutableStateOf("Explicación") }
    var guardando by remember { mutableStateOf(false) }
    var materialId by remember { mutableStateOf<Long?>(null) }
    var publicado by remember { mutableStateOf(false) }
    var fase by remember { mutableStateOf("BORRADOR") }
    var mensaje by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    val responsable = nombreUTP.ifBlank { "Jefatura UTP" }
    val formularioEditable = !guardando && materialId == null

    fun datosCompletos(): Boolean = listOf(
        asignatura, unidad, codigoObjetivo, objetivo, titulo, descripcion
    ).all { it.isNotBlank() }

    fun solicitud(): NuevoMaterialUtp = NuevoMaterialUtp(
        curso = curso,
        asignatura = asignatura.trim(),
        unidad = unidad.trim(),
        codigoObjetivo = codigoObjetivo.trim(),
        objetivoAprendizaje = objetivo.trim(),
        titulo = titulo.trim(),
        explicacion = "Tipo de contenido: $tipoContenido.\n${descripcion.trim()}",
        autor = responsable
    )

    fun mensajeError(e: Exception): String = when (e) {
        is HttpException -> when (e.code()) {
            401 -> "Sesión vencida. Cierra sesión y vuelve a ingresar."
            403 -> "Este usuario no tiene permiso para crear o publicar materiales."
            400 -> "Revisa los datos del formulario (HTTP 400)."
            404 -> "No existe esta ruta en Spring Boot (HTTP 404)."
            else -> "El servidor respondió HTTP ${e.code()}."
        }
        is IOException -> "No se pudo conectar con Spring Boot. Comprueba el servidor y ADB Reverse."
        else -> "No se pudo guardar o publicar el material: ${e.message.orEmpty()}"
    }

    PantallaBase("Crear material UTP", onVolver) { aviso ->
        Etiqueta(if (publicado) "Publicado en MySQL" else "Material educativo · UTP", Celeste)
        BloqueBlanco {
            Text("Información del contenido", fontWeight = FontWeight.Bold, color = AzulOscuro)
            Text("Curso", fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = curso == "1A", onClick = { curso = "1A" }, enabled = formularioEditable)
                Text("1.º Básico A")
                Spacer(Modifier.width(12.dp))
                RadioButton(selected = curso == "1B", onClick = { curso = "1B" }, enabled = formularioEditable)
                Text("1.º Básico B")
            }
            OutlinedTextField(
                value = asignatura, onValueChange = { asignatura = it },
                label = { Text("Asignatura") }, modifier = Modifier.fillMaxWidth(),
                enabled = formularioEditable
            )
            OutlinedTextField(
                value = unidad, onValueChange = { unidad = it },
                label = { Text("Unidad") }, modifier = Modifier.fillMaxWidth(),
                enabled = formularioEditable
            )
            OutlinedTextField(
                value = codigoObjetivo, onValueChange = { codigoObjetivo = it },
                label = { Text("Código OA (ej.: OA 1)") }, modifier = Modifier.fillMaxWidth(),
                enabled = formularioEditable
            )
            OutlinedTextField(
                value = objetivo, onValueChange = { objetivo = it },
                label = { Text("Objetivo de Aprendizaje") }, modifier = Modifier.fillMaxWidth(),
                enabled = formularioEditable
            )
            OutlinedTextField(
                value = titulo, onValueChange = { titulo = it },
                label = { Text("Título del contenido") }, modifier = Modifier.fillMaxWidth(),
                enabled = formularioEditable
            )
            Text("Tipo de contenido", fontWeight = FontWeight.SemiBold, color = AzulOscuro)
            listOf("Explicación", "Actividad", "Prueba final").forEach { tipo ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = tipoContenido == tipo,
                        onClick = { tipoContenido = tipo },
                        enabled = formularioEditable
                    )
                    Text(tipo)
                }
            }
            OutlinedTextField(
                value = descripcion, onValueChange = { descripcion = it },
                label = { Text("Descripción o explicación") },
                minLines = 3, modifier = Modifier.fillMaxWidth(),
                enabled = formularioEditable
            )
            Text("Responsable: $responsable")
        }

        Text("Recursos complementarios", fontWeight = FontWeight.Bold, color = AzulOscuro)
        BotonSecundario("🖼️ Agregar imagen") { aviso("Adjuntos disponibles en una futura actualización.") }
        BotonSecundario("🔊 Agregar audio") { aviso("Adjuntos disponibles en una futura actualización.") }
        BotonSecundario("🎥 Agregar video") { aviso("Adjuntos disponibles en una futura actualización.") }

        if (guardando) CircularProgressIndicator()
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        if (mensaje.isNotBlank()) Text(mensaje, color = AzulOscuro)

        if (materialId == null && !guardando) {
            BotonSecundario("Guardar como borrador en MySQL") {
                if (!datosCompletos()) {
                    error = "Completa todos los campos, incluido el código OA."
                } else if (SesionApi.token.isNullOrBlank()) {
                    error = "Inicia sesión como UTP antes de guardar."
                } else {
                    guardando = true
                    error = ""
                    scope.launch {
                        try {
                            val respuesta = ClienteMaterialUtp.api.crear(solicitud())
                            materialId = respuesta.id
                            fase = "BORRADOR"
                            mensaje = "Borrador guardado en MySQL. ID: ${respuesta.id}."
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            error = mensajeError(e)
                        } finally {
                            guardando = false
                        }
                    }
                }
            }
        }

        if (!publicado && !guardando) {
            BotonAccion("${if (materialId == null) "Guardar y publicar" else "Autorizar y publicar"} (UTP)") {
                if (materialId == null && !datosCompletos()) {
                    error = "Completa todos los campos, incluido el código OA."
                } else if (SesionApi.token.isNullOrBlank()) {
                    error = "Inicia sesión como UTP antes de publicar."
                } else {
                    guardando = true
                    error = ""
                    scope.launch {
                        try {
                            val id = materialId ?: ClienteMaterialUtp.api.crear(solicitud()).id.also {
                                materialId = it
                                fase = "BORRADOR"
                            }
                            // Cada etapa se registra en memoria para reintentar sin repetir
                            // transiciones que el servidor ya aplicó.
                            if (fase == "BORRADOR") {
                                ClienteMaterialUtp.api.enviarRevision(id)
                                fase = "EN_REVISION"
                            }
                            if (fase == "EN_REVISION") {
                                ClienteMaterialUtp.api.autorizar(id, responsable)
                                fase = "AUTORIZADO"
                            }
                            if (fase == "AUTORIZADO") {
                                ClienteMaterialUtp.api.publicar(id)
                                fase = "PUBLICADO"
                            }
                            publicado = fase == "PUBLICADO"
                            mensaje = "Material publicado en MySQL. ID: $id."
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            error = mensajeError(e)
                        } finally {
                            guardando = false
                        }
                    }
                }
            }
        }

        if (materialId != null) {
            Text("Registro MySQL: #$materialId · Estado: $fase")
            if (publicado) Etiqueta("Estado: PUBLICADO", VerdeClaro)
            BotonSecundario("Crear otro material") {
                curso = "1A"
                asignatura = "Lenguaje y Comunicación"
                unidad = "Unidad 1"
                codigoObjetivo = ""
                objetivo = ""
                titulo = ""
                descripcion = ""
                tipoContenido = "Explicación"
                materialId = null
                publicado = false
                fase = "BORRADOR"
                mensaje = ""
                error = ""
            }
        }
    }
}
