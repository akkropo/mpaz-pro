
package com.mpaz.backend.service;

import com.mpaz.backend.entity.EstadoMaterial;
import com.mpaz.backend.entity.MaterialEducativo;
import com.mpaz.backend.repository.MaterialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepository repository;

    public MaterialService(MaterialRepository repository) {
        this.repository = repository;
    }

    public MaterialEducativo crear(MaterialEducativo datos) {
        if (datos.getTitulo() == null ||
                datos.getTitulo().isBlank() ||
                datos.getCurso() == null ||
                datos.getCurso().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El título y el curso son obligatorios"
            );
        }

        MaterialEducativo material = new MaterialEducativo();

        material.setCurso(datos.getCurso());
        material.setAsignatura(datos.getAsignatura());
        material.setUnidad(datos.getUnidad());
        material.setCodigoObjetivo(datos.getCodigoObjetivo());
        material.setObjetivoAprendizaje(datos.getObjetivoAprendizaje());
        material.setTitulo(datos.getTitulo());
        material.setExplicacion(datos.getExplicacion());
        material.setRecursoUrl(datos.getRecursoUrl());
        material.setAutor(datos.getAutor());
        material.setEstado(EstadoMaterial.BORRADOR);

        return repository.save(material);
    }

    public List<MaterialEducativo> listar() {
        return repository.findAll();
    }

    public List<MaterialEducativo> pendientes() {
        return repository.findByEstado(EstadoMaterial.EN_REVISION);
    }

    public List<MaterialEducativo> publicados() {
        return repository.findByEstado(EstadoMaterial.PUBLICADO);
    }

    public MaterialEducativo enviarRevision(Long id) {
        return cambiarEstado(
                id,
                EstadoMaterial.BORRADOR,
                EstadoMaterial.EN_REVISION
        );
    }

    public MaterialEducativo autorizar(
            Long id, String responsable) {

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

    public MaterialEducativo publicar(Long id) {
        return cambiarEstado(
                id,
                EstadoMaterial.AUTORIZADO,
                EstadoMaterial.PUBLICADO
        );
    }

    private MaterialEducativo buscar(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Material no encontrado"
                )
        );
    }

    private MaterialEducativo cambiarEstado(
            Long id,
            EstadoMaterial actual,
            EstadoMaterial siguiente) {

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
