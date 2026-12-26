package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.ClaseEntity;

public interface JpaClaseRepository extends JpaRepository<ClaseEntity, Integer> {
    Optional<ClaseEntity> findTopByOrderByClaseIdDesc();
    Optional<ClaseEntity> findByClaseId(Integer claseId);
}
