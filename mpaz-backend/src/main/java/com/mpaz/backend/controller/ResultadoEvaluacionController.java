package com.mpaz.backend.controller;

import com.mpaz.backend.entity.ResultadoEvaluacion;
import com.mpaz.backend.service.ResultadoEvaluacionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/resultados")
public class ResultadoEvaluacionController {
    private final ResultadoEvaluacionService service;

    public ResultadoEvaluacionController(ResultadoEvaluacionService service) {
        this.service = service;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResultadoEvaluacion registrar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody SolicitudResultado datos
    ) {
        String idEsperado = "EST-" + jwt.getClaimAsString("uid");
        String cursoEsperado = jwt.getClaimAsString("curso");
        if (datos == null || !idEsperado.equals(datos.estudianteId())
                || cursoEsperado == null || !cursoEsperado.equals(datos.curso())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "La evaluacion debe pertenecer a la sesion activa");
        }
        if (datos.asignatura() == null || datos.asignatura().isBlank()
                || datos.unidad() == null || datos.unidad().isBlank()
                || datos.totalPreguntas() <= 0
                || datos.respuestasCorrectas() < 0
                || datos.respuestasCorrectas() > datos.totalPreguntas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Datos de evaluacion invalidos");
        }
        return service.registrar(
                idEsperado, cursoEsperado, datos.asignatura(), datos.unidad(),
                datos.objetivoAprendizaje(), datos.totalPreguntas(),
                datos.respuestasCorrectas()
        );
    }

    @GetMapping("/estudiante/{id}")
    public List<ResultadoEvaluacion> porEstudiante(@PathVariable String id) {
        return service.porEstudiante(id);
    }

    @GetMapping("/curso/{curso}")
    public List<ResultadoEvaluacion> porCurso(@PathVariable String curso) {
        return service.porCurso(curso);
    }
}
