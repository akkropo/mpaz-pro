
package com.mpaz.backend.controller;

import com.mpaz.backend.entity.ResultadoEvaluacion;
import com.mpaz.backend.entity.UsuarioBackend;
import com.mpaz.backend.repository.UsuarioBackendRepository;
import com.mpaz.backend.service.ResultadoEvaluacionService;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/resultados")
public class ResultadoEvaluacionController {

    private final ResultadoEvaluacionService service;
    private final UsuarioBackendRepository usuarios;

    public ResultadoEvaluacionController(
            ResultadoEvaluacionService service,
            UsuarioBackendRepository usuarios
    ) {
        this.service = service;
        this.usuarios = usuarios;
    }

    public record SolicitudResultado(
            String estudianteId,
            String curso,
            String asignatura,
            String unidad,
            String objetivoAprendizaje,
            int totalPreguntas,
            int respuestasCorrectas
    ) {}

    // REGISTRAR RESULTADO DE UN ESTUDIANTE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ESTUDIANTE')")
    @Transactional
    public ResultadoEvaluacion registrar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody SolicitudResultado datos
    ) {

        if (jwt == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Sesion no autenticada"
            );
        }

        String uid = jwt.getClaimAsString("uid");
        String cursoEsperado = jwt.getClaimAsString("curso");

        if (uid == null || !uid.matches("[0-9]+")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Identificador de sesion invalido"
            );
        }

        Long usuarioId;

        try {
            usuarioId = Long.valueOf(uid);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Identificador de usuario invalido"
            );
        }

        // COMPROBAR QUE EL USUARIO EXISTE EN MYSQL
        UsuarioBackend estudiante = usuarios.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Estudiante no registrado"
                ));

        // VALIDAR ROL Y CURSO
        if (!"ESTUDIANTE".equals(estudiante.getRol())
                || cursoEsperado == null
                || !cursoEsperado.equals(estudiante.getCurso())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario no corresponde a un estudiante valido"
            );
        }

        String idEsperado = "EST-" + usuarioId;

        // VALIDAR QUE LA EVALUACION PERTENECE A SU SESION
        if (datos == null
                || !idEsperado.equals(datos.estudianteId())
                || !cursoEsperado.equals(datos.curso())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La evaluacion debe pertenecer a la sesion activa"
            );
        }

        // VALIDAR DATOS DE LA EVALUACION
        if (datos.asignatura() == null
                || datos.asignatura().isBlank()
                || datos.unidad() == null
                || datos.unidad().isBlank()
                || datos.totalPreguntas() <= 0
                || datos.respuestasCorrectas() < 0
                || datos.respuestasCorrectas() > datos.totalPreguntas()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Datos de evaluacion invalidos"
            );
        }

        // GUARDADO MEDIANTE EL SERVICIO EXISTENTE
        ResultadoEvaluacion resultado = service.registrar(
                idEsperado,
                cursoEsperado,
                datos.asignatura(),
                datos.unidad(),
                datos.objetivoAprendizaje(),
                datos.totalPreguntas(),
                datos.respuestasCorrectas()
        );

        // NUEVA RELACION CON USUARIOS_BACKEND
        // La transaccion mantiene el resultado gestionado
        // por JPA y persiste este cambio al confirmarse.
        resultado.setEstudianteUsuarioId(usuarioId);

        return resultado;
    }

    // CONSULTAR RESULTADOS DE UN ESTUDIANTE
    @GetMapping("/estudiante/{id}")
    public List<ResultadoEvaluacion> porEstudiante(
            @PathVariable String id
    ) {
        return service.porEstudiante(id);
    }

    // CONSULTAR RESULTADOS POR CURSO
    @GetMapping("/curso/{curso}")
    public List<ResultadoEvaluacion> porCurso(
            @PathVariable String curso
    ) {
        return service.porCurso(curso);
    }
}
