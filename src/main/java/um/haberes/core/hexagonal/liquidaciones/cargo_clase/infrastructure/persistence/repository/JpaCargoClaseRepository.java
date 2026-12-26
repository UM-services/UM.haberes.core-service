package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.CargoClaseEntity;

public interface JpaCargoClaseRepository extends JpaRepository<CargoClaseEntity, Long> {
    Optional<CargoClaseEntity> findByCargoClaseId(Long cargoClaseId);
}
