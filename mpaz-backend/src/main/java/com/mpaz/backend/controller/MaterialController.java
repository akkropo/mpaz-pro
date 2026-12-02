
package com.mpaz.backend.controller;

import com.mpaz.backend.entity.MaterialEducativo;
import com.mpaz.backend.service.MaterialService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    private final MaterialService service;

    public MaterialController(MaterialService service) {
        this.service = service;
    }

    @PostMapping
    public MaterialEducativo crear(
            @RequestBody MaterialEducativo material) {
        return service.crear(material);
    }

    @GetMapping
    public List<MaterialEducativo> listar() {
        return service.listar();
    }

    @GetMapping("/pendientes")
    public List<MaterialEducativo> pendientes() {
        return service.pendientes();
    }

    @GetMapping("/publicados")
    public List<MaterialEducativo> publicados() {
        return service.publicados();
    }

    @PutMapping("/{id}/enviar-revision")
    public MaterialEducativo enviarRevision(
            @PathVariable Long id) {
        return service.enviarRevision(id);
    }

    @PutMapping("/{id}/autorizar")
    public MaterialEducativo autorizar(
            @PathVariable Long id,
            @RequestParam String responsable) {
        return service.autorizar(id, responsable);
    }

    @PutMapping("/{id}/publicar")
    public MaterialEducativo publicar(
            @PathVariable Long id) {
        return service.publicar(id);
    }
}
