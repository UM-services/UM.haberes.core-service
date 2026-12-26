package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.persistence.entity.AfipSituacionEntity;

public interface JpaAfipSituacionRepository extends JpaRepository<AfipSituacionEntity, Integer> {
    Optional<AfipSituacionEntity> findByAfipSituacionId(Integer afipSituacionId);
}
