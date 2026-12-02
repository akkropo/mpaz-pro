
package com.mpaz.backend.repository;

import com.mpaz.backend.entity.ResultadoEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultadoEvaluacionRepository
        extends JpaRepository<ResultadoEvaluacion, Long> {

    List<ResultadoEvaluacion>
    findByEstudianteIdOrderByFechaRealizacionDesc(String estudianteId);

    List<ResultadoEvaluacion>
    findByCursoOrderByFechaRealizacionDesc(String curso);

    long countByEstudianteIdAndAsignaturaAndUnidad(
            String estudianteId,
            String asignatura,
            String unidad
    );
}
