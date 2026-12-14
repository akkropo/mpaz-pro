
package com.mpaz.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "materiales_educativos")
public class MaterialEducativo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String curso;
    private String asignatura;
    private String unidad;

    @Column(name = "unidad_id")
    private Long unidadId;

    private String codigoObjetivo;
    private String objetivoAprendizaje;
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String explicacion;

    private String recursoUrl;
    private String autor;

    @Enumerated(EnumType.STRING)
    private EstadoMaterial estado = EstadoMaterial.BORRADOR;

    private String utpResponsable;
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    private LocalDateTime fechaAutorizacion;

    public Long getId() { return id; }

    public String getCurso() { return curso; }
    public void setCurso(String valor) { curso = valor; }

    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String valor) { asignatura = valor; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String valor) { unidad = valor; }

    public Long getUnidadId() {
        return unidadId;
    }

    public void setUnidadId(Long unidadId) {
        this.unidadId = unidadId;
    }


    public String getCodigoObjetivo() { return codigoObjetivo; }
    public void setCodigoObjetivo(String valor) { codigoObjetivo = valor; }

    public String getObjetivoAprendizaje() { return objetivoAprendizaje; }
    public void setObjetivoAprendizaje(String valor) {
        objetivoAprendizaje = valor;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String valor) { titulo = valor; }

    public String getExplicacion() { return explicacion; }
    public void setExplicacion(String valor) { explicacion = valor; }

    public String getRecursoUrl() { return recursoUrl; }
    public void setRecursoUrl(String valor) { recursoUrl = valor; }

    public String getAutor() { return autor; }
    public void setAutor(String valor) { autor = valor; }

    public EstadoMaterial getEstado() { return estado; }
    public void setEstado(EstadoMaterial valor) { estado = valor; }

    public String getUtpResponsable() { return utpResponsable; }
    public void setUtpResponsable(String valor) {
        utpResponsable = valor;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaAutorizacion() {
        return fechaAutorizacion;
    }

    public void setFechaAutorizacion(LocalDateTime valor) {
        fechaAutorizacion = valor;
    }
}
