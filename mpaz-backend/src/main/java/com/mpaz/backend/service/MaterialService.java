
package com.mpaz.backend.service;

import com.mpaz.backend.entity.EstadoMaterial;
import com.mpaz.backend.entity.MaterialEducativo;
import com.mpaz.backend.repository.MaterialRepository;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepository repository;
    private final JdbcTemplate jdbcTemplate;

    public MaterialService(
            MaterialRepository repository,
            JdbcTemplate jdbcTemplate
    ) {
        this.repository = repository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // CREAR MATERIAL EDUCATIVO
    public MaterialEducativo crear(MaterialEducativo datos) {

        if (datos.getTitulo() == null ||
                datos.getTitulo().isBlank() ||
                datos.getCurso() == null ||
                datos.getCurso().isBlank() ||
                datos.getAsignatura() == null ||
                datos.getAsignatura().isBlank() ||
                datos.getUnidad() == null ||
                datos.getUnidad().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Título, curso, asignatura y unidad son obligatorios"
            );
        }

        // Buscar y validar la unidad en MySQL
        List<Long> unidadesEncontradas = jdbcTemplate.query(
                """
                SELECT u.id
                FROM unidades u
                INNER JOIN asignaturas a
                    ON u.asignatura_id = a.id
                WHERE LOWER(TRIM(a.nombre)) = LOWER(TRIM(?))
                  AND LOWER(TRIM(u.nombre)) = LOWER(TRIM(?))
                """,
                (rs, fila) -> rs.getLong("id"),
                datos.getAsignatura(),
                datos.getUnidad()
        );

        if (unidadesEncontradas.size() != 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La unidad no existe o no pertenece a la asignatura"
            );
        }

        Long unidadId = unidadesEncontradas.get(0);

        if (datos.getUnidadId() != null &&
                !datos.getUnidadId().equals(unidadId)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID de unidad no coincide con la asignatura"
            );
        }

        MaterialEducativo material = new MaterialEducativo();

        material.setCurso(datos.getCurso());
        material.setAsignatura(datos.getAsignatura().trim());
        material.setUnidad(datos.getUnidad().trim());
        material.setUnidadId(unidadId);

        material.setCodigoObjetivo(datos.getCodigoObjetivo());
        material.setObjetivoAprendizaje(datos.getObjetivoAprendizaje());
        material.setTitulo(datos.getTitulo());
        material.setExplicacion(datos.getExplicacion());
        material.setRecursoUrl(datos.getRecursoUrl());
        material.setAutor(datos.getAutor());

        material.setEstado(EstadoMaterial.BORRADOR);

        return repository.save(material);
    }

    // LISTAR TODOS LOS MATERIALES
    public List<MaterialEducativo> listar() {
        return repository.findAll();
    }

    // LISTAR MATERIALES PENDIENTES
    public List<MaterialEducativo> pendientes() {
        return repository.findByEstado(
                EstadoMaterial.EN_REVISION
        );
    }

    // LISTAR MATERIALES PUBLICADOS
    public List<MaterialEducativo> publicados() {
        return repository.findByEstado(
                EstadoMaterial.PUBLICADO
        );
    }

    // ENVIAR MATERIAL A REVISIÓN
    public MaterialEducativo enviarRevision(Long id) {
        return cambiarEstado(
                id,
                EstadoMaterial.BORRADOR,
                EstadoMaterial.EN_REVISION
        );
    }

    // AUTORIZAR MATERIAL DESDE UTP
    public MaterialEducativo autorizar(
            Long id,
            String responsable
    ) {

        if (responsable == null || responsable.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar un responsable UTP"
            );
        }

        MaterialEducativo material = buscar(id);

        if (material.getEstado() != EstadoMaterial.EN_REVISION) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El material no está en revisión"
            );
        }

        material.setEstado(EstadoMaterial.AUTORIZADO);
        material.setUtpResponsable(responsable);
        material.setFechaAutorizacion(LocalDateTime.now());

        return repository.save(material);
    }

    // PUBLICAR MATERIAL AUTORIZADO
    public MaterialEducativo publicar(Long id) {
        return cambiarEstado(
                id,
                EstadoMaterial.AUTORIZADO,
                EstadoMaterial.PUBLICADO
        );
    }

    // BUSCAR MATERIAL POR ID
    private MaterialEducativo buscar(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Material no encontrado"
                )
        );
    }

    // CAMBIAR ESTADO DEL MATERIAL
    private MaterialEducativo cambiarEstado(
            Long id,
            EstadoMaterial actual,
            EstadoMaterial siguiente
    ) {

        MaterialEducativo material = buscar(id);

        if (material.getEstado() != actual) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El estado actual no permite esta operación"
            );
        }

        material.setEstado(siguiente);

        return repository.save(material);
    }
}
