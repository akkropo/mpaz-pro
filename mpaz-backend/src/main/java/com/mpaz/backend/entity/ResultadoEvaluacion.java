
package com.mpaz.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resultados_evaluaciones")
public class ResultadoEvaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "estudiante_id", nullable = false)
    private String estudianteId;

    // Nueva relación con usuarios_backend.id
    @Column(name = "estudiante_usuario_id")
    private Long estudianteUsuarioId;

    @Column(nullable = false)
    private String curso;

    @Column(nullable = false)
    private String asignatura;

    @Column(nullable = false)
    private String unidad;

    private String objetivoAprendizaje;

    private int totalPreguntas;
    private int respuestasCorrectas;
    private double porcentaje;
    private int intento;

    private LocalDateTime fechaRealizacion;

    protected ResultadoEvaluacion() {
    }

    public ResultadoEvaluacion(
            String estudianteId,
            String curso,
            String asignatura,
            String unidad,
            String objetivoAprendizaje,
            int totalPreguntas,
            int respuestasCorrectas,
            int intento
    ) {
        this.estudianteId = estudianteId;
        this.curso = curso;
        this.asignatura = asignatura;
        this.unidad = unidad;
        this.objetivoAprendizaje = objetivoAprendizaje;
        this.totalPreguntas = totalPreguntas;
        this.respuestasCorrectas = respuestasCorrectas;
        this.intento = intento;

        this.porcentaje = Math.round(
                respuestasCorrectas * 10000.0 / totalPreguntas
        ) / 100.0;

        this.fechaRealizacion = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getEstudianteId() {
        return estudianteId;
    }

    public Long getEstudianteUsuarioId() {
        return estudianteUsuarioId;
    }

    public void setEstudianteUsuarioId(Long id) {
        this.estudianteUsuarioId = id;
    }

    public String getCurso() {
        return curso;
    }

    public String getAsignatura() {
        return asignatura;
    }

    public String getUnidad() {
        return unidad;
    }

    public String getObjetivoAprendizaje() {
        return objetivoAprendizaje;
    }

    public int getTotalPreguntas() {
        return totalPreguntas;
    }

    public int getRespuestasCorrectas() {
        return respuestasCorrectas;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public int getIntento() {
        return intento;
    }

    public LocalDateTime getFechaRealizacion() {
        return fechaRealizacion;
    }
}
