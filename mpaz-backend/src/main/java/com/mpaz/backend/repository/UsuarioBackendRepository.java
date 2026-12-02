package com.mpaz.backend.repository;

import com.mpaz.backend.entity.UsuarioBackend;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioBackendRepository extends JpaRepository<UsuarioBackend, Long> {
    Optional<UsuarioBackend> findByNombreUsuario(String nombreUsuario);
    boolean existsByNombreUsuario(String nombreUsuario);

    List<UsuarioBackend> findByRolAndCursoOrderByNombreAsc(String rol, String curso);
}
