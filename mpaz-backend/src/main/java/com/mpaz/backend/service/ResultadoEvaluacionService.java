
package com.mpaz.backend.service;

import com.mpaz.backend.entity.ResultadoEvaluacion;
import com.mpaz.backend.repository.ResultadoEvaluacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ResultadoEvaluacionService {

    private final ResultadoEvaluacionRepository repository;

    public ResultadoEvaluacionService(
            ResultadoEvaluacionRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional
    public ResultadoEvaluacion registrar(
            String estudianteId,
            String curso,
            String asignatura,
            String unidad,
            String objetivoAprendizaje,
            int totalPreguntas,
            int respuestasCorrectas
    ) {
        long anteriores =
                repository.countByEstudianteIdAndAsignaturaAndUnidad(
                        estudianteId, asignatura, unidad
                );

        int intento = Math.toIntExact(anteriores + 1);

        ResultadoEvaluacion resultado = new ResultadoEvaluacion(
                estudianteId,
                curso,
                asignatura,
                unidad,
                objetivoAprendizaje,
                totalPreguntas,
                respuestasCorrectas,
                intento
        );

        return repository.save(resultado);
    }

    public List<ResultadoEvaluacion> porEstudiante(String id) {
        return repository
                .findByEstudianteIdOrderByFechaRealizacionDesc(id);
    }

    public List<ResultadoEvaluacion> porCurso(String curso) {
        return repository
                .findByCursoOrderByFechaRealizacionDesc(curso);
    }
}
