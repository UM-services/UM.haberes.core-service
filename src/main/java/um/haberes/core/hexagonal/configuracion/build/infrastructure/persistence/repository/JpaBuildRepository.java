package um.haberes.core.hexagonal.configuracion.build.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.configuracion.build.infrastructure.persistence.entity.BuildEntity;

public interface JpaBuildRepository extends JpaRepository<BuildEntity, Long> {
    Optional<BuildEntity> findTopByOrderByBuildDesc();
}
