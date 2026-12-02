package com.mpaz.backend.controller;

import com.mpaz.backend.repository.UsuarioBackendRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/informes")
public class EstudiantesInformeController {
    private final UsuarioBackendRepository usuarios;

    public EstudiantesInformeController(UsuarioBackendRepository usuarios) {
        this.usuarios = usuarios;
    }

    // No incluye claves ni hashes: solo datos necesarios para seleccionar alumnos.
    public record EstudianteVisible(Long id, String nombre,
                                    String nombreUsuario, String curso) {}

    @GetMapping("/estudiantes")
    @PreAuthorize("hasAnyRole('DOCENTE','UTP')")
    public List<EstudianteVisible> estudiantes(@RequestParam String curso) {
        if (!Set.of("1A", "1B").contains(curso)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Curso invalido: debe ser 1A o 1B");
        }
        return usuarios.findByRolAndCursoOrderByNombreAsc("ESTUDIANTE", curso)
                .stream()
                .map(u -> new EstudianteVisible(u.getId(), u.getNombre(),
                        u.getNombreUsuario(), u.getCurso()))
                .toList();
    }
}
