package um.haberes.core.hexagonal.liquidaciones.control.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.control.infrastructure.persistence.entity.ControlEntity;

public interface JpaControlRepository extends JpaRepository<ControlEntity, Long> {
    Optional<ControlEntity> findByAnhoAndMes(Integer anho, Integer mes);
    Optional<ControlEntity> findByControlId(Long controlId);
}
