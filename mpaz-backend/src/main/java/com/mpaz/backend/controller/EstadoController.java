
package com.mpaz.backend.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EstadoController {

    @GetMapping("/estado")
    public Map<String, String> obtenerEstado() {
        return Map.of(
                "aplicacion", "MPAZ PRO",
                "estado", "activo",
                "mensaje", "Backend funcionando correctamente"
        );
    }
}
