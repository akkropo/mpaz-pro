
package com.mpaz.backend.repository;

import com.mpaz.backend.entity.MaterialEducativo;
import com.mpaz.backend.entity.EstadoMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MaterialRepository
        extends JpaRepository<MaterialEducativo, Long> {

    List<MaterialEducativo> findByEstado(EstadoMaterial estado);
}
