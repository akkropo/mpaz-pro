package com.mpaz.backend.security;

import com.mpaz.backend.entity.UsuarioBackend;
import com.mpaz.backend.repository.UsuarioBackendRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UsuariosIniciales implements ApplicationRunner {
    private final UsuarioBackendRepository repo;
    private final PasswordEncoder claves;
    private final Environment env;

    public UsuariosIniciales(UsuarioBackendRepository repo,
                            PasswordEncoder claves, Environment env) {
        this.repo = repo;
        this.claves = claves;
        this.env = env;
    }

    @Override
    public void run(ApplicationArguments args) {
        iniciar("MPAZ_UTP", "UTP", null);
        iniciar("MPAZ_DOCENTE", "DOCENTE", null);
        iniciar("MPAZ_ESTUDIANTE", "ESTUDIANTE", "1A");
    }

    private void iniciar(String prefijo, String rol, String curso) {
        String nombreUsuario = env.getProperty(prefijo + "_USER", "").trim();
        String clave = env.getProperty(prefijo + "_PASSWORD", "");
        String nombre = env.getProperty(prefijo + "_NAME", rol);
        if (nombreUsuario.isBlank() || clave.isBlank()) return;
        if (clave.length() < 8) {
            throw new IllegalStateException(prefijo + "_PASSWORD requiere al menos 8 caracteres");
        }
        if (!repo.existsByNombreUsuario(nombreUsuario)) {
            repo.save(new UsuarioBackend(nombre, nombreUsuario,
                    claves.encode(clave), rol, curso));
        }
    }
}
