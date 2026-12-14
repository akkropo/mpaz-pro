
package com.mpaz.backend.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materiales/catalogo")
public class CatalogoMaterialController {

    private final JdbcTemplate jdbcTemplate;

    public CatalogoMaterialController(
            JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // DATOS QUE DEVOLVEREMOS A ANDROID

    public record AsignaturaDTO(
            Long id,
            String nombre
    ) {}

    public record UnidadDTO(
            Long id,
            Long asignaturaId,
            Integer numero,
            String nombre
    ) {}

    // OBTENER TODAS LAS ASIGNATURAS

    @GetMapping("/asignaturas")
    public List<AsignaturaDTO> listarAsignaturas() {

        String sql = """
            SELECT id, nombre
            FROM asignaturas
            ORDER BY id
            """;

        return jdbcTemplate.query(
                sql,
                (rs, fila) -> new AsignaturaDTO(
                        rs.getLong("id"),
                        rs.getString("nombre")
                )
        );
    }

    // OBTENER LAS UNIDADES DE UNA ASIGNATURA

    @GetMapping("/asignaturas/{asignaturaId}/unidades")
    public List<UnidadDTO> listarUnidades(
            @PathVariable Long asignaturaId
    ) {

        String sql = """
            SELECT id, asignatura_id, numero, nombre
            FROM unidades
            WHERE asignatura_id = ?
            ORDER BY numero
            """;

        return jdbcTemplate.query(
                sql,
                (rs, fila) -> new UnidadDTO(
                        rs.getLong("id"),
                        rs.getLong("asignatura_id"),
                        rs.getInt("numero"),
                        rs.getString("nombre")
                ),
                asignaturaId
        );
    }
}
